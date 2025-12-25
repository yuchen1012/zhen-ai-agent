package com.zhen.aiagent.agent;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.zhen.aiagent.agent.BaseAgent;
import com.zhen.aiagent.agent.ReActAgent;
import com.zhen.aiagent.agent.model.AgentState;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.model.tool.ToolExecutionResult;
import org.springframework.ai.tool.ToolCallback;

import java.util.List;
import java.util.stream.Collectors;

@Data
@Slf4j
@EqualsAndHashCode(callSuper = true)
public class ToolAgent extends ReActAgent {

  private final ToolCallback[] availableTools;

  private ChatResponse toolCallChatResponse;

  private final ToolCallingManager toolCallingManager;

  // 禁用 Spring AI 内置的工具调用机制，自己维护选项和消息上下文
  private final ChatOptions chatOptions;

  public ToolAgent(ToolCallback[] availableTools) {
    super();
    this.availableTools = availableTools;
    this.toolCallingManager = ToolCallingManager.builder().build();
    this.chatOptions = DashScopeChatOptions.builder()
      .withInternalToolExecutionEnabled(false)
      .build();
  }

  public boolean think() {
    // 校验提示词
    if (StringUtils.isNotBlank(getNextStepPrompt())) {
      UserMessage userMessage = new UserMessage(getNextStepPrompt());
      getMessages().add(userMessage);
    }
    // 调用大模型，获取结果
    List<Message> messages = getMessages();
    Prompt prompt = Prompt.builder().messages(messages).chatOptions(this.chatOptions).build();
    try {
      ChatResponse chatResponse = getChatClient().prompt(prompt)
        .system(getSystemPrompt())
        .toolCallbacks(availableTools)
        .call()
        .chatResponse();
      this.toolCallChatResponse = chatResponse;
      // 解析大模型返回的内容
      AssistantMessage assistantMessage = chatResponse.getResult().getOutput();
      List<AssistantMessage.ToolCall> toolCalls = assistantMessage.getToolCalls();
      String text = assistantMessage.getText();
      log.info(getName() + "的思考：" + text);
      log.info(getName() + "选择调用" + toolCalls.size() + "个工具");
      String toolCallInfo = toolCalls.stream()
        .map(toolCall -> String.format("工具名称：%s，参数：%s", toolCall.name(), toolCall.arguments()))
        .collect(Collectors.joining("\n"));
      log.info(toolCallInfo);
      // 根据AssistantMessage中的ToolCall来判断是否需要Act
      if (toolCalls.isEmpty()) {
        getMessages().add(assistantMessage);
        return false;
      } else {
        return true;
      }
    } catch (Exception e) {
      log.error(getName() + "的思考过程遇到了问题：" + e.getMessage());
      getMessages().add(new AssistantMessage("处理时遇到了错误：" + e.getMessage()));
      return false;
    }
  };

  /**
   * 执行决定的行动
   *
   * @return 行动执行结果
   */
  public String react() {
    if (!toolCallChatResponse.hasToolCalls()) {
      return "没有工具需要调用";
    }
    Prompt prompt = Prompt.builder().messages(getMessages()).chatOptions(this.chatOptions).build();
    ToolExecutionResult toolExecutionResult = toolCallingManager.executeToolCalls(prompt, this.toolCallChatResponse);
    setMessages(toolExecutionResult.conversationHistory());
    ToolResponseMessage toolResponseMessage = (ToolResponseMessage) CollUtil.getLast(toolExecutionResult.conversationHistory());
    // 判断是否调用了终止工具
    boolean terminateToolCalled = toolResponseMessage.getResponses().stream()
      .anyMatch(response -> response.name().equals("doTerminate"));
    if (terminateToolCalled) {
      // 任务结束，更改状态
      setState(AgentState.FINISHED);
    }
    String results = toolResponseMessage.getResponses().stream()
      .map(response -> "工具" + response.name() + "返回结果：" + response.responseData())
      .collect(Collectors.joining("\n"));
    log.info(results);
    return results;
  };


}
