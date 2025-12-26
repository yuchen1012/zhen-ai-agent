package com.zhen.aiagent.controller;

import com.alibaba.cloud.ai.graph.CompiledGraph;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.zhen.aiagent.agent.MyManus;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/agent")
public class AgentController {

  @Autowired
  private ToolCallback[] allTools;

  @Autowired
  private ChatModel chatModel;

  @Autowired
  private CompiledGraph graph;

  @PostMapping("/chat")
  public String doChatWithAgent(@RequestParam("message") String message) {
    MyManus myManus = new MyManus(allTools, chatModel);
    return myManus.run(message);
  }

  @GetMapping("/sse")
  public SseEmitter doChatWithStream(@RequestParam("message") String message) {
    MyManus myManus = new MyManus(allTools, chatModel);
    return myManus.runWithStream(message);
  }

  @PostMapping("/graph")
  public Map<String, Object> doChatWithGraph(@RequestParam("message") String message) {
    Optional<OverAllState> call = graph.call(Map.of("userQuery", message));
    return call.map(OverAllState::data).orElse(Map.of());
  }
}
