package com.zhen.aiagent.controller;

import com.zhen.aiagent.app.LoveApp;
import com.zhen.aiagent.rag.LoveAppDocumentLoader;
import com.zhen.aiagent.rag.MyKeywordEnricher;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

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

  @PostMapping("/import")
  public String importData() {
    List<Document> documents = loveAppDocumentLoader.loadMarkdowns();
    List<Document> enrichedDocuments = myKeywordEnricher.enrichDocuments(documents);
    enrichedDocuments.forEach(d -> pgVectorStore.add(List.of(d)));
    return "success";
  }
}
