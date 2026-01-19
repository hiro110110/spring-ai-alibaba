package com.shuanghua.ai.alibaba;

import java.util.HashMap;
import java.util.Map;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import com.alibaba.fastjson.JSONObject;

@Service
public class KnowledgeRetriver {

	private final WebClient webClient;

	public KnowledgeRetriver(WebClient webClient) {
		this.webClient = webClient;
	}

	@Tool(description = "从知识库获取知识")
	public String retriveKnowledge(@ToolParam(description = "知识描述，正常情况下可直接使用用户问题") String query,
			@ToolParam(description = "业务域，包含scope-main，scope-second和bizobject的JSON字符串") String domain) {
		// 构造请求体 JSON 对象
		Map<String, Object> requestBody = new HashMap<>();
		requestBody.put("query", query);
		requestBody.put("domain", domain); // 注意：domain 是字符串！
		return webClient.post().uri("http://10.10.20.70:5670/spaces/310/retrieve")
				.contentType(MediaType.APPLICATION_JSON).bodyValue(JSONObject.toJSONString(requestBody)).retrieve()
				.bodyToMono(String.class).block();
	}

}
