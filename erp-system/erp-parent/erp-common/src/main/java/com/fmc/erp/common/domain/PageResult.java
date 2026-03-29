package com.fmc.erp.common.domain;

import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.Data;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * 分页响应结果
 * <p>
 * 与MyBatis-Plus的IPage对齐的分页响应格式
 * </p>
 *
 * @param <T> 数据类型
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Data
public class PageResult<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 数据列表
     */
    private List<T> records;

    /**
     * 总记录数
     */
    private long total;

    /**
     * 每页大小
     */
    private long size;

    /**
     * 当前页码
     */
    private long current;

    /**
     * 总页数
     */
    private long pages;

    /**
     * 构造方法
     */
    public PageResult() {
    }

    /**
     * 从MyBatis-Plus的IPage创建分页结果
     *
     * @param page MyBatis-Plus分页对象
     * @param <T>  数据类型
     * @return 分页响应结果
     */
    public static <T> PageResult<T> of(IPage<T> page) {
        PageResult<T> result = new PageResult<>();
        result.setRecords(page.getRecords());
        result.setTotal(page.getTotal());
        result.setSize(page.getSize());
        result.setCurrent(page.getCurrent());
        result.setPages(page.getPages());
        return result;
    }

    /**
     * 创建空分页结果
     *
     * @param <T> 数据类型
     * @return 空分页响应结果
     */
    public static <T> PageResult<T> empty() {
        PageResult<T> result = new PageResult<>();
        result.setRecords(Collections.emptyList());
        result.setTotal(0);
        result.setSize(10);
        result.setCurrent(1);
        result.setPages(0);
        return result;
    }

    /**
     * 创建分页结果（手动设置参数）
     *
     * @param records 数据列表
     * @param total   总记录数
     * @param size    每页大小
     * @param current 当前页码
     * @param <T>     数据类型
     * @return 分页响应结果
     */
    public static <T> PageResult<T> of(List<T> records, long total, long size, long current) {
        PageResult<T> result = new PageResult<>();
        result.setRecords(records);
        result.setTotal(total);
        result.setSize(size);
        result.setCurrent(current);
        result.setPages(total == 0 ? 0 : (total + size - 1) / size);
        return result;
    }
}
