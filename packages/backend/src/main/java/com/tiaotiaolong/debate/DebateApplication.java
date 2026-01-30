package com.tiaotiaolong.debate;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.tiaotiaolong.debate.mapper")
public class DebateApplication {
    public static void main(String[] args) {
        SpringApplication.run(DebateApplication.class, args);
    }
}
