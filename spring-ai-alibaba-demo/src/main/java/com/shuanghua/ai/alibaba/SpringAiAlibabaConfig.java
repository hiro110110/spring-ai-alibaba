package com.shuanghua.ai.alibaba;

import java.util.ArrayList;
import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

import com.alibaba.cloud.ai.agent.studio.loader.AgentLoader;
import com.alibaba.cloud.ai.graph.agent.Agent;

@Configuration
public class SpringAiAlibabaConfig {

    @Bean
    WebClient webClient() {
        return WebClient.builder().build();
    }

    @Bean
    AgentLoader agentLoader() {
        return new AgentLoader() {

            @Override
            public Agent loadAgent(String name) {
                return (Agent)ApplicationContextHolder.get().getBean(name);
            }

            @Override
            public List<String> listAgents() {
                return new ArrayList<>(ApplicationContextHolder.get().getBeansOfType(Agent.class).keySet());
            }
        };
    }

}
