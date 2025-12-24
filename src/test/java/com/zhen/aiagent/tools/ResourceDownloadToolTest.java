package com.zhen.aiagent.tools;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ResourceDownloadToolTest {
  @Test
  public void test() {
    ResourceDownloadTool resourceDownloadTool = new ResourceDownloadTool();
    String url = "https://www.codefather.cn/logo.png";
    String filename = "logo.png";
    String download = resourceDownloadTool.download(url, filename);
    assertNotNull(download);
  }

}