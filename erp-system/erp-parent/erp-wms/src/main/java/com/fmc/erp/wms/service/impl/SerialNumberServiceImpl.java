package com.fmc.erp.wms.service.impl;

import com.fmc.erp.wms.service.ISerialNumberService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

/**
 * 单据编号生成服务实现类
 * <p>
 * 使用Redis的increment操作实现分布式唯一序号
 * Key格式：erp:wms:seq:{prefix}:{yyyyMMdd}
 * 编号格式：{prefix}{yyyyMMdd}{4位序号}
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SerialNumberServiceImpl implements ISerialNumberService {

    private final StringRedisTemplate stringRedisTemplate;

    /**
     * Redis Key前缀
     */
    private static final String REDIS_KEY_PREFIX = "erp:wms:seq:";

    /**
     * 序号格式化模板（4位）
     */
    private static final String SERIAL_FORMAT = "%04d";

    /**
     * 日期格式
     */
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    /**
     * Key过期时间（2天，防止旧Key堆积）
     */
    private static final long EXPIRE_DAYS = 2;

    /**
     * 批次号前缀
     */
    private static final String BATCH_PREFIX = "B";

    @Override
    public String generateSerialNumber(String prefix) {
        String dateStr = LocalDate.now().format(DATE_FORMATTER);
        String key = buildRedisKey(prefix, dateStr);

        // 使用Redis increment操作获取自增序号
        Long serial = stringRedisTemplate.opsForValue().increment(key);

        // 设置过期时间（首次创建时设置）
        if (serial != null && serial == 1) {
            stringRedisTemplate.expire(key, EXPIRE_DAYS, TimeUnit.DAYS);
        }

        // 格式化序号为4位
        String serialStr = String.format(SERIAL_FORMAT, serial);

        String result = prefix + dateStr + serialStr;
        log.debug("生成单据编号: {}", result);

        return result;
    }

    @Override
    public String generateBatchNo() {
        return generateSerialNumber(BATCH_PREFIX);
    }

    /**
     * 构建Redis Key
     *
     * @param prefix  单据前缀
     * @param dateStr 日期字符串
     * @return Redis Key
     */
    private String buildRedisKey(String prefix, String dateStr) {
        return REDIS_KEY_PREFIX + prefix + ":" + dateStr;
    }
}
