package com.zhen.aiagent.agent;

import com.alibaba.cloud.ai.agent.Agent;
import com.zhen.aiagent.agent.BaseAgent;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.LinkedList;
import java.util.List;

@Data
@Slf4j
@EqualsAndHashCode(callSuper = true)
public abstract class ReActAgent extends BaseAgent {

  /**
   * 处理当前状态并决定下一步行动
   *
   * @return 是否需要执行行动，true表示需要执行，false表示不需要执行
   */
  public abstract boolean think();

  /**
   * 执行决定的行动
   *
   * @return 行动执行结果
   */
  public abstract String react();

  @Override
  public String step() {
    try {
      boolean shouldAct = think();
      if (!shouldAct) {
        return "思考完成 - 无需行动";
      }
      return react();
    } catch (Exception e) {
      e.printStackTrace();
      return "步骤执行失败: " + e.getMessage();
    }
  };

}
