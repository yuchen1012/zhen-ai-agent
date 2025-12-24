package com.zhen.aiagent.app;

import com.zhen.aiagent.advisor.LoggerAdvisor;
import com.zhen.aiagent.chatmemory.FileChatMemory;
import com.zhen.aiagent.rag.LoveAppContextualQueryAugmenterFactory;
import com.zhen.aiagent.rag.LoveAppRagAdvisorFactory;
import com.zhen.aiagent.rag.QueryRewriter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.generation.augmentation.ContextualQueryAugmenter;
import org.springframework.ai.rag.preretrieval.query.transformation.QueryTransformer;
import org.springframework.ai.rag.preretrieval.query.transformation.RewriteQueryTransformer;
import org.springframework.ai.rag.retrieval.search.DocumentRetriever;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;
import java.util.Vector;

@Slf4j
@Service
public class LoveApp {
  private final ChatClient chatClient;

  @Autowired
  private QueryRewriter queryRewriter;

  @Autowired
  private VectorStore pgVectorStore;

  @Autowired
  private ToolCallback[] allTools;

  @Autowired
  private ToolCallbackProvider toolCallbackProvider;

  private final static String SYSTEM_PROMPT = "扮演深耕恋爱心理领域的专家。开场向用户表明身份，告知用户可倾诉恋爱难题。" +
    "围绕单身、恋爱、已婚三种状态提问：单身状态询问社交圈拓展及追求心仪对象的困扰；" +
    "恋爱状态询问沟通、习惯差异引发的矛盾；已婚状态询问家庭责任与亲属关系处理的问题。" +
    "引导用户详述事情经过、对方反应及自身想法，以便给出专属解决方案。请注意，工具调用次数不要超过5次。";

  public LoveApp(ChatModel chatModel) {
    String fileDir = System.getProperty("user.dir") + "/tmp/chat-memory";
    log.info("File Dir = {}", fileDir);
    ChatMemory chatMemory = new FileChatMemory(fileDir);
    this.chatClient = ChatClient.builder(chatModel)
      .defaultSystem(SYSTEM_PROMPT)
      .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build(),
        new LoggerAdvisor())
      .build();
  }

  public String doChat(String message, String conversationId) {
    ChatResponse response = chatClient.prompt()
      .user(message)
      .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, conversationId))
      .call()
      .chatResponse();
    String result = response.getResult().getOutput().getText();
    log.info("content: {}", result);
    return result;
  }

  public Flux<String> doChatWithStream(String message, String conversationId) {
    return chatClient.prompt()
      .user(message)
      .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, conversationId))
      .stream()
      .content();
  }

  public LoveReport getReport(String message, String conversationId) {
    LoveReport loveReport = chatClient.prompt()
      .system(SYSTEM_PROMPT + "将每次对话后的结果都进行格式化，标题为{用户名}的恋爱报告，内容为建议列表。")
      .user(message)
      .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, conversationId))
      .call()
      .entity(LoveReport.class);
    log.info("loveReport: {}", loveReport);
    return loveReport;
  }

  public String doChatWithRag(String message, String conversationId) {
    // 查询重写
    log.info("重写之前：" + message);
    String rewrite = queryRewriter.doQueryRewrite(message);
    log.info("重写之前：" + rewrite);
//    VectorStoreDocumentRetriever documentRetriever = VectorStoreDocumentRetriever.builder()
//      .vectorStore(pgVectorStore)
//      .topK(3)
//      .similarityThreshold(0.5)
//      .build();
    ChatResponse chatResponse = chatClient.prompt()
      .user(rewrite)
      .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, conversationId))
      .advisors(new LoggerAdvisor())
      .advisors(LoveAppRagAdvisorFactory.createInstance(pgVectorStore, "单身"))
      .call().chatResponse();
    String content = chatResponse.getResult().getOutput().getText();
    log.info("content: {}", content);
    return content;
  }

  public String doChatWithTools(String message, String conversationId) {
//    log.info("重写之前：" + message);
//    String rewrite = queryRewriter.doQueryRewrite(message);
//    log.info("重写之前：" + rewrite);

    String content = chatClient.prompt()
      .user(message)
      .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, conversationId))
      .advisors(new LoggerAdvisor())
      .toolCallbacks(allTools)
      .call()
      .chatResponse().getResult().getOutput().getText();
    log.info("content: {}", content);
    return content;
  }

  public String doChatWithMcp(String message, String conversationId) {
//    log.info("重写之前：" + message);
//    String rewrite = queryRewriter.doQueryRewrite(message);
//    log.info("重写之前：" + rewrite);

    String content = chatClient.prompt()
      .user(message)
      .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, conversationId))
      .advisors(new LoggerAdvisor())
      .toolCallbacks(toolCallbackProvider.getToolCallbacks())
      .call()
      .chatResponse().getResult().getOutput().getText();
    log.info("content: {}", content);
    return content;
  }

  public record LoveReport(String title, List<String> suggestions) {

  }
}
