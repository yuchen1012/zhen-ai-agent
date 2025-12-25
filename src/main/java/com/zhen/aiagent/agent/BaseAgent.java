package com.zhen.aiagent.agent;

import com.zhen.aiagent.agent.model.AgentState;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Data
@Slf4j
public abstract class BaseAgent {
  private String name;

  private String systemPrompt;
  private String nextStepPrompt;

  private AgentState state = AgentState.IDLE;

  private int currentStep = 0;
  private int maxStep = 10;

  private ChatClient chatClient;

  private List<Message> messages = new LinkedList<>();

  public String run(String userPrompt) {
    if (this.state != AgentState.IDLE) {
      throw new RuntimeException("Cannot run agent from state: " + this.state);
    }
    if (StringUtils.isBlank(userPrompt)) {
      throw new RuntimeException("Cannot run agent with empty user prompt");
    }
    this.state = AgentState.RUNNING;
    messages.add(new UserMessage(userPrompt));
    List<String> results = new LinkedList<>();

    doChat(results);
    return String.join("\n", results);
  }

  private void doChat(List<String> results) {
    try {
      for (int i = 0; i < maxStep && this.state != AgentState.FINISHED; i++) {
        int stepNum = i + 1;
        currentStep = stepNum;
        log.info("Executing step {} of {}.", stepNum, maxStep);

        String stepResult = step();
        String result = "Step " + stepNum + ": " + stepResult;
        results.add(result);
      }
      if (currentStep >= maxStep) {
        this.state = AgentState.FINISHED;
        results.add("Terminated: Reached max steps (" + maxStep + ").");
      }
    } catch (Exception e) {
      this.state = AgentState.ERROR;
      log.error("error executing agent", e);
    } finally {
      this.cleanup();
    }
  }

  public SseEmitter runWithStream(String userPrompt) {
    // 创建一个超时时间较长的 SseEmitter
    SseEmitter sseEmitter = new SseEmitter(300000L); // 5 分钟超时
    CompletableFuture.runAsync(() -> {
      try {
        if (this.state != AgentState.IDLE) {
          sseEmitter.send("当前状态错误：" + this.state);
          sseEmitter.complete();
          return;
        }
        if (StringUtils.isBlank(userPrompt)) {
          sseEmitter.send("错误：提示词不应该为空.");
          sseEmitter.complete();
          return;
        }
      }catch (Exception e) {
        sseEmitter.completeWithError(e);
      }
      this.state = AgentState.RUNNING;
      messages.add(new UserMessage(userPrompt));
      List<String> results = new LinkedList<>();
      doChatStream(sseEmitter, results);
    });
    return sseEmitter;
  }

  private void doChatStream(SseEmitter sseEmitter, List<String> results) {
    try {
      for (int i = 0; i < maxStep && this.state != AgentState.FINISHED; i++) {
        int stepNum = i + 1;
        currentStep = stepNum;
        log.info("Executing step {} of {}.", stepNum, maxStep);

        String stepResult = step();
        String result = "Step " + stepNum + ": " + stepResult;
        results.add(result);
        sseEmitter.send(result);
      }
      if (currentStep >= maxStep) {
        this.state = AgentState.FINISHED;
        results.add("Terminated: Reached max steps (" + maxStep + ").");
        sseEmitter.send("执行结束：达到最大步骤(" + maxStep + ").");
      }
      sseEmitter.complete();
    } catch (Exception e) {
      this.state = AgentState.ERROR;
      log.error("error executing agent", e);
      try {
        sseEmitter.send("执行错误：" + e.getMessage());
        sseEmitter.complete();
      } catch (IOException ex) {
        sseEmitter.completeWithError(ex);
      }
    } finally {
      this.cleanup();
    }
  }

  public abstract String step();

  /**
   * 清理资源
   */
  protected void cleanup() {
    // 子类可以重写此方法来清理资源
  }
}
