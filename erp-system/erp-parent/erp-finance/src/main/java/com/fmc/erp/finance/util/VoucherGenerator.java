package com.fmc.erp.finance.util;

import com.fmc.erp.finance.dto.VoucherCreateDTO;
import com.fmc.erp.finance.dto.VoucherEntryDTO;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 自动凭证生成工具
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Component
public class VoucherGenerator {

    /**
     * 生成销售出库凭证
     *
     * @param customerId    客户ID
     * @param customerName  客户名称
     * @param saleAmount    销售金额
     * @param costAmount    成本金额
     * @param sourceNo      来源单号
     * @return 凭证创建DTO
     */
    public VoucherCreateDTO generateSalesVoucher(Long customerId, String customerName,
                                                  BigDecimal saleAmount, BigDecimal costAmount,
                                                  String sourceNo) {
        VoucherCreateDTO dto = new VoucherCreateDTO();
        dto.setVoucherType(4); // 销售凭证
        dto.setVoucherDate(LocalDate.now().toString());
        dto.setSourceType("OUTBOUND");
        dto.setSourceNo(sourceNo);
        dto.setDescription("销售出库凭证");

        List<VoucherEntryDTO> entries = new ArrayList<>();

        // 借：应收账款
        VoucherEntryDTO entry1 = new VoucherEntryDTO();
        entry1.setAccountCode("1122");
        entry1.setAccountName("应收账款");
        entry1.setDebitAmount(saleAmount);
        entry1.setCreditAmount(BigDecimal.ZERO);
        entry1.setCustomerId(customerId);
        entry1.setDescription("应收" + customerName + "货款");
        entries.add(entry1);

        // 贷：主营业务收入
        VoucherEntryDTO entry2 = new VoucherEntryDTO();
        entry2.setAccountCode("6001");
        entry2.setAccountName("主营业务收入");
        entry2.setDebitAmount(BigDecimal.ZERO);
        entry2.setCreditAmount(saleAmount);
        entry2.setDescription("销售出库收入");
        entries.add(entry2);

        // 借：主营业务成本
        VoucherEntryDTO entry3 = new VoucherEntryDTO();
        entry3.setAccountCode("6401");
        entry3.setAccountName("主营业务成本");
        entry3.setDebitAmount(costAmount);
        entry3.setCreditAmount(BigDecimal.ZERO);
        entry3.setDescription("销售出库成本");
        entries.add(entry3);

        // 贷：库存商品
        VoucherEntryDTO entry4 = new VoucherEntryDTO();
        entry4.setAccountCode("1405");
        entry4.setAccountName("库存商品");
        entry4.setDebitAmount(BigDecimal.ZERO);
        entry4.setCreditAmount(costAmount);
        entry4.setDescription("销售出库");
        entries.add(entry4);

        dto.setEntries(entries);
        return dto;
    }

