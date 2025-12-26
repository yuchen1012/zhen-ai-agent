package com.zhen.aiagent.nodes;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.fastjson.JSON;
import com.zhen.aiagent.agent.model.AgentState;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.metadata.ChatResponseMetadata;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.model.tool.ToolExecutionResult;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.resolution.ToolCallbackResolver;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
public class ActingNode implements NodeAction {

//  private final ChatClient chatClient;
  private final ToolCallback[] availableTools;
//  private final ToolCallingManager toolCallingManager;
//  private final ChatOptions chatOptions;
  private ToolCallbackResolver toolCallbackResolver;

  public ActingNode(ChatClient chatClient, ToolCallback[] availableTools) {
//    this.chatClient = chatClient;
    this.availableTools = availableTools;
//    this.toolCallingManager = ToolCallingManager.builder().build();
//    this.chatOptions = DashScopeChatOptions.builder()
//      .withInternalToolExecutionEnabled(false)
//      .build();
//    this.toolCallbackResolver = new ToolCallbackResolver();
  }

  @Override
  public Map<String, Object> apply(OverAllState state) throws Exception {
    // 从State中获取历史数据
    // 调用大模型，获取结果
    LinkedList<Message> history = state.value("history", new LinkedList<>());
    AssistantMessage assistantMessage = (AssistantMessage) state.value("assistantMessage").orElse(null);
    if (assistantMessage == null) {
      return Map.of("next", "end");
    }
//    Prompt prompt = Prompt.builder().messages(history).chatOptions(chatOptions).build();
//    ToolExecutionResult toolExecutionResult = toolCallingManager.executeToolCalls(prompt, chatResponse);
//    ToolResponseMessage toolResponseMessage = (ToolResponseMessage) CollUtil.getLast(toolExecutionResult.conversationHistory());

    ToolResponseMessage toolResponseMessage = executeFunction(assistantMessage, state);
    String results = toolResponseMessage.getResponses().stream()
      .map(response -> "工具" + response.name() + "返回结果：" + response.responseData())
      .collect(Collectors.joining("\n"));
    log.info(results);
    // 判断是否调用了终止工具
    boolean terminateToolCalled = toolResponseMessage.getResponses().stream()
      .anyMatch(response -> response.name().equals("doTerminate"));
    String next = "continue";
    if (terminateToolCalled) {
      next = "end";
    }
    history.add(toolResponseMessage);
//    history = new LinkedList(toolExecutionResult.conversationHistory());
    log.info("覆盖历史记录：" + history);
    return Map.of("next", next, "history", history);
  }

  private ToolResponseMessage executeFunction(AssistantMessage assistantMessage, OverAllState state) {
    // execute the tool function
    List<ToolResponseMessage.ToolResponse> toolResponses = new ArrayList<>();

    for (AssistantMessage.ToolCall toolCall : assistantMessage.getToolCalls()) {
      String toolName = toolCall.name();
      String toolArgs = toolCall.arguments();

      ToolCallback toolCallback = this.resolve(toolName);

      String toolResult = toolCallback.call(toolArgs, new ToolContext(Map.of("state", state)));
      toolResponses.add(new ToolResponseMessage.ToolResponse(toolCall.id(), toolName, toolResult));
    }
    return new ToolResponseMessage(toolResponses, Map.of());
  }

  private ToolCallback resolve(String toolName) {
    return Arrays.stream(availableTools)
      .filter(callback -> callback.getToolDefinition().name().equals(toolName))
      .findFirst()
      .orElseGet(() -> toolCallbackResolver.resolve(toolName));

  }
}
