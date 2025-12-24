package com.zhen.aiagent.tools;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

public class WebSearchTool {
  private static final String SEARCH_API_URL = "https://www.searchapi.io/api/v1/search";

  private final String apiKey;

  public WebSearchTool(String apiKey) {
    this.apiKey = apiKey;
  }

  @Tool(description = "Search for information from Baidu Search Engine")
  public String search(@ToolParam(description = "Search query keyword") String query) {
    HashMap<String, Object> paramMap = new HashMap<>();
    paramMap.put("q", query);
    paramMap.put("api_key", apiKey);
    paramMap.put("engine", "baidu");
    try {
      String response = HttpUtil.get(SEARCH_API_URL, paramMap);
      JSONObject jsonObject = JSONUtil.parseObj(response);
      JSONArray organicResults = jsonObject.getJSONArray("organic_results");
      String string = organicResults.get(0).toString();
      System.out.println("Web Search Result: " + string);
      return string;
    } catch (Exception e) {
      return "Error searching Baidu: " + e.getMessage();
    }
  }
}
