package com.zhen.aiagent.tools;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PDFGenerationToolTest {

  @Test
  public void test() {
    PDFGenerationTool tool = new PDFGenerationTool();
    System.out.println(tool.generatePDF("test.pdf", "This is a test"));
  }

}