    /**
     * 生成收款凭证
     *
     * @param customerId     客户ID
     * @param customerName   客户名称
     * @param receiptAmount  收款金额
     * @param settleAmount   核销金额
     * @param discountAmount 优惠金额
     * @param accountId      账户ID
     * @param sourceNo       来源单号
     * @return 凭证创建DTO
     */
    public VoucherCreateDTO generateReceiptVoucher(Long customerId, String customerName,
                                                    BigDecimal receiptAmount, BigDecimal settleAmount,
                                                    BigDecimal discountAmount, Long accountId,
                                                    String sourceNo) {
        VoucherCreateDTO dto = new VoucherCreateDTO();
        dto.setVoucherType(1); // 收款凭证
        dto.setVoucherDate(LocalDate.now().toString());
        dto.setSourceType("RECEIPT");
        dto.setSourceNo(sourceNo);
        dto.setDescription("客户收款凭证");

        List<VoucherEntryDTO> entries = new ArrayList<>();

        // 借：银行存款
        VoucherEntryDTO entry1 = new VoucherEntryDTO();
        entry1.setAccountCode("1002");
        entry1.setAccountName("银行存款");
        entry1.setDebitAmount(receiptAmount);
        entry1.setCreditAmount(BigDecimal.ZERO);
        entry1.setDescription("收到" + customerName + "货款");
        entries.add(entry1);

        // 贷：应收账款
        VoucherEntryDTO entry2 = new VoucherEntryDTO();
        entry2.setAccountCode("1122");
        entry2.setAccountName("应收账款");
        entry2.setDebitAmount(BigDecimal.ZERO);
        entry2.setCreditAmount(settleAmount);
        entry2.setCustomerId(customerId);
        entry2.setDescription("核销" + customerName + "应收款");
        entries.add(entry2);

        // 借：财务费用-现金折扣（如有优惠）
        if (discountAmount != null && discountAmount.compareTo(BigDecimal.ZERO) > 0) {
            VoucherEntryDTO entry3 = new VoucherEntryDTO();
            entry3.setAccountCode("6603");
            entry3.setAccountName("财务费用-现金折扣");
            entry3.setDebitAmount(discountAmount);
            entry3.setCreditAmount(BigDecimal.ZERO);
            entry3.setDescription("现金折扣");
            entries.add(entry3);
        }

        dto.setEntries(entries);
        return dto;
    }

    /**
     * 生成付款凭证
     *
     * @param supplierId     供应商ID
     * @param supplierName   供应商名称
     * @param paymentAmount  付款金额
     * @param settleAmount   核销金额
     * @param discountAmount 优惠金额
     * @param sourceNo       来源单号
     * @return 凭证创建DTO
     */
    public VoucherCreateDTO generatePaymentVoucher(Long supplierId, String supplierName,
                                                    BigDecimal paymentAmount, BigDecimal settleAmount,
                                                    BigDecimal discountAmount, String sourceNo) {
        VoucherCreateDTO dto = new VoucherCreateDTO();
        dto.setVoucherType(2); // 付款凭证
        dto.setVoucherDate(LocalDate.now().toString());
        dto.setSourceType("PAYMENT");
        dto.setSourceNo(sourceNo);
        dto.setDescription("供应商付款凭证");

        List<VoucherEntryDTO> entries = new ArrayList<>();

        // 借：应付账款
        VoucherEntryDTO entry1 = new VoucherEntryDTO();
        entry1.setAccountCode("2202");
        entry1.setAccountName("应付账款");
        entry1.setDebitAmount(settleAmount);
        entry1.setCreditAmount(BigDecimal.ZERO);
        entry1.setSupplierId(supplierId);
        entry1.setDescription("核销" + supplierName + "应付款");
        entries.add(entry1);

        // 借：财务费用-现金折扣（如有优惠）
        if (discountAmount != null && discountAmount.compareTo(BigDecimal.ZERO) > 0) {
            VoucherEntryDTO entry2 = new VoucherEntryDTO();
            entry2.setAccountCode("6603");
            entry2.setAccountName("财务费用-现金折扣");
            entry2.setDebitAmount(discountAmount);
            entry2.setCreditAmount(BigDecimal.ZERO);
            entry2.setDescription("现金折扣");
            entries.add(entry2);
        }

        // 贷：银行存款
        VoucherEntryDTO entry3 = new VoucherEntryDTO();
        entry3.setAccountCode("1002");
        entry3.setAccountName("银行存款");
        entry3.setDebitAmount(BigDecimal.ZERO);
        entry3.setCreditAmount(paymentAmount);
        entry3.setDescription("支付" + supplierName + "货款");
        entries.add(entry3);

        dto.setEntries(entries);
        return dto;
    }

    /**
     * 获取会计期间
     *
     * @param date 日期
     * @return 会计期间（YYYY-MM）
     */
    public String getAccountingPeriod(LocalDate date) {
        return date.format(DateTimeFormatter.ofPattern("yyyy-MM"));
    }
}
