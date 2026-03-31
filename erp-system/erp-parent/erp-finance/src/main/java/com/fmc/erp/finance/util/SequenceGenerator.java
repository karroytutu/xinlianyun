package com.fmc.erp.finance.util;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.TimeUnit;

/**
 * 单据编号生成器
 * <p>
 * 使用Redis INCR生成自增序号
 * 格式：前缀 + YYYYMMDD + 4位序号
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Component
@RequiredArgsConstructor
public class SequenceGenerator {

    private final StringRedisTemplate stringRedisTemplate;

    /**
     * Redis Key前缀
     */
    private static final String SEQ_KEY_PREFIX = "erp:finance:seq:";

    /**
     * 应收编号前缀
     */
    public static final String RECEIVABLE_PREFIX = "AR";

    /**
     * 应付编号前缀
     */
    public static final String PAYABLE_PREFIX = "AP";

    /**
     * 收款单编号前缀
     */
    public static final String RECEIPT_PREFIX = "RC";

    /**
     * 付款单编号前缀
     */
    public static final String PAYMENT_PREFIX = "PY";

    /**
     * 凭证编号前缀
     */
    public static final String VOUCHER_PREFIX = "VQ";

    /**
     * 核销单编号前缀
     */
    public static final String SETTLEMENT_PREFIX = "ST";

    /**
     * 生成应收编号
     *
     * @return 应收编号
     */
    public String generateReceivableNo() {
        return generateNo(RECEIVABLE_PREFIX);
    }

    /**
     * 生成应付编号
     *
     * @return 应付编号
     */
    public String generatePayableNo() {
        return generateNo(PAYABLE_PREFIX);
    }

    /**
     * 生成收款单编号
     *
     * @return 收款单编号
     */
    public String generateReceiptNo() {
        return generateNo(RECEIPT_PREFIX);
    }

    /**
     * 生成付款单编号
     *
     * @return 付款单编号
     */
    public String generatePaymentNo() {
        return generateNo(PAYMENT_PREFIX);
    }

    /**
     * 生成凭证编号
     *
     * @return 凭证编号
     */
    public String generateVoucherNo() {
        return generateNo(VOUCHER_PREFIX);
    }

    /**
     * 生成核销单编号
     *
     * @return 核销单编号
     */
    public String generateSettlementNo() {
        return generateNo(SETTLEMENT_PREFIX);
    }

    /**
     * 生成编号
     *
     * @param prefix 前缀
     * @return 编号
     */
    private String generateNo(String prefix) {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String key = SEQ_KEY_PREFIX + prefix + ":" + dateStr;

        Long seq = stringRedisTemplate.opsForValue().increment(key);
        if (seq == null) {
            seq = 1L;
        }

        // 设置过期时间为2天
        if (seq == 1) {
            stringRedisTemplate.expire(key, 2, TimeUnit.DAYS);
        }

        return String.format("%s%s%04d", prefix, dateStr, seq);
    }
}
