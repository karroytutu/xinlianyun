package com.fmc.erp.wms.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.exception.BizException;
import com.fmc.erp.common.util.SecurityUtil;
import com.fmc.erp.wms.constant.WmsConstants;
import com.fmc.erp.wms.dto.InventoryAdjustDTO;
import com.fmc.erp.wms.dto.StockCheckCreateDTO;
import com.fmc.erp.wms.dto.StockCheckItemDTO;
import com.fmc.erp.wms.dto.StockCheckQueryDTO;
import com.fmc.erp.wms.entity.WmsInventoryEntity;
import com.fmc.erp.wms.entity.WmsStockCheckEntity;
import com.fmc.erp.wms.entity.WmsStockCheckItemEntity;
import com.fmc.erp.wms.enums.StockCheckStatusEnum;
import com.fmc.erp.wms.enums.StockCheckTypeEnum;
import com.fmc.erp.wms.enums.WmsErrorCode;
import com.fmc.erp.wms.mapper.WmsInventoryMapper;
import com.fmc.erp.wms.mapper.WmsStockCheckItemMapper;
import com.fmc.erp.wms.mapper.WmsStockCheckMapper;
import com.fmc.erp.wms.service.IInventoryService;
import com.fmc.erp.wms.service.ISerialNumberService;
import com.fmc.erp.wms.service.IStockCheckService;
import com.fmc.erp.wms.vo.StockCheckDetailVO;
import com.fmc.erp.wms.vo.StockCheckItemVO;
import com.fmc.erp.wms.vo.StockCheckVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 库存盘点服务实现类
 * <p>
 * 提供盘点单的创建、开始盘点、录入结果、提交审核、完成盘点等功能实现
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StockCheckServiceImpl extends ServiceImpl<WmsStockCheckMapper, WmsStockCheckEntity>
        implements IStockCheckService {

    private final WmsStockCheckMapper stockCheckMapper;
    private final WmsStockCheckItemMapper stockCheckItemMapper;
    private final WmsInventoryMapper inventoryMapper;
    private final IInventoryService inventoryService;
    private final ISerialNumberService serialNumberService;

    // ==================== 差异类型常量 ====================
    private static final int DIFF_TYPE_NONE = 0;
    private static final int DIFF_TYPE_SURPLUS = 1;
    private static final int DIFF_TYPE_DEFICIT = 2;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createStockCheck(StockCheckCreateDTO dto) {
        log.info("创建盘点单: warehouseId={}, checkType={}", dto.getWarehouseId(), dto.getCheckType());

        // 生成盘点单号
        String checkNo = serialNumberService.generateSerialNumber(WmsConstants.STOCK_CHECK_NO_PREFIX);

        // 查询库存记录
        List<WmsInventoryEntity> inventoryList = queryInventoryList(dto);

        // 创建盘点单主表
        WmsStockCheckEntity stockCheck = new WmsStockCheckEntity();
        stockCheck.setCheckNo(checkNo);
        stockCheck.setWarehouseId(dto.getWarehouseId());
        stockCheck.setCheckType(dto.getCheckType());
        stockCheck.setStatus(StockCheckStatusEnum.PENDING.getCode());
        stockCheck.setTotalSkuCount(inventoryList.size());
        stockCheck.setCheckedSkuCount(0);
        stockCheck.setDiffCount(0);
        stockCheck.setTotalBookQty(BigDecimal.ZERO);
        stockCheck.setTotalActualQty(BigDecimal.ZERO);
        stockCheck.setTotalDiffQty(BigDecimal.ZERO);
        stockCheck.setRemark(dto.getRemark());

        stockCheckMapper.insert(stockCheck);

        // 创建盘点明细
        for (WmsInventoryEntity inventory : inventoryList) {
            WmsStockCheckItemEntity item = createStockCheckItem(stockCheck, inventory);
            stockCheckItemMapper.insert(item);
        }

        log.info("盘点单创建成功: id={}, checkNo={}, totalSkuCount={}",
                stockCheck.getId(), checkNo, inventoryList.size());
        return stockCheck.getId();
    }

    /**
     * 查询库存记录
     */
    private List<WmsInventoryEntity> queryInventoryList(StockCheckCreateDTO dto) {
        LambdaQueryWrapper<WmsInventoryEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WmsInventoryEntity::getWarehouseId, dto.getWarehouseId())
                .eq(WmsInventoryEntity::getIsDeleted, 0);

        // 抽盘时按SKU列表过滤
        if (StockCheckTypeEnum.SAMPLE.getCode() == dto.getCheckType()
                && dto.getSkuIds() != null && !dto.getSkuIds().isEmpty()) {
            wrapper.in(WmsInventoryEntity::getSkuId, dto.getSkuIds());
        }

        return inventoryMapper.selectList(wrapper);
    }

    /**
     * 创建盘点明细
     */
    private WmsStockCheckItemEntity createStockCheckItem(WmsStockCheckEntity stockCheck,
                                                         WmsInventoryEntity inventory) {
        WmsStockCheckItemEntity item = new WmsStockCheckItemEntity();
        item.setCheckId(stockCheck.getId());
        item.setCheckNo(stockCheck.getCheckNo());
        item.setSkuId(inventory.getSkuId());
        item.setSkuCode(inventory.getSkuCode());
        item.setSkuName(inventory.getSkuName());
        item.setBatchNo(inventory.getBatchNo());
        item.setBookQty(inventory.getActualQty());
        item.setActualQty(BigDecimal.ZERO);
        item.setDiffQty(BigDecimal.ZERO);
        item.setDiffType(DIFF_TYPE_NONE);
        item.setLocationCode(inventory.getLocationCode());
        item.setIsChecked(0);
        return item;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void startStockCheck(Long checkId) {
        log.info("开始盘点: checkId={}", checkId);

        WmsStockCheckEntity stockCheck = getStockCheckEntity(checkId);
        StockCheckStatusEnum status = StockCheckStatusEnum.getByCode(stockCheck.getStatus());

        if (!status.canStart()) {
            throw new BizException(WmsErrorCode.INBOUND_STATUS_INVALID.getCode(),
                    "只有待盘点状态的盘点单可以开始盘点");
        }

        // 更新状态为盘点中
        stockCheck.setStatus(StockCheckStatusEnum.CHECKING.getCode());
        stockCheck.setStartedAt(LocalDateTime.now());
        stockCheckMapper.updateById(stockCheck);

        // 冻结相关库存
        List<WmsStockCheckItemEntity> items = stockCheckItemMapper.selectByCheckId(checkId);
        for (WmsStockCheckItemEntity item : items) {
            inventoryService.freezeInventory(
                    stockCheck.getWarehouseId(),
                    item.getSkuId(),
                    item.getBatchNo(),
                    item.getBookQty(),
                    WmsConstants.SOURCE_TYPE_STOCK_CHECK,
                    checkId,
                    stockCheck.getCheckNo()
            );
        }

        log.info("盘点开始成功: checkId={}", checkId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recordCheckItem(StockCheckItemDTO dto) {
        log.info("录入盘点结果: itemId={}, actualQty={}", dto.getItemId(), dto.getActualQty());

        WmsStockCheckItemEntity item = stockCheckItemMapper.selectById(dto.getItemId());
        if (item == null) {
            throw new BizException(WmsErrorCode.INBOUND_ITEM_NOT_FOUND.getCode(),
                    "盘点明细不存在");
        }

        // 计算差异
        BigDecimal diffQty = dto.getActualQty().subtract(item.getBookQty());
        int diffType = calculateDiffType(diffQty);

        // 更新明细
        item.setActualQty(dto.getActualQty());
        item.setDiffQty(diffQty);
        item.setDiffType(diffType);
        item.setIsChecked(1);
        item.setCheckedAt(LocalDateTime.now());
        item.setCheckedBy(SecurityUtil.getCurrentUserId());
        item.setRemark(dto.getRemark());

        stockCheckItemMapper.updateById(item);

        log.info("盘点结果录入成功: itemId={}, diffQty={}, diffType={}",
                dto.getItemId(), diffQty, diffType);
    }

    /**
     * 计算差异类型
     */
    private int calculateDiffType(BigDecimal diffQty) {
        if (diffQty.compareTo(BigDecimal.ZERO) == 0) {
            return DIFF_TYPE_NONE;
        } else if (diffQty.compareTo(BigDecimal.ZERO) > 0) {
            return DIFF_TYPE_SURPLUS;
        } else {
            return DIFF_TYPE_DEFICIT;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitStockCheck(Long checkId) {
        log.info("提交盘点审核: checkId={}", checkId);

        WmsStockCheckEntity stockCheck = getStockCheckEntity(checkId);
        StockCheckStatusEnum status = StockCheckStatusEnum.getByCode(stockCheck.getStatus());

        if (!status.canSubmit()) {
            throw new BizException(WmsErrorCode.INBOUND_STATUS_INVALID.getCode(),
                    "只有盘点中状态的盘点单可以提交审核");
        }

        // 检查是否所有明细都已盘点
        int uncheckedCount = stockCheckItemMapper.countUncheckedItems(checkId);
        if (uncheckedCount > 0) {
            throw new BizException(WmsErrorCode.INBOUND_STATUS_INVALID.getCode(),
                    "还有" + uncheckedCount + "个SKU未盘点，无法提交审核");
        }

        // 汇总盘点数据
        summarizeCheckData(stockCheck);

        // 更新状态为待审核
        stockCheck.setStatus(StockCheckStatusEnum.PENDING_AUDIT.getCode());
        stockCheckMapper.updateById(stockCheck);

        log.info("盘点提交审核成功: checkId={}", checkId);
    }

    /**
     * 汇总盘点数据
     */
    private void summarizeCheckData(WmsStockCheckEntity stockCheck) {
        List<WmsStockCheckItemEntity> items = stockCheckItemMapper.selectByCheckId(stockCheck.getId());

        int checkedSkuCount = 0;
        int diffCount = 0;
        BigDecimal totalBookQty = BigDecimal.ZERO;
        BigDecimal totalActualQty = BigDecimal.ZERO;
        BigDecimal totalDiffQty = BigDecimal.ZERO;

        for (WmsStockCheckItemEntity item : items) {
            if (item.getIsChecked() == 1) {
                checkedSkuCount++;
            }
            if (item.getDiffQty().compareTo(BigDecimal.ZERO) != 0) {
                diffCount++;
            }
            totalBookQty = totalBookQty.add(item.getBookQty());
            totalActualQty = totalActualQty.add(item.getActualQty());
            totalDiffQty = totalDiffQty.add(item.getDiffQty());
        }

        stockCheck.setCheckedSkuCount(checkedSkuCount);
        stockCheck.setDiffCount(diffCount);
        stockCheck.setTotalBookQty(totalBookQty);
        stockCheck.setTotalActualQty(totalActualQty);
        stockCheck.setTotalDiffQty(totalDiffQty);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void completeStockCheck(Long checkId) {
        log.info("完成盘点: checkId={}", checkId);

        WmsStockCheckEntity stockCheck = getStockCheckEntity(checkId);
        StockCheckStatusEnum status = StockCheckStatusEnum.getByCode(stockCheck.getStatus());

        if (!status.canAudit()) {
            throw new BizException(WmsErrorCode.INBOUND_STATUS_INVALID.getCode(),
                    "只有待审核状态的盘点单可以完成");
        }

        // 调整有差异的库存
        List<WmsStockCheckItemEntity> items = stockCheckItemMapper.selectByCheckId(checkId);
        for (WmsStockCheckItemEntity item : items) {
            if (item.getDiffQty().compareTo(BigDecimal.ZERO) != 0) {
                adjustInventory(stockCheck, item);
            }
        }

        // 解冻所有库存
        for (WmsStockCheckItemEntity item : items) {
            inventoryService.unfreezeInventory(
                    stockCheck.getWarehouseId(),
                    item.getSkuId(),
                    item.getBatchNo(),
                    item.getBookQty(),
                    WmsConstants.SOURCE_TYPE_STOCK_CHECK,
                    checkId,
                    stockCheck.getCheckNo()
            );
        }

        // 更新状态为已完成
        stockCheck.setStatus(StockCheckStatusEnum.COMPLETED.getCode());
        stockCheck.setCompletedAt(LocalDateTime.now());
        stockCheckMapper.updateById(stockCheck);

        log.info("盘点完成成功: checkId={}", checkId);
    }

    /**
     * 调整库存
     */
    private void adjustInventory(WmsStockCheckEntity stockCheck, WmsStockCheckItemEntity item) {
        InventoryAdjustDTO adjustDTO = new InventoryAdjustDTO();
        adjustDTO.setWarehouseId(stockCheck.getWarehouseId());
        adjustDTO.setSkuId(item.getSkuId());
        adjustDTO.setBatchNo(item.getBatchNo());
        adjustDTO.setAdjustQty(item.getDiffQty());
        adjustDTO.setReason("盘点调整：" + stockCheck.getCheckNo());

        inventoryService.adjustInventory(adjustDTO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelStockCheck(Long checkId) {
        log.info("取消盘点: checkId={}", checkId);

        WmsStockCheckEntity stockCheck = getStockCheckEntity(checkId);
        StockCheckStatusEnum status = StockCheckStatusEnum.getByCode(stockCheck.getStatus());

        if (!status.canCancel()) {
            throw new BizException(WmsErrorCode.INBOUND_STATUS_INVALID.getCode(),
                    "当前状态的盘点单不允许取消");
        }

        // 如果是盘点中状态，需要解冻库存
        if (status == StockCheckStatusEnum.CHECKING) {
            List<WmsStockCheckItemEntity> items = stockCheckItemMapper.selectByCheckId(checkId);
            for (WmsStockCheckItemEntity item : items) {
                inventoryService.unfreezeInventory(
                        stockCheck.getWarehouseId(),
                        item.getSkuId(),
                        item.getBatchNo(),
                        item.getBookQty(),
                        WmsConstants.SOURCE_TYPE_STOCK_CHECK,
                        checkId,
                        stockCheck.getCheckNo()
                );
            }
        }

        // 更新状态为已取消
        stockCheck.setStatus(StockCheckStatusEnum.CANCELLED.getCode());
        stockCheckMapper.updateById(stockCheck);

        log.info("盘点取消成功: checkId={}", checkId);
    }

    @Override
    public StockCheckDetailVO getStockCheckDetail(Long checkId) {
        WmsStockCheckEntity stockCheck = getStockCheckEntity(checkId);
        StockCheckDetailVO vo = convertToDetailVO(stockCheck);

        // 查询明细
        List<WmsStockCheckItemEntity> items = stockCheckItemMapper.selectByCheckId(checkId);
        List<StockCheckItemVO> itemVOs = items.stream()
                .map(this::convertToItemVO)
                .collect(Collectors.toList());
        vo.setItems(itemVOs);

        return vo;
    }

    @Override
    public PageResult<StockCheckVO> pageStockCheck(StockCheckQueryDTO dto) {
        Page<WmsStockCheckEntity> page = dto.toPage();
        LambdaQueryWrapper<WmsStockCheckEntity> wrapper = buildQueryWrapper(dto);

        Page<WmsStockCheckEntity> result = stockCheckMapper.selectPage(page, wrapper);
        List<StockCheckVO> voList = result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.of(voList, result.getTotal(), result.getSize(), result.getCurrent());
    }

    /**
     * 获取盘点单实体
     */
    private WmsStockCheckEntity getStockCheckEntity(Long checkId) {
        WmsStockCheckEntity stockCheck = stockCheckMapper.selectById(checkId);
        if (stockCheck == null) {
            throw new BizException(WmsErrorCode.INBOUND_NOT_FOUND.getCode(), "盘点单不存在");
        }
        return stockCheck;
    }

    /**
     * 构建查询条件
     */
    private LambdaQueryWrapper<WmsStockCheckEntity> buildQueryWrapper(StockCheckQueryDTO dto) {
        LambdaQueryWrapper<WmsStockCheckEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(dto.getCheckNo() != null, WmsStockCheckEntity::getCheckNo, dto.getCheckNo())
                .eq(dto.getWarehouseId() != null, WmsStockCheckEntity::getWarehouseId, dto.getWarehouseId())
                .eq(dto.getCheckType() != null, WmsStockCheckEntity::getCheckType, dto.getCheckType())
                .eq(dto.getStatus() != null, WmsStockCheckEntity::getStatus, dto.getStatus())
                .ge(dto.getStartDate() != null, WmsStockCheckEntity::getCreatedAt, dto.getStartDate())
                .le(dto.getEndDate() != null, WmsStockCheckEntity::getCreatedAt, dto.getEndDate())
                .orderByDesc(WmsStockCheckEntity::getCreatedAt);
        return wrapper;
    }

    /**
     * 转换为列表VO
     */
    private StockCheckVO convertToVO(WmsStockCheckEntity entity) {
        StockCheckVO vo = new StockCheckVO();
        BeanUtils.copyProperties(entity, vo);
        StockCheckStatusEnum status = StockCheckStatusEnum.getByCode(entity.getStatus());
        if (status != null) {
            vo.setStatusName(status.getDesc());
        }
        StockCheckTypeEnum type = StockCheckTypeEnum.getByCode(entity.getCheckType());
        if (type != null) {
            vo.setCheckTypeName(type.getDesc());
        }
        return vo;
    }

    /**
     * 转换为详情VO
     */
    private StockCheckDetailVO convertToDetailVO(WmsStockCheckEntity entity) {
        StockCheckDetailVO vo = new StockCheckDetailVO();
        BeanUtils.copyProperties(entity, vo);
        StockCheckStatusEnum status = StockCheckStatusEnum.getByCode(entity.getStatus());
        if (status != null) {
            vo.setStatusName(status.getDesc());
        }
        StockCheckTypeEnum type = StockCheckTypeEnum.getByCode(entity.getCheckType());
        if (type != null) {
            vo.setCheckTypeName(type.getDesc());
        }
        return vo;
    }

    /**
     * 转换为明细VO
     */
    private StockCheckItemVO convertToItemVO(WmsStockCheckItemEntity entity) {
        StockCheckItemVO vo = new StockCheckItemVO();
        BeanUtils.copyProperties(entity, vo);
        vo.setDiffTypeName(getDiffTypeName(entity.getDiffType()));
        return vo;
    }

    /**
     * 获取差异类型名称
     */
    private String getDiffTypeName(Integer diffType) {
        if (diffType == null) {
            return null;
        }
        switch (diffType) {
            case DIFF_TYPE_NONE:
                return "无差异";
            case DIFF_TYPE_SURPLUS:
                return "盘盈";
            case DIFF_TYPE_DEFICIT:
                return "盘亏";
            default:
                return null;
        }
    }
}
