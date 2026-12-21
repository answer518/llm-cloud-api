package com.nabob.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Data;

@Data 
@Component
@ConfigurationProperties (prefix = "minio")
public class MinioConfig {

    @Value("endpoint")
    private String endpoint;
    @Value("access-key")
    private String accessKey;
    @Value("secret-key")
    private String secretKey;
    @Value("bucket-name")
    private String bucketName;

    private Long PRE_SIGN_URL_EXPIRE_TIME = 60 * 10 * 1000L;
}
