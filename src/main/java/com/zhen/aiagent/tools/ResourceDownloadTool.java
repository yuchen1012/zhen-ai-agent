package com.zhen.aiagent.tools;

import cn.hutool.core.io.FileUtil;
import cn.hutool.http.HttpUtil;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.zhen.aiagent.constant.FileConstant;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.io.File;

public class ResourceDownloadTool {
  private static final String FILE_DIR = FileConstant.FILE_SAVE_DIR + "/download";

  @Tool(description = "Download a resource from a given URL.")
  public String download(@ToolParam(description = "URL of the resource to download.")String url,
                            @ToolParam(description = "Name of the file to save the downloaded resource.")String fileName) {
    String filePath = FILE_DIR + "/" + fileName;
    try {
      FileUtil.mkdir(FILE_DIR);
      HttpUtil.downloadFile(url, new File(filePath));
      return "Resource downloaded successfully: " + filePath;
    } catch (Exception e) {
      return "Error downloading resource: " + e.getMessage();
    }
  }
}
