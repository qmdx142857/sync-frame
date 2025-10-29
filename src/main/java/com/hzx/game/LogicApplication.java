package com.hzx.game;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;

@SpringBootApplication
public class LogicApplication {
    public static void main(String[] args) {
        new SpringApplicationBuilder(LogicApplication.class)
                .logStartupInfo(false)         // 去掉启动信息
                .run(args);
    }
}
