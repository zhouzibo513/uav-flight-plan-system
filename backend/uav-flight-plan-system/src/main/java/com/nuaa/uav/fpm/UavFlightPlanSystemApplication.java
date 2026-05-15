package com.nuaa.uav.fpm;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.nuaa.uav.fpm.mapper")
public class UavFlightPlanSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(UavFlightPlanSystemApplication.class, args);
    }

}
