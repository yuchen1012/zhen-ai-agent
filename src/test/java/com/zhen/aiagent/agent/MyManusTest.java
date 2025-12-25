package com.zhen.aiagent.agent;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class MyManusTest {

  @Autowired
  private MyManus myManus;

  @Test
  public void test() {
    String userPrompt = """
      生成一份‘七夕约会计划’PDF，包含餐厅预订、活动流程和礼物清单""";
    String answer = myManus.run(userPrompt);
    Assertions.assertNotNull(answer);
  }
}