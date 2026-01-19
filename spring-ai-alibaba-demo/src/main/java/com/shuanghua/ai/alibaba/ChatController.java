package com.shuanghua.ai.alibaba;

import java.util.Map;

import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alibaba.cloud.ai.graph.OverAllState;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.alibaba.fastjson.JSONObject;

import io.swagger.v3.oas.annotations.parameters.RequestBody;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/chat")
public class ChatController {

	private final AgenticRAGWorkflow agenticRAGWorkflow;

	public ChatController(AgenticRAGWorkflow agenticRAGWorkflow) {
		super();
		this.agenticRAGWorkflow = agenticRAGWorkflow;
	}

	@PostMapping("completion")
	public Flux<String> completion(@RequestBody JSONObject request) {
		String question = request.getString("question");
		return Flux.just(question);
	}

	@PostMapping("/start_workflow")
	public String startWorkflow(@RequestParam String question) throws GraphStateException {
		Message message = new UserMessage(question);
		OverAllState state = agenticRAGWorkflow.buildWorkflow().compile().invoke(Map.of("messages", message)).get();
		StringBuilder output = new StringBuilder();
		state.data().forEach((k, v) -> {
			output.append(k).append("output：\r\n").append(v);
		});
		return output.toString();
	}

}
