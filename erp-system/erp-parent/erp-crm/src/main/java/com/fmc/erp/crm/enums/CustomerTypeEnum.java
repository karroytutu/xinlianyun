package com.fmc.erp.crm.enums;

import lombok.Getter;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 客户类型枚举
 * <p>
 * 定义不同类型的客户及其默认信用额度和账期
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
public enum CustomerTypeEnum {

    /**
     * 超市：中小型超市，订单量中等
     */
    SUPERMARKET(1, "超市", new BigDecimal("30000"), 15),

    /**
     * 便利店：便利店、小卖部，订单量小，频率高
     */
    CONVENIENCE_STORE(2, "便利店", new BigDecimal("10000"), 15),

    /**
     * 二批商：二级批发商，订单量大，自提为主
     */
    WHOLESALER(3, "二批商", new BigDecimal("50000"), 30),

    /**
     * KA客户：重点大客户，订单量大，账期长
     */
    KA_CUSTOMER(4, "KA客户", new BigDecimal("100000"), 60);

    /**
     * 类型编码
     */
    private final Integer code;

    /**
     * 类型名称
     */
    private final String name;

    /**
     * 默认信用额度
     */
    private final BigDecimal defaultCreditLimit;

    /**
     * 默认账期（天）
     */
    private final int defaultPaymentDays;

    CustomerTypeEnum(Integer code, String name, BigDecimal defaultCreditLimit, int defaultPaymentDays) {
        this.code = code;
        this.name = name;
        this.defaultCreditLimit = defaultCreditLimit;
        this.defaultPaymentDays = defaultPaymentDays;
    }

    /**
     * 根据编码获取枚举
     *
     * @param code 编码
     * @return 枚举对象，未找到返回null
     */
    public static CustomerTypeEnum getByCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (CustomerTypeEnum value : values()) {
            if (value.getCode().equals(code)) {
                return value;
            }
        }
        return null;
    }

    /**
     * 根据编码获取名称
     *
     * @param code 编码
     * @return 名称，未找到返回空字符串
     */
    public static String getNameByCode(Integer code) {
        CustomerTypeEnum enumValue = getByCode(code);
        return enumValue != null ? enumValue.getName() : "";
    }

    /**
     * 获取编码到名称的映射
     *
     * @return 编码-名称映射
     */
    public static Map<Integer, String> toMap() {
        return Arrays.stream(values())
                .collect(Collectors.toMap(CustomerTypeEnum::getCode, CustomerTypeEnum::getName));
    }
}
