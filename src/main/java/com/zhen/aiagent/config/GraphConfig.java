package com.zhen.aiagent.config;

import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.KeyStrategyFactory;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.action.AsyncEdgeAction;
import com.alibaba.cloud.ai.graph.action.AsyncNodeAction;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.alibaba.cloud.ai.graph.state.strategy.ReplaceStrategy;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import com.google.common.graph.Graph;
import com.zhen.aiagent.advisor.LoggerAdvisor;
import com.zhen.aiagent.nodes.ActingNode;
import com.zhen.aiagent.nodes.ReasoningNode;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Configuration
public class GraphConfig {

  @Bean
  public CompiledGraph reActGraph(ChatModel chatModel, ToolCallback[] toolCallbacks ) throws GraphStateException {
    KeyStrategyFactory keyStrategyFactory = () -> Map.of("next", new ReplaceStrategy(), "history", new ReplaceStrategy(), "chatResponse", new ReplaceStrategy(), "loopCount", new ReplaceStrategy());
    ChatClient chatClient = ChatClient.builder(chatModel).defaultAdvisors(new LoggerAdvisor()).build();
    StateGraph stateGraph = new StateGraph("ReActGraph", keyStrategyFactory);
    stateGraph.addNode("Reasoning", AsyncNodeAction.node_async(new ReasoningNode(chatClient, toolCallbacks, 5)));
    stateGraph.addNode("Acting", AsyncNodeAction.node_async(new ActingNode(chatClient, toolCallbacks)));
    stateGraph.addEdge(StateGraph.START, "Reasoning");
    stateGraph.addConditionalEdges("Reasoning", AsyncEdgeAction.edge_async(state -> state.value("next", "continue")),
      Map.of("continue", "Acting", "end", StateGraph.END));
    stateGraph.addEdge("Acting", "Reasoning");
    return stateGraph.compile();
  }

  @Bean
  public JsonMapper objectMapper() {
//    ObjectMapper mapper = new ObjectMapper();
//    JavaTimeModule javaTimeModule = new JavaTimeModule();
//    // 设置序列化格式
//    javaTimeModule.addSerializer(LocalDateTime.class,
//      new LocalDateTimeSerializer(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
//    mapper.registerModule(javaTimeModule);
//    mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    JsonMapper.Builder builder = JsonMapper.builder();
    builder.configure(MapperFeature.REQUIRE_HANDLERS_FOR_JAVA8_TIMES, false)
      .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    return builder.build();
  }
//@Bean
//public ObjectMapper objectMapper(Jackson2ObjectMapperBuilder builder) {
//  return builder
//    .modulesToInstall(new JavaTimeModule()) // 确保添加了这个模块，然后再禁用它
//    .featuresToDisable(JavaTimeModule.class) // 禁用 JSR310 模块
//    .build();
//}
}
