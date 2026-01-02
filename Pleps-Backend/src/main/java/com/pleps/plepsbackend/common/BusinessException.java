package com.pleps.plepsbackend.common;

/**
 * 业务异常类
 */
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(String message) {
        super(message);
        this.code = 500;
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.code = errorCode.getCode();
    }

    public int getCode() {
        return code;
    }

    /**
     * 常用错误码枚举
     */
    public enum ErrorCode {
        PARAM_ERROR(400, "参数错误"),
        UNAUTHORIZED(401, "未登录或Token已过期"),
        FORBIDDEN(403, "无权限访问"),
        NOT_FOUND(404, "资源不存在"),
        INTERNAL_ERROR(500, "服务器内部错误"),

        USER_NOT_FOUND(1001, "用户不存在"),
        USER_EXISTS(1002, "用户名已存在"),
        EMAIL_EXISTS(1003, "邮箱已被注册"),
        PASSWORD_ERROR(1004, "密码错误"),

        TASK_NOT_FOUND(2001, "任务不存在"),
        COURSE_NOT_FOUND(3001, "课程不存在"),
        POMODORO_NOT_FOUND(4001, "番茄钟记录不存在"),
        POMODORO_ALREADY_RUNNING(4002, "已有正在进行的番茄钟");

        private final int code;
        private final String message;

        ErrorCode(int code, String message) {
            this.code = code;
            this.message = message;
        }

        public int getCode() { return code; }
        public String getMessage() { return message; }
    }
}
