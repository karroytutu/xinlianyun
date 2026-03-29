package com.fmc.erp.common.exception;

import com.fmc.erp.common.enums.ResultCodeEnum;
import lombok.Getter;

/**
 * 业务异常
 * <p>
 * 用于表示业务逻辑层面的异常，如参数校验失败、业务规则冲突等。
 * 与系统异常区分，业务异常通常有明确的错误码和友好的错误消息。
 * </p>
 *
 * @author FMC ERP Team
 * @since 1.0.0
 */
@Getter
public class BizException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * 错误码
     */
    private final int code;

    /**
     * 错误消息
     */
    private final String message;

    /**
     * 构造业务异常（使用错误码枚举）
     *
     * @param resultCode 错误码枚举
     */
    public BizException(ResultCodeEnum resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
        this.message = resultCode.getMessage();
    }

    /**
     * 构造业务异常（使用错误码枚举，自定义消息）
     *
     * @param resultCode 错误码枚举
     * @param message    自定义错误消息
     */
    public BizException(ResultCodeEnum resultCode, String message) {
        super(message);
        this.code = resultCode.getCode();
        this.message = message;
    }

    /**
     * 构造业务异常（自定义错误码和消息）
     *
     * @param code    错误码
     * @param message 错误消息
     */
    public BizException(int code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    /**
     * 构造业务异常（自定义错误码、消息和原因）
     *
     * @param code    错误码
     * @param message 错误消息
     * @param cause   异常原因
     */
    public BizException(int code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.message = message;
    }
}
