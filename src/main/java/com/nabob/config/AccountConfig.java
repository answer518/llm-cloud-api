package com.nabob.config;

public class AccountConfig {
    /** 账号盐值 */
    public static final String ACCOUNT_SALT = "com.nabob.config.account";
    /**
     * 默认存储大小 100MB
     */
    public static final Long DEFAULT_STORAGE_SIZE = 1024 * 1024 * 100L;

    /**
     * 跟文件夹名称
     */
    public static final String ROOT_FOLDER_NAME = "全部文件夹";

    /**
     * 跟文件夹父ID
     */
    public static final Long ROOT_PARENT_ID = 0L;

    /**
     * 分享链接域名
     */
    public static final String PAN_FRONT_DOMAIN_SHARE = "https://pan.nabob.com";
}