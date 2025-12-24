package com.zhen.aiagent;

import com.zhen.aiagent.tools.ImageSearchTool;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class SearchMcpServerApplication {
  public static void main(String[] args) {
    SpringApplication.run(SearchMcpServerApplication.class, args);
  }

  @Bean
  public ToolCallbackProvider imageSearchCallbackProvider(ImageSearchTool tool) {
    return MethodToolCallbackProvider.builder().toolObjects(tool).build();
  }
}
