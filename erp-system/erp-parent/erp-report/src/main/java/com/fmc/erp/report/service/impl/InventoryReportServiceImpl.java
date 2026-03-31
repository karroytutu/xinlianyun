package com.fmc.erp.report.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.report.client.ReportWmsClient;
import com.fmc.erp.report.dto.InventoryQueryDTO;
import com.fmc.erp.report.dto.client.InventoryAlertDTO;
import com.fmc.erp.report.dto.client.InventoryStatisticsDTO;
import com.fmc.erp.report.service.IInventoryReportService;
import com.fmc.erp.report.vo.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 库存报表服务实现类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryReportServiceImpl implements IInventoryReportService {

    private final ReportWmsClient wmsClient;

    @Override
    public InventoryStatisticsVO getStatistics(InventoryQueryDTO query) {
        InventoryStatisticsVO vo = new InventoryStatisticsVO();

        try {
            Result<InventoryStatisticsDTO> result = wmsClient.getInventoryStatistics(
                    query.getWarehouseId(), query.getCategoryId(), query.getProductCode());

            if (result.isSuccess() && result.getData() != null) {
                InventoryStatisticsDTO data = result.getData();

                // 汇总数据
                InventoryStatisticsVO.InventorySummaryVO summary = new InventoryStatisticsVO.InventorySummaryVO();
                summary.setTotalSkus(data.getTotalSkus());
                summary.setTotalQuantity(data.getTotalQuantity());
                summary.setTotalAmount(data.getTotalAmount());
                summary.setAlertCount(data.getAlertCount());
                vo.setSummary(summary);

                // 按仓库数据
                if (data.getByWarehouse() != null) {
                    List<InventoryStatisticsVO.WarehouseDataVO> byWarehouse = new ArrayList<>();
                    for (InventoryStatisticsDTO.WarehouseDataDTO item : data.getByWarehouse()) {
                        InventoryStatisticsVO.WarehouseDataVO warehouse = new InventoryStatisticsVO.WarehouseDataVO();
                        BeanUtil.copyProperties(item, warehouse);
                        byWarehouse.add(warehouse);
                    }
                    vo.setByWarehouse(byWarehouse);
                }

                // 按分类数据
                if (data.getByCategory() != null) {
                    List<InventoryStatisticsVO.CategoryDataVO> byCategory = new ArrayList<>();
                    for (InventoryStatisticsDTO.CategoryDataDTO item : data.getByCategory()) {
                        InventoryStatisticsVO.CategoryDataVO category = new InventoryStatisticsVO.CategoryDataVO();
                        BeanUtil.copyProperties(item, category);
                        byCategory.add(category);
                    }
                    vo.setByCategory(byCategory);
                }
            }
        } catch (Exception e) {
            log.warn("获取库存统计数据失败: {}", e.getMessage());
            vo.setSummary(new InventoryStatisticsVO.InventorySummaryVO());
        }

        vo.setGeneratedAt(LocalDateTime.now());
        return vo;
    }

    @Override
    public PageResult<InventoryAlertVO> getAlerts(InventoryQueryDTO query) {
        try {
            Result<PageResult<InventoryAlertDTO>> result = wmsClient.getInventoryAlerts(
                    query.getWarehouseId(), query.getAlertType(), query.getPage(), query.getSize());

            if (result.isSuccess() && result.getData() != null) {
                PageResult<InventoryAlertDTO> data = result.getData();
                List<InventoryAlertVO> voList = new ArrayList<>();

                if (data.getRecords() != null) {
                    for (InventoryAlertDTO item : data.getRecords()) {
                        InventoryAlertVO vo = new InventoryAlertVO();
                        BeanUtil.copyProperties(item, vo);
                        voList.add(vo);
                    }
                }

                return PageResult.of(voList, data.getTotal(), data.getSize(), data.getCurrent());
            }
        } catch (Exception e) {
            log.warn("获取库存预警数据失败: {}", e.getMessage());
        }

        return PageResult.empty();
    }

    @Override
    public InventoryTurnoverVO getTurnover(InventoryQueryDTO query) {
        InventoryTurnoverVO vo = new InventoryTurnoverVO();

        InventoryTurnoverVO.PeriodVO period = new InventoryTurnoverVO.PeriodVO();
        period.setStartDate(query.getStartDate());
        period.setEndDate(query.getEndDate());
        vo.setPeriod(period);

        // 汇总数据
        InventoryTurnoverVO.TurnoverSummaryVO summary = new InventoryTurnoverVO.TurnoverSummaryVO();
        summary.setAvgTurnoverRate(BigDecimal.ZERO);
        summary.setAvgTurnoverDays(BigDecimal.ZERO);
        summary.setSlowMovingCount(0);
        summary.setDeadStockCount(0);
        vo.setSummary(summary);

        vo.setRecords(new ArrayList<>());

        return vo;
    }

    @Override
    public WarehouseSummaryVO getWarehouseSummary(InventoryQueryDTO query) {
        WarehouseSummaryVO vo = new WarehouseSummaryVO();

        try {
            Result<InventoryStatisticsDTO> result = wmsClient.getInventoryStatistics(
                    query.getWarehouseId(), null, null);

            if (result.isSuccess() && result.getData() != null) {
                InventoryStatisticsDTO data = result.getData();

                List<WarehouseSummaryVO.WarehouseItemVO> warehouses = new ArrayList<>();
                if (data.getByWarehouse() != null) {
                    for (InventoryStatisticsDTO.WarehouseDataDTO item : data.getByWarehouse()) {
                        WarehouseSummaryVO.WarehouseItemVO warehouse = new WarehouseSummaryVO.WarehouseItemVO();
                        warehouse.setWarehouseId(item.getWarehouseId());
                        warehouse.setWarehouseName(item.getWarehouseName());
                        warehouse.setSkuCount(item.getSkuCount());
                        warehouse.setTotalQuantity(item.getTotalQuantity());
                        warehouse.setTotalAmount(item.getTotalAmount());
                        warehouse.setAlertCount(item.getAlertCount());
                        warehouses.add(warehouse);
                    }
                }
                vo.setWarehouses(warehouses);
            }
        } catch (Exception e) {
            log.warn("获取仓库汇总数据失败: {}", e.getMessage());
            vo.setWarehouses(new ArrayList<>());
        }

        return vo;
    }
}
