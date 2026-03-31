package com.fmc.erp.wms.service;

/**
 * 单据编号生成服务接口
 * <p>
 * 提供各类单据编号的生成功能，基于Redis实现分布式唯一序号
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
public interface ISerialNumberService {

    /**
     * 生成单据编号
     * <p>
     * 格式：{prefix}{yyyyMMdd}{4位序号}
     * 示例：IN202603310001
     * </p>
     *
     * @param prefix 单据前缀（如 IN-入库、OUT-出库、RS-预留等）
     * @return 单据编号
     */
    String generateSerialNumber(String prefix);

    /**
     * 生成批次号
     * <p>
     * 格式：B{yyyyMMdd}{4位序号}
     * 示例：B202603310001
     * </p>
     *
     * @return 批次号
     */
    String generateBatchNo();
}
