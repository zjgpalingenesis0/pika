package com.zjg.pikabackend;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.zjg.pikabackend.mapper")
public class PikaBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(PikaBackendApplication.class, args);
    }

}
