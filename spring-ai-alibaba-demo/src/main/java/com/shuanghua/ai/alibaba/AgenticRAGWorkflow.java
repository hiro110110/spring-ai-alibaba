package com.shuanghua.ai.alibaba;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.alibaba.cloud.ai.graph.KeyStrategy;
import com.alibaba.cloud.ai.graph.StateGraph;
import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.exception.GraphStateException;
import com.alibaba.cloud.ai.graph.state.strategy.ReplaceStrategy;

@Service
public class AgenticRAGWorkflow {

	private final ReactAgent domainRecognitionAgent;

	private final ReactAgent analyzeAgent;

	private final ReactAgent planningAgent;

	public AgenticRAGWorkflow(ReactAgent domainRecognitionAgent, ReactAgent analyzeAgent, ReactAgent planningAgent) {
		super();
		this.domainRecognitionAgent = domainRecognitionAgent;
		this.analyzeAgent = analyzeAgent;
		this.planningAgent = planningAgent;
	}

	public StateGraph buildWorkflow() {
		StateGraph workflow = new StateGraph("agenticRAGWorkflow", () -> {
			Map<String, KeyStrategy> keyStrategies = new HashMap<>();
			keyStrategies.put("", new ReplaceStrategy());
			return keyStrategies;
		});

		try {
			workflow.addNode("domainRecognitionAgent", domainRecognitionAgent.asNode(true, true));
			workflow.addNode("analyzeAgent", analyzeAgent.asNode(true, true));
			workflow.addNode("planningAgent", planningAgent.asNode(true, true));

			workflow.addEdge(StateGraph.START, "domainRecognitionAgent");
			workflow.addEdge("domainRecognitionAgent", "analyzeAgent");
			workflow.addEdge("analyzeAgent", "planningAgent");
			workflow.addEdge("planningAgent", StateGraph.END);
		} catch (GraphStateException e) {
			e.printStackTrace();
		}

		return workflow;
	}

}
