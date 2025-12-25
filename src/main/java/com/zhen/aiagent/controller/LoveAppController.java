package com.zhen.aiagent.controller;

import com.zhen.aiagent.app.LoveApp;
import com.zhen.aiagent.rag.LoveAppDocumentLoader;
import com.zhen.aiagent.rag.MyKeywordEnricher;
import com.zhen.aiagent.rag.MyTokenTextSplitter;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import reactor.core.publisher.Flux;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/love")
public class LoveAppController {

  @Autowired
  private LoveApp loveApp;

  @Autowired
  private VectorStore pgVectorStore;

  @Autowired
  private LoveAppDocumentLoader loveAppDocumentLoader;

  @Autowired
  private MyKeywordEnricher myKeywordEnricher;

  @Autowired
  private MyTokenTextSplitter splitter;

  @PostMapping("/chat/{conversationId}")
  public String chat(@PathVariable("conversationId") String conversationId, @RequestParam("message") String message) {
    return loveApp.doChat(message, conversationId);
  }

  @PostMapping("/stream/{conversationId}")
  public Flux<String> chatWithStream(@PathVariable("conversationId") String conversationId, @RequestParam("message") String message) {
    return loveApp.doChatWithStream(message, conversationId);
  }

  @PostMapping("/report/{conversationId}")
  public LoveApp.LoveReport chatWithReport(@PathVariable("conversationId") String conversationId, @RequestParam("message") String message) {
    return loveApp.getReport(message, conversationId);
  }


  @PostMapping("/rag/{conversationId}")
  public String chatWithRag(@PathVariable("conversationId") String conversationId, @RequestParam("message") String message) {
    return loveApp.doChatWithRag(message, conversationId);
  }

  @PostMapping("/tools/{conversationId}")
  public String chatWithTools(@PathVariable("conversationId") String conversationId, @RequestParam("message") String message) {
    return loveApp.doChatWithTools(message, conversationId);
  }

  @PostMapping("/mcp/{conversationId}")
  public String chatWithMcp(@PathVariable("conversationId") String conversationId, @RequestParam("message") String message) {
    return loveApp.doChatWithMcp(message, conversationId);
  }

  @PostMapping(value = "/sse/{conversationId}")
  public SseEmitter doChatWithLoveAppServerSseEmitter(@PathVariable("conversationId") String conversationId, @RequestParam("message") String message) {
    // 创建一个超时时间较长的 SseEmitter
    SseEmitter sseEmitter = new SseEmitter(180000L); // 3 分钟超时
    // 获取 Flux 响应式数据流并且直接通过订阅推送给 SseEmitter
    loveApp.doChatWithStream(message, conversationId)
      .subscribe(chunk -> {
        try {
          sseEmitter.send(chunk);
        } catch (IOException e) {
          sseEmitter.completeWithError(e);
        }
      }, sseEmitter::completeWithError, sseEmitter::complete);
    // 返回
    return sseEmitter;
  }

  @PostMapping("/import")
  public String importData() {
    List<Document> documents = loveAppDocumentLoader.loadMarkdowns();
    List<Document> enrichedDocuments = myKeywordEnricher.enrichDocuments(documents);
    enrichedDocuments.forEach(d -> pgVectorStore.add(List.of(d)));
    return "success";
  }

  @PostMapping("/myToken")
  public String myToken() {
    List<Document> documents = loveAppDocumentLoader.loadMarkdowns();
    // 自主切分文档
    List<Document> splitDocuments = splitter.splitCustomized(documents);
    List<Document> enrichedDocuments = myKeywordEnricher.enrichDocuments(splitDocuments);
    enrichedDocuments.forEach(d -> pgVectorStore.add(List.of(d)));
    return "success";
  }
}
