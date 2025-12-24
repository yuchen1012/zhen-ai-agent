package com.zhen.aiagent.tools;

import org.junit.jupiter.api.Test;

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

}