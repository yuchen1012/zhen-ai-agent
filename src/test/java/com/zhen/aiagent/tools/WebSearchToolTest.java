package com.zhen.aiagent.tools;

import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import javax.validation.Valid;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class WebSearchToolTest {

  @Value("${search-api.api-key}")
  private String apiKey;

  @Test
  public void testSearch() {
    WebSearchTool tool = new WebSearchTool(apiKey);
    String query = "What is the capital of France?";
    String result = tool.search(query);
    System.out.println(result);
  }
}