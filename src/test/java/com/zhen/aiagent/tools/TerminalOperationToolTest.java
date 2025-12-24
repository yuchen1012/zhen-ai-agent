package com.zhen.aiagent.tools;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TerminalOperationToolTest {

  @Test
  public void test() {
    TerminalOperationTool tool = new TerminalOperationTool();
    String s = tool.executeTerminalCommand("ls");
    System.out.println(s);
  }

}