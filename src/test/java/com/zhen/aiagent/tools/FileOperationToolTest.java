package com.zhen.aiagent.tools;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ChatResponse;

import static org.junit.jupiter.api.Assertions.*;

class FileOperationToolTest {

  @Test
  public void test() {
    FileOperationTool tool = new FileOperationTool();
    String fileName = "test.txt";
    String content = "Hello, World!";
    String result = tool.writeFile(fileName, content);
    assertNotNull(result);
    result = tool.readFile(fileName);
    assertNotNull(result);
    assertEquals("Hello, World!", result);
  }


  @Test
  public void test2() {
    FileOperationTool tool = new FileOperationTool();
    String jsonObject = JSONUtil.toJsonStr(tool);
    System.out.println(jsonObject);
  }
}