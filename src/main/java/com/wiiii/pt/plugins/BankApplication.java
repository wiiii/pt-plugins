package com.wiiii.pt.plugins;

import lombok.extern.slf4j.Slf4j;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import java.util.TimeZone;

@Slf4j
@SpringBootApplication
@EnableTransactionManagement
public class BankApplication {

    public static void main(String[] args) {
        // 设置系统默认时区为中国时区
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Shanghai"));
        SpringApplication.run(BankApplication.class, args);
        log.info("<====================== PT接口服务启动成功! ======================>");
    }

}
