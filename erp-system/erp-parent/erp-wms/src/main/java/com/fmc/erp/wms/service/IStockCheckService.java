package com.fmc.erp.wms.service;

import com.fmc.erp.common.domain.PageResult;
import com.fmc.erp.wms.dto.StockCheckCreateDTO;
import com.fmc.erp.wms.dto.StockCheckItemDTO;
import com.fmc.erp.wms.dto.StockCheckQueryDTO;
import com.fmc.erp.wms.vo.StockCheckDetailVO;
import com.fmc.erp.wms.vo.StockCheckVO;

/**
 * 库存盘点服务接口
 * <p>
 * 提供盘点单的创建、开始盘点、录入结果、提交审核、完成盘点等功能
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface IStockCheckService {

    /**
     * 创建盘点单（自动加载库存快照生成明细）
     *
     * @param dto 创建DTO
     * @return 盘点单ID
     */
    Long createStockCheck(StockCheckCreateDTO dto);

    /**
     * 开始盘点（待盘点 → 盘点中，冻结相关库存）
     *
     * @param checkId 盘点单ID
     */
    void startStockCheck(Long checkId);

    /**
     * 录入盘点结果（单个明细）
     *
     * @param dto 盘点明细DTO
     */
    void recordCheckItem(StockCheckItemDTO dto);

    /**
     * 提交审核（盘点中 → 待审核）
     *
     * @param checkId 盘点单ID
     */
    void submitStockCheck(Long checkId);

    /**
     * 完成盘点（待审核 → 已完成，解冻库存，调整差异）
     *
     * @param checkId 盘点单ID
     */
    void completeStockCheck(Long checkId);

    /**
     * 取消盘点
     * <p>
     * 仅待盘点、盘点中状态可取消，盘点中状态需解冻库存
     * </p>
     *
     * @param checkId 盘点单ID
     */
    void cancelStockCheck(Long checkId);

    /**
     * 查询盘点单详情
     *
     * @param checkId 盘点单ID
     * @return 盘点单详情
     */
    StockCheckDetailVO getStockCheckDetail(Long checkId);

    /**
     * 分页查询盘点单列表
     *
     * @param dto 查询DTO
     * @return 分页结果
     */
    PageResult<StockCheckVO> pageStockCheck(StockCheckQueryDTO dto);
}
