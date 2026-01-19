package com.shuanghua.ai.alibaba;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.http.HttpHeaders;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import io.modelcontextprotocol.client.McpAsyncClient;
import io.modelcontextprotocol.client.McpClient;
import io.modelcontextprotocol.client.transport.WebFluxSseClientTransport;
import io.modelcontextprotocol.spec.McpClientTransport;
import io.modelcontextprotocol.spec.McpSchema.ClientCapabilities;
import reactor.netty.http.client.HttpClient;

@Component
public class HigressMcpClient {

	/** TODO：后续需要加入Client定时清理机制，避免token失效后，Client对象还一直存在无限占用资源 */
	private static final ConcurrentHashMap<String, Map<String, McpAsyncClient>> MCP_CLIENTS = new ConcurrentHashMap<String, Map<String, McpAsyncClient>>();

	public McpAsyncClient getAsyncClient(String mcpServerUrl, String token) {
		Map<String, McpAsyncClient> tokenClients = MCP_CLIENTS.get(token);
		if (tokenClients == null) {
			tokenClients = new HashMap<String, McpAsyncClient>();
		}
		McpAsyncClient client = tokenClients.get(mcpServerUrl);
		if (client == null) {
			WebClient.Builder webClientBuilder = WebClient.builder().baseUrl(mcpServerUrl)
					.defaultHeader(HttpHeaders.AUTHORIZATION, token)
					.clientConnector(new ReactorClientHttpConnector(HttpClient.create().keepAlive(false)));
			McpClientTransport transport = WebFluxSseClientTransport.builder(webClientBuilder).build();
			ClientCapabilities clientCapabilities = ClientCapabilities.builder().roots(true).build();
			client = McpClient.async(transport).capabilities(clientCapabilities).build();
			tokenClients.put(mcpServerUrl, client);
			MCP_CLIENTS.put(token, tokenClients);
		}
		return client;
	}

}
