package com.zhen.aiagent.controller;

import com.zhen.aiagent.agent.MyManus;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/agent")
public class AgentController {

  @Autowired
  private ToolCallback[] allTools;

  @Autowired
  private ChatModel chatModel;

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
}
