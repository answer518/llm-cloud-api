package com.nabob.enums;

import lombok.Getter;

public enum BizCodeEnum {
    /**
     * 账号相关
     */
    ACCOUNT_REPEAT(250001, "账号重复存在"),
    ACCOUNT_UNREGISTER(250002, "账号不存在"),
    ACCOUNT_PWD_ERROR(250003, "账号密码错误"),
    ACCOUNT_UNLOGIN(250004, "账号未登录"),
    /**
     * 文件操作相关
     */
    FILE_NOT_EXISTS(220484, "文件不存在"),
    FILE_RENAME_REPEAT(220485, "文件重命名重复存在"),
    FILE_DEL_BATCH_ILLEGAL(220486, "文件批量删除参数非法"),
    FILE_BATCH_UPDATE_FAILED(220494, "文件批量更新失败"),
    FILE_TYPE_ERROR(220487, "文件类型错误"),
    FILE_CHUNK_TASK_NOT_EXIST(220488, "文件分任务不存在"),
    FILE_CHUNK_NOT_ENOUGH(220489, "文件分块不足"),
    FILE_STORAGE_NOT_ENOUGH(220490, "存储空间不足"),
    FILE_TARGET_PARENT_ILLEGAL(220491, "目标父目录非法"),
    FILE_MOVE_FAILED(220492, "文件移动失败"),
    FILE_UPLOAD_FAILED(220493, "文件上传失败"),
    FILE_RESTORE_ILLEGAL(260415, "文件恢复参数非法"),
    /**
     * 分享相关
     */
    SHARE_CANCEL_ILLEGAL(260409, "分享取消参数非法"),
    SHARE_CODE_ILLEGAL(260410, "分享码参数非法"),
    SHARE_NOT_EXIST(260411, "分享不存在"),
    SHARE_CANCEL(260412, "分享取消"),
    SHARE_EXPIRED(260413, "分享过期"),
    SHARE_FILE_ILLEGAL(260408, "分享文件参数非法"),
    SHARE_CODE_INVALID(260414, "分享码无效");

    @Getter
    private String message;
    @Getter
    private int code;

    BizCodeEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
