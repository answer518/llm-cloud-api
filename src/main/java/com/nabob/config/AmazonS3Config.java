package com.nabob.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.amazonaws.ClientConfiguration;
import com.amazonaws.Protocol;
import com.amazonaws.auth.AWSCredentials;
import com.amazonaws.auth.AWSStaticCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.client.builder.AwsClientBuilder;
import com.amazonaws.partitions.model.Region;
import com.amazonaws.regions.Regions;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;

import jakarta.annotation.Resource;

@Configuration 
public class AmazonS3Config {

    /** AmazonS3 配置类 */
    @Resource
    private  MinioConfig minioConfig;

    /**
     * 创建 AmazonS3 客户端
     * @return AmazonS3 客户端
     */
    @Bean(name = "amazonS3Client")
    public AmazonS3 getClient() {
        // 创建客户端配置
        ClientConfiguration config = new ClientConfiguration();
        // 设置协议为 HTTP
        config.setProtocol(Protocol.HTTP);

        // 设置连接超时时间为 5 秒
        config.setConnectionTimeout(5000);
        config.setUseExpectContinue(true);

        // 使用minio配置的秘钥创建访问凭证
        AWSCredentials credentials = new BasicAWSCredentials(
            minioConfig.getAccessKey(), 
            minioConfig.getAccessSecret()
        );
        // 设置Endpoint
        AwsClientBuilder.EndpointConfiguration endpointConfiguration = new AwsClientBuilder.EndpointConfiguration(
            minioConfig.getEndpoint(), 
            Regions.US_EAST_1.toString()
        );
        
        // 创建 AmazonS3 客户端
        return AmazonS3ClientBuilder.standard()
                .withClientConfiguration(config)
                .withCredentials(new AWSStaticCredentialsProvider(credentials))
                .withEndpointConfiguration(endpointConfiguration)
                .build();
    }
}
