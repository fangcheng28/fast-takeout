package com.fasttakeout;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.fasttakeout.mapper")
public class FastTakeoutApplication {

    public static void main(String[] args) {
        SpringApplication.run(FastTakeoutApplication.class, args);
    }
}
