package com.fmc.erp.report.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.fmc.erp.common.domain.Result;
import com.fmc.erp.report.client.ReportOrderClient;
import com.fmc.erp.report.dto.SalesQueryDTO;
import com.fmc.erp.report.dto.client.SalesStatisticsDTO;
import com.fmc.erp.report.service.ISalesReportService;
import com.fmc.erp.report.vo.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

/**
 * 销售报表服务实现类
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SalesReportServiceImpl implements ISalesReportService {

    private final ReportOrderClient orderClient;

    @Override
    public SalesDailyVO getDailyReport(SalesQueryDTO query) {
        String date = query.getDate();
        if (date == null) {
            date = LocalDate.now().format(DateTimeFormatter.ISO_DATE);
        }

        SalesDailyVO vo = new SalesDailyVO();
        vo.setReportDate(date);

        try {
            Result<SalesStatisticsDTO> result = orderClient.getSalesStatistics(
                    date, date, query.getWarehouseId(), query.getCustomerId());

            if (result.isSuccess() && result.getData() != null) {
                SalesStatisticsDTO data = result.getData();

                // 汇总数据
                SalesDailyVO.SalesSummaryVO summary = new SalesDailyVO.SalesSummaryVO();
                summary.setOrderCount(data.getOrderCount());
                summary.setTotalAmount(data.getTotalAmount());
                summary.setTotalQuantity(data.getTotalQuantity());
                summary.setCustomerCount(data.getCustomerCount());
                summary.setAvgOrderAmount(data.getAvgOrderAmount());
                vo.setSummary(summary);

                // 按小时数据
                if (data.getByHour() != null) {
                    List<SalesDailyVO.HourlyDataVO> byHour = new ArrayList<>();
                    for (SalesStatisticsDTO.HourlyDataDTO item : data.getByHour()) {
                        SalesDailyVO.HourlyDataVO hourly = new SalesDailyVO.HourlyDataVO();
                        BeanUtil.copyProperties(item, hourly);
                        byHour.add(hourly);
                    }
                    vo.setByHour(byHour);
                }

                // 按客户数据
                if (data.getByCustomer() != null) {
                    List<SalesDailyVO.CustomerDataVO> byCustomer = new ArrayList<>();
                    for (SalesStatisticsDTO.CustomerDataDTO item : data.getByCustomer()) {
                        SalesDailyVO.CustomerDataVO customer = new SalesDailyVO.CustomerDataVO();
                        BeanUtil.copyProperties(item, customer);
                        byCustomer.add(customer);
                    }
                    vo.setByCustomer(byCustomer);
                }

                // 热门商品
                if (data.getTopProducts() != null) {
                    List<SalesDailyVO.ProductDataVO> topProducts = new ArrayList<>();
                    for (SalesStatisticsDTO.ProductDataDTO item : data.getTopProducts()) {
                        SalesDailyVO.ProductDataVO product = new SalesDailyVO.ProductDataVO();
                        BeanUtil.copyProperties(item, product);
                        topProducts.add(product);
                    }
                    vo.setTopProducts(topProducts);
                }
            }
        } catch (Exception e) {
            log.warn("获取销售日报数据失败: {}", e.getMessage());
            // 返回空数据
            vo.setSummary(new SalesDailyVO.SalesSummaryVO());
        }

        vo.setGeneratedAt(LocalDateTime.now());
        return vo;
    }

    @Override
    public SalesMonthlyVO getMonthlyReport(SalesQueryDTO query) {
        int year = query.getYear() != null ? query.getYear() : LocalDate.now().getYear();
        int month = query.getMonth() != null ? query.getMonth() : LocalDate.now().getMonthValue();

        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.with(TemporalAdjusters.lastDayOfMonth());

        String start = startDate.format(DateTimeFormatter.ISO_DATE);
        String end = endDate.format(DateTimeFormatter.ISO_DATE);

        SalesMonthlyVO vo = new SalesMonthlyVO();
        vo.setReportMonth(year + "-" + String.format("%02d", month));

        try {
            Result<SalesStatisticsDTO> result = orderClient.getSalesStatistics(
                    start, end, query.getWarehouseId(), null);

            if (result.isSuccess() && result.getData() != null) {
                SalesStatisticsDTO data = result.getData();

                // 汇总数据
                SalesMonthlyVO.MonthlySummaryVO summary = new SalesMonthlyVO.MonthlySummaryVO();
                summary.setOrderCount(data.getOrderCount());
                summary.setTotalAmount(data.getTotalAmount());
                summary.setTotalQuantity(data.getTotalQuantity());
                summary.setCustomerCount(data.getCustomerCount());
                summary.setAvgOrderAmount(data.getAvgOrderAmount());
                summary.setGrowthRate(BigDecimal.ZERO); // TODO: 计算增长率
                vo.setSummary(summary);
            }
        } catch (Exception e) {
            log.warn("获取销售月报数据失败: {}", e.getMessage());
            vo.setSummary(new SalesMonthlyVO.MonthlySummaryVO());
        }

        return vo;
    }

    @Override
    public SalesRankingVO getCustomerRanking(SalesQueryDTO query) {
        SalesRankingVO vo = new SalesRankingVO();

        SalesRankingVO.PeriodVO period = new SalesRankingVO.PeriodVO();
        period.setStartDate(query.getStartDate());
        period.setEndDate(query.getEndDate());
        vo.setPeriod(period);

        try {
            Result<SalesStatisticsDTO> result = orderClient.getSalesStatistics(
                    query.getStartDate(), query.getEndDate(), null, null);

            if (result.isSuccess() && result.getData() != null) {
                SalesStatisticsDTO data = result.getData();

                List<SalesRankingVO.RankingItemVO> ranking = new ArrayList<>();
                if (data.getByCustomer() != null) {
                    int rank = 1;
                    for (SalesStatisticsDTO.CustomerDataDTO item : data.getByCustomer()) {
                        SalesRankingVO.RankingItemVO rankingItem = new SalesRankingVO.RankingItemVO();
                        rankingItem.setRank(rank++);
                        rankingItem.setCustomerId(item.getCustomerId());
                        rankingItem.setCustomerName(item.getCustomerName());
                        rankingItem.setOrderCount(item.getOrderCount());
                        rankingItem.setTotalAmount(item.getAmount());
                        ranking.add(rankingItem);
                    }
                }
                vo.setRanking(ranking);
            }
        } catch (Exception e) {
            log.warn("获取客户销售排行失败: {}", e.getMessage());
            vo.setRanking(new ArrayList<>());
        }

        return vo;
    }

    @Override
    public SalesRankingVO getProductRanking(SalesQueryDTO query) {
        SalesRankingVO vo = new SalesRankingVO();

        SalesRankingVO.PeriodVO period = new SalesRankingVO.PeriodVO();
        period.setStartDate(query.getStartDate());
        period.setEndDate(query.getEndDate());
        vo.setPeriod(period);

        try {
            Result<SalesStatisticsDTO> result = orderClient.getSalesStatistics(
                    query.getStartDate(), query.getEndDate(), null, null);

            if (result.isSuccess() && result.getData() != null) {
                SalesStatisticsDTO data = result.getData();

                List<SalesRankingVO.RankingItemVO> ranking = new ArrayList<>();
                if (data.getTopProducts() != null) {
                    int rank = 1;
                    for (SalesStatisticsDTO.ProductDataDTO item : data.getTopProducts()) {
                        SalesRankingVO.RankingItemVO rankingItem = new SalesRankingVO.RankingItemVO();
                        rankingItem.setRank(rank++);
                        rankingItem.setProductId(item.getProductId());
                        rankingItem.setProductName(item.getProductName());
                        rankingItem.setTotalQuantity(item.getQuantity());
                        rankingItem.setTotalAmount(item.getAmount());
                        ranking.add(rankingItem);
                    }
                }
                vo.setRanking(ranking);
            }
        } catch (Exception e) {
            log.warn("获取商品销售排行失败: {}", e.getMessage());
            vo.setRanking(new ArrayList<>());
        }

        return vo;
    }

    @Override
    public SalespersonPerformanceVO getSalespersonPerformance(SalesQueryDTO query) {
        SalespersonPerformanceVO vo = new SalespersonPerformanceVO();

        SalespersonPerformanceVO.PeriodVO period = new SalespersonPerformanceVO.PeriodVO();
        period.setStartDate(query.getStartDate());
        period.setEndDate(query.getEndDate());
        vo.setPeriod(period);

        // TODO: 实现销售员业绩统计
        vo.setPerformance(new ArrayList<>());

        return vo;
    }

    @Override
    public SalesTrendVO getSalesTrend(SalesQueryDTO query) {
        SalesTrendVO vo = new SalesTrendVO();

        SalesTrendVO.PeriodVO period = new SalesTrendVO.PeriodVO();
        period.setStartDate(query.getStartDate());
        period.setEndDate(query.getEndDate());
        vo.setPeriod(period);
        vo.setGranularity(query.getGranularity());

        try {
            Result<SalesStatisticsDTO> result = orderClient.getSalesStatistics(
                    query.getStartDate(), query.getEndDate(), query.getWarehouseId(), query.getCustomerId());

            if (result.isSuccess() && result.getData() != null) {
                SalesStatisticsDTO data = result.getData();

                // 趋势数据
                List<SalesTrendVO.TrendItemVO> trend = new ArrayList<>();
                // TODO: 根据粒度生成趋势数据
                vo.setTrend(trend);

                // 对比数据
                SalesTrendVO.ComparisonVO comparison = new SalesTrendVO.ComparisonVO();
                SalesTrendVO.PeriodDataVO current = new SalesTrendVO.PeriodDataVO();
                current.setTotalAmount(data.getTotalAmount());
                current.setOrderCount(data.getOrderCount());
                comparison.setCurrentPeriod(current);
                comparison.setGrowthRate(BigDecimal.ZERO);
                vo.setComparison(comparison);
            }
        } catch (Exception e) {
            log.warn("获取销售趋势失败: {}", e.getMessage());
            vo.setTrend(new ArrayList<>());
        }

        return vo;
    }
}
