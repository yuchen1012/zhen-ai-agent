package com.zhen.aiagent.advisor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;

@Slf4j
public class LoggerAdvisor implements BaseAdvisor {
  @Override
  public ChatClientRequest before(ChatClientRequest chatClientRequest, AdvisorChain advisorChain) {
    log.info("AI Request: {}", chatClientRequest.prompt());
    return chatClientRequest;
  }

  @Override
  public ChatClientResponse after(ChatClientResponse chatClientResponse, AdvisorChain advisorChain) {
    log.info("AI Response: {}", chatClientResponse.chatResponse().getResult().getOutput().getText());
    return chatClientResponse;
  }

  @Override
  public int getOrder() {
    return 0;
  }
}
