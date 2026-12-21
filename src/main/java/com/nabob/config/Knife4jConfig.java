package com.nabob.config;

import lombok.extern.slf4j.Slf4j;

import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;

@Component
@Slf4j
public class Knife4jConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                    .info(new Info()
                        .title("个人智能化网盘 API")
                        .version("1.0.0")
                        .description("个人智能化网盘 API")
                        .termsOfService("https://www.baidu.com")
                        .license(new License().name("Apache License 2.0").url("https://mit-license.org/"))
                        // 添加作者信息 
                        .contact(new Contact()
                                    .name("guotingjie")
                                    .email("guotingjie@example.com")
                                    .url("https://www.baidu.com"))
                    );
    }
}
