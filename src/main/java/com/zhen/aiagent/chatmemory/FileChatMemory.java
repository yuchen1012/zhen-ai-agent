package com.zhen.aiagent.chatmemory;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.objenesis.strategy.StdInstantiatorStrategy;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.LinkedList;
import java.util.List;

public class FileChatMemory implements ChatMemory {

  private final String BASE_DIR;

  private static final Kryo kryo = new Kryo();

  static {
    kryo.setRegistrationRequired(false);
    // 设置实例化策略
    kryo.setInstantiatorStrategy(new StdInstantiatorStrategy());
  }

  public FileChatMemory(String dir) {
    BASE_DIR = dir;
    File baseDir = new File(dir);
    if (!baseDir.exists()) {
      baseDir.mkdirs();
    }
  }

  @Override
  public void add(String conversationId, List<Message> messages) {
    // 获取或创建历史消息
    List<Message> history = getOrCreateHistory(conversationId);
    // 新增消息
    history.addAll(messages);
    // 保存消息到文件
    saveMessages(conversationId, history);
  }

  @Override
  public List<Message> get(String conversationId) {
    return getOrCreateHistory(conversationId);
  }

  @Override
  public void clear(String conversationId) {
    File conversationFile = getConversationFile(conversationId);
    if (conversationFile.exists()) {
      conversationFile.delete();
    }
  }

  private void saveMessages(String conversationId, List<Message> messages) {
    File conversationFile = getConversationFile(conversationId);
    try (Output output = new Output(new FileOutputStream(conversationFile))) {
      kryo.writeObject(output, messages);
    } catch (IOException e) {
      throw new RuntimeException(e);
    }
  }

  private List<Message> getOrCreateHistory(String conversationId) {
    File conversationFile = getConversationFile(conversationId);
    List<Message> messages = new LinkedList<>();
    if (conversationFile.exists()) {
      try (Input input = new Input(new FileInputStream(conversationFile))) {
        messages = kryo.readObject(input, LinkedList.class);
      } catch (IOException e) {
        e.printStackTrace();
      }
    }
    return messages;
  }

  private File getConversationFile(String conversationId) {
    return new File(BASE_DIR, conversationId + ".kryo");
  }

}
