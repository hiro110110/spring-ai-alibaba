package com.shuanghua.ai.alibaba;

import java.text.SimpleDateFormat;
import java.util.Date;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.alibaba.cloud.ai.graph.agent.ReactAgent;

@Configuration
public class ExecutionAgentConfig {

	@Bean("executionAgent")
	ReactAgent executionAgent(ChatModel chatModel, SandboxPythonTool sandboxPythonTool)
			throws NoSuchMethodException, SecurityException {
		return ReactAgent.builder().name("executionAgent").description("Python代码生成和执行Agent")
				.instruction("负责根据任务需求，生成Python代码并执行获得结果。").systemPrompt("""
						请根据任务需求和MCP工具信息，生成Python代码并执行，返回执行结果。
						**注意**：
						1、不要生成例如文件操作，创建进程等危险操作；
						2、所有调用的接口都会返回JSON格式的数据，Python代码应该以JSON字符串的方式返回结果；
						3、请通过代码获取当前时间，再获取相应的时间范围，不要用你认为的当前时间和数据的时间作为当前时间；
						4、你可以使用requests发送请求；
						5、除非有必要，否则不需要显示太多思考过程，直接生成代码并执行就可以；
						6、python环境问题代码执行出错时，不要重试，直接结束任务并提示环境问题；
						""".replace("${currentTime}", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date())))
				.methodTools(sandboxPythonTool).model(chatModel).returnReasoningContents(false)
				.outputKey("executionResult").build();
	}

}
