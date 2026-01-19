package com.shuanghua.ai.alibaba;

import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.agent.flow.agent.SequentialAgent;

@Configuration
public class AgenticRAGConfig {

	@Bean("agenticRAGAgent")
	SequentialAgent agenticRAGAgent(@Qualifier("domainRecognitionAgent") ReactAgent domainRecognitionAgent,
			@Qualifier("analyzeAgent") ReactAgent analyzeAgent, @Qualifier("planningAgent") ReactAgent planningAgent,
			@Qualifier("executionAgent") ReactAgent executionAgent) {
		return SequentialAgent.builder().name("agenticRAGAgent")
				.subAgents(List.of(domainRecognitionAgent, analyzeAgent, planningAgent, executionAgent)).build();
	}

}
