package com.zhen.aiagent.nodes;

import cn.hutool.json.JSONUtil;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.action.NodeAction;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.metadata.ChatResponseMetadata;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.tool.ToolCallback;

import java.time.Duration;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
public class ReasoningNode implements NodeAction {

  String SYSTEM_PROMPT = """
    You are ZhenManus, an all-capable AI assistant, aimed at solving any task presented by the user.
    You have various tools at your disposal that you can call upon to efficiently complete complex requests.
    """;

  String FIRST_PROMPT = """
      Based on user needs, proactively select the most appropriate tool or combination of tools.
      For complex tasks, you can break down the problem and use different tools step by step to solve it.
      After using each tool, clearly explain the execution results and suggest the next steps.
      If you want to stop the interaction at any point, use the `terminate` tool/function call.
      """;
  private final ChatClient chatClient;
  private final ToolCallback[] availableTools;
  private final Integer maxLoopCount;
  private final ChatOptions chatOptions;

  public ReasoningNode(ChatClient chatClient, ToolCallback[] availableTools, Integer maxLoopCount) {
    this.chatClient = chatClient;
    this.availableTools = availableTools;
    this.maxLoopCount = maxLoopCount;
    this.chatOptions = DashScopeChatOptions.builder()
      .withInternalToolExecutionEnabled(false)
      .build();
  }

  @Override
  public Map<String, Object> apply(OverAllState state) throws Exception {
    // 从State中获取用户问题
    Integer loopCount = state.value("loopCount", 0);
    log.info("当前循环次数：" + loopCount);
    String next = state.value("next", "continue");
    LinkedList<Message> history = state.value("history", new LinkedList<>());
    if (next.equals("end") || loopCount >= maxLoopCount) {
      return Map.of("next", "end", "history", history);
    }
    loopCount++;
    if (loopCount == 1) {
      String userQuery = state.value("userQuery", "");
      history.add(new UserMessage(FIRST_PROMPT));
      history.add(new UserMessage(userQuery));
    }
    // 调用大模型，获取结果
    Prompt prompt = Prompt.builder().messages(history).chatOptions(chatOptions).build();
    ChatResponse chatResponse = chatClient
      .prompt(prompt)
      .system(SYSTEM_PROMPT)
      .toolCallbacks(availableTools)
      .call().chatResponse();
    AssistantMessage assistantMessage = chatResponse.getResult().getOutput();
    List<AssistantMessage.ToolCall> toolCalls = assistantMessage.getToolCalls();

    log.info("思考内容：" + assistantMessage.getText());
    log.info("选择调用" + toolCalls.size() + "个工具");
    String toolCallInfo = toolCalls.stream()
      .map(toolCall -> String.format("工具名称：%s，参数：%s", toolCall.name(), toolCall.arguments()))
      .collect(Collectors.joining("\n"));
    log.info(toolCallInfo);
    history.add(assistantMessage);
    if (toolCalls.isEmpty()) {
      next = "end";
    } else {
      next = "continue";
    }

    return Map.of("next", next, "history", history, "assistantMessage", assistantMessage, "loopCount", loopCount);
  }
}
