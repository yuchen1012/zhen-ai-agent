package com.zhen.aiagent;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;

@SpringBootApplication(exclude = {
//  DataSourceAutoConfiguration.class
})
public class ZhenAiAgentApplication {
    public static void main(String[] args) {
         SpringApplication.run(ZhenAiAgentApplication.class, args);
    }
}
