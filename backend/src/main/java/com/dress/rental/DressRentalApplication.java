package com.dress.rental;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 礼服订购系统启动类
 */
@SpringBootApplication
@MapperScan("com.dress.rental.mapper")
@EnableScheduling
public class DressRentalApplication {

    public static void main(String[] args) {
        SpringApplication.run(DressRentalApplication.class, args);
    }
}
