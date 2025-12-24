package com.zhen.aiagent.rag;

import org.springframework.ai.document.Document;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MyTokenTextSplitter {
  public List<Document> splitDocument(List<Document> documents) {
    TokenTextSplitter splitter = TokenTextSplitter.builder().build();
    return splitter.apply(documents);
  }

  public List<Document> splitCustomized(List<Document> documents) {
    TokenTextSplitter splitter = TokenTextSplitter.builder()
      .withChunkSize(200)
      .withMinChunkSizeChars(100)
      .withMinChunkLengthToEmbed(10)
      .withKeepSeparator(true)
      .build();
    return splitter.apply(documents);
  }
}
