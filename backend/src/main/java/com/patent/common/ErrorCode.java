package com.patent.common;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorCode {

    SUCCESS(200, "操作成功"),
    SYSTEM_ERROR(500, "系统错误"),
    PARAM_ERROR(400, "参数错误"),
    UNAUTHORIZED(401, "未授权访问"),
    FORBIDDEN(403, "权限不足"),

    PATENT_NOT_FOUND(1001, "专利不存在"),
    PATENT_NUMBER_EXISTS(1002, "专利号已存在"),
    PATENT_NUMBER_EMPTY(1003, "专利号不能为空"),
    PATENT_TITLE_EMPTY(1004, "专利名称不能为空"),
    PATENT_TYPE_EMPTY(1005, "专利类型不能为空"),
    PATENT_STATUS_EMPTY(1006, "专利状态不能为空"),

    USER_NOT_FOUND(2001, "用户不存在"),
    USERNAME_EXISTS(2002, "用户名已存在"),
    EMAIL_EXISTS(2003, "邮箱已被注册"),
    USERNAME_OR_PASSWORD_ERROR(2004, "用户名或密码错误"),
    USER_DISABLED(2005, "用户已被禁用"),

    REVIEW_TASK_NOT_FOUND(3001, "审查任务不存在"),
    REVIEW_TASK_STATUS_INVALID(3002, "任务状态无效"),
    REVIEW_TASK_NOT_ASSIGNED(3003, "您不是此任务的负责人"),

    REVIEW_COMMENT_NOT_FOUND(4001, "评论不存在"),
    REVIEW_COMMENT_NOT_OWNER(4002, "只能修改或删除自己的评论"),
    REVIEW_COMMENT_HAS_REPLIES(4003, "该评论有回复，无法删除"),

    FILE_UPLOAD_ERROR(5001, "文件上传失败"),
    FILE_NOT_FOUND(5002, "文件不存在"),

    PARAM_LENGTH_EXCEED(6001, "参数长度超出限制"),
    PARAM_FORMAT_ERROR(6002, "参数格式错误"),
    ASSIGNED_USER_NOT_FOUND(6003, "分配的用户不存在")
    ;

    private final int code;
    private final String message;
}
