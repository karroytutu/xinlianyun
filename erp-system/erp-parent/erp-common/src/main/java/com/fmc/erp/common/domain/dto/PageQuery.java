package com.fmc.erp.common.domain.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

import java.io.Serializable;

/**
 * 通用分页查询参数
 * <p>
 * 用于接收分页查询请求参数
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PageQuery implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 默认页码
     */
    private static final int DEFAULT_PAGE = 1;

    /**
     * 默认每页大小
     */
    private static final int DEFAULT_SIZE = 10;

    /**
     * 最大每页大小
     */
    private static final int MAX_SIZE = 100;

    /**
     * 页码（从1开始）
     */
    @Min(value = 1, message = "页码必须大于等于1")
    private Integer page = DEFAULT_PAGE;

    /**
     * 每页大小
     */
    @Min(value = 1, message = "每页大小必须大于等于1")
    @Max(value = MAX_SIZE, message = "每页大小不能超过" + MAX_SIZE)
    private Integer size = DEFAULT_SIZE;

    /**
     * 排序字段
     */
    private String sort;

    /**
     * 排序方向：asc-升序，desc-降序
     */
    private String order = "desc";

    /**
     * 获取MyBatis-Plus分页对象
     *
     * @param <T> 数据类型
     * @return 分页对象
     */
    public <T> com.baomidou.mybatisplus.extension.plugins.pagination.Page<T> toPage() {
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<T> pageParam =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(this.page, this.size);
        // 排序处理
        if (sort != null && !sort.isEmpty()) {
            boolean isAsc = "asc".equalsIgnoreCase(order);
            pageParam.addOrder(new com.baomidou.mybatisplus.core.metadata.OrderItem()
                    .setColumn(sort)
                    .setAsc(isAsc));
        }
        return pageParam;
    }

    /**
     * 获取偏移量（用于自定义分页）
     *
     * @return 偏移量
     */
    public long getOffset() {
        return (long) (page - 1) * size;
    }
}
