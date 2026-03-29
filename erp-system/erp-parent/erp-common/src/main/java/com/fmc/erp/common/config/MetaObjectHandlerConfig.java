package com.fmc.erp.common.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.fmc.erp.common.util.SecurityUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * MyBatis-Plus自动填充处理器
 * <p>
 * 自动填充实体类中的通用字段：
 * - 插入时：createdAt, createdBy, updatedAt, updatedBy, isDeleted, version
 * - 更新时：updatedAt, updatedBy
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Slf4j
@Component
public class MetaObjectHandlerConfig implements MetaObjectHandler {

    /**
     * 插入时的填充策略
     *
     * @param metaObject 元对象
     */
    @Override
    public void insertFill(MetaObject metaObject) {
        LocalDateTime now = LocalDateTime.now();
        Long currentUserId = SecurityUtil.getCurrentUserId();

        // 填充创建时间
        this.strictInsertFill(metaObject, "createdAt", LocalDateTime.class, now);

        // 填充创建人
        this.strictInsertFill(metaObject, "createdBy", Long.class, currentUserId);

        // 填充更新时间
        this.strictInsertFill(metaObject, "updatedAt", LocalDateTime.class, now);

        // 填充更新人
        this.strictInsertFill(metaObject, "updatedBy", Long.class, currentUserId);

        // 填充删除标记（0-未删除）
        this.strictInsertFill(metaObject, "isDeleted", Integer.class, 0);

        // 填充版本号（乐观锁）
        this.strictInsertFill(metaObject, "version", Long.class, 0L);

        log.debug("插入自动填充: createdAt={}, createdBy={}", now, currentUserId);
    }

    /**
     * 更新时的填充策略
     *
     * @param metaObject 元对象
     */
    @Override
    public void updateFill(MetaObject metaObject) {
        LocalDateTime now = LocalDateTime.now();
        Long currentUserId = SecurityUtil.getCurrentUserId();

        // 填充更新时间
        this.strictUpdateFill(metaObject, "updatedAt", LocalDateTime.class, now);

        // 填充更新人
        this.strictUpdateFill(metaObject, "updatedBy", Long.class, currentUserId);

        log.debug("更新自动填充: updatedAt={}, updatedBy={}", now, currentUserId);
    }
}
