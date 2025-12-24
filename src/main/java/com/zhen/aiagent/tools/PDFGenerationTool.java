package com.zhen.aiagent.tools;

import cn.hutool.core.io.FileUtil;
import com.itextpdf.kernel.font.PdfFont;
import com.itextpdf.kernel.font.PdfFontFactory;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.zhen.aiagent.constant.FileConstant;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

public class PDFGenerationTool {
  private static final String FILE_DIR = FileConstant.FILE_SAVE_DIR + "/pdf";

  @Tool(description = "Generate a PDF file with given content")
  public String generatePDF(@ToolParam(description = "Name of the file to save the PDF.")String fileName,
                            @ToolParam(description = "Content to write to the PDF.")String content) {
    String filePath = FILE_DIR + "/" + fileName;
    try {
      FileUtil.mkdir(FILE_DIR);
      try (PdfWriter writer = new PdfWriter(filePath);
        PdfDocument pdfDocument = new PdfDocument(writer);
        Document document = new Document(pdfDocument)) {
        // 字体
        PdfFont font = PdfFontFactory.createFont("STSongStd-Light", "UniGB-UCS2-H");
        document.setFont(font);
        // 段落
        Paragraph paragraph = new Paragraph(content);
        document.add(paragraph);
      }
      return "PDF generated successfully to: " + filePath;
    } catch (Exception e) {
      return "Error generating PDF: " + e.getMessage();
    }
  }
}
