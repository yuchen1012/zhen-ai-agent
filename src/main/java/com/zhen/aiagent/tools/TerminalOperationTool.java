package com.zhen.aiagent.tools;

import cn.hutool.core.io.FileUtil;
import cn.hutool.http.HttpUtil;
import com.zhen.aiagent.constant.FileConstant;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;

public class TerminalOperationTool {
  private static final String FILE_DIR = FileConstant.FILE_SAVE_DIR + "/download";

  @Tool(description = "Execute a command in the terminal.")
  public String executeTerminalCommand(@ToolParam(description = "Command to execute in the terminal") String command) {
    StringBuilder sb = new StringBuilder();
    try {
      ProcessBuilder builder = new ProcessBuilder(command);
      Process process = builder.start();
      try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
        String line;
        while ((line = reader.readLine()) != null) {
          sb.append(line).append("\n");
        }
      }
      int exitCode = process.waitFor();
      if (exitCode != 0) {
        sb.append("Command execution failed with exit code: ").append(exitCode);
      }
    } catch (Exception e) {
      sb.append("Error executing command: ").append(e.getMessage());
    }
    return sb.toString();
  }
}
