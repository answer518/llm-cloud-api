package com.nabob.config;

import com.nabob.component.RestStoreEngine;
import com.nabob.component.StoreEngine;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(StorageProperties.class)
public class StorageEngineConfig {
    @Bean
    @ConditionalOnProperty(name = "storage.type", havingValue = "rest")
    public StoreEngine restStoreEngine(StorageProperties properties) {
        StorageProperties.Rest rest = properties.getRest();
        return new RestStoreEngine(
                rest.getEndpoint(),
                rest.getAccessKey(),
                rest.getSecretKey(),
                rest.getBucketName());
    }

}
