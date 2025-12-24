package com.zhen.aiagent.tools;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WebScrapingToolTest {
  @Test
  void test() {
    WebScrapingTool webScrapingTool = new WebScrapingTool();
    String url = "https://www.codefather.cn";
    String result = webScrapingTool.scrape(url);
    System.out.println(result);
    FileOperationTool fileOperationTool = new FileOperationTool();
    fileOperationTool.writeFile("test.html", result);
    Assertions.assertNotNull(result);
  }
}