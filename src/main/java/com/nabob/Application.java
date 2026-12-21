package com.nabob;

import java.net.InetAddress;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

@SpringBootApplication
@Slf4j
@EnableTransactionManagement 
@MapperScan("com.nabob.mapper")
public class Application {

	@SneakyThrows 
	public static void main(String[] args) {
		ConfigurableApplicationContext application = SpringApplication.run(Application.class, args);
		ConfigurableEnvironment env = application.getEnvironment();
		log.info("\n--------------------------------\n\t" + 
			"Application '{}' is running! Access URL: \n\t" +
			"Local: \t\thttp://localhost:{}\n\t" +
			"External: \thttp://{}:{}\n\t" +
			"API文档：\thttp://{}:{}/doc.html\n" +
			"-----------------------------------------------",
			env.getProperty("spring.application.name"),
			env.getProperty("server.port"),
			InetAddress.getLocalHost().getHostAddress(),
			env.getProperty("server.port"),
			InetAddress.getLocalHost().getHostAddress(),
			env.getProperty("server.port")
		);
	}

}
