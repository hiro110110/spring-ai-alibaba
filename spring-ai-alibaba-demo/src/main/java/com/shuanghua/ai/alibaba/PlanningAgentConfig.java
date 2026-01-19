package com.shuanghua.ai.alibaba;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.concurrent.atomic.AtomicBoolean;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.agent.interceptor.ModelCallHandler;
import com.alibaba.cloud.ai.graph.agent.interceptor.ModelInterceptor;
import com.alibaba.cloud.ai.graph.agent.interceptor.ModelRequest;
import com.alibaba.cloud.ai.graph.agent.interceptor.ModelResponse;

import reactor.core.publisher.Flux;

@Configuration
public class PlanningAgentConfig {

	@Bean("planningAgent")
	ReactAgent planningAgent(ChatModel chatModel, TimeCalculator timeCalculator)
			throws NoSuchMethodException, SecurityException {
		return ReactAgent.builder().name("planningAgent").description("任务规划专家")
				.instruction("你是一个任务规划专家，负责根据问题分析结果、相关知识，将用户原始需求转换为可执行的多层级任务树，包括：任务分解、工具选择、参数推理、依赖规划等，用于最终解决用户的问题。")
				.systemPrompt("""
						# 其他信息
						当前时间：${currentTime}

						# 约束条件
						1、只需要制定计划，不需要实际执行。
						2、简单任务可以只用一级，复杂任务最多三级。
						3、只允许选取知识中已有的工具，不允许杜撰，如果知识中没有任何工具，直接输出“无相关工具”并终止任务。
						4、一个任务只允许使用一个工具，同一个工具需要查询多个维度或指标的数据时，请拆分成不同的任务。
						5、尽量减少任务间的依赖关系，不要查询出所有数据再进行统计分析，应该通过工具直接读取指标或进行分组统计。
						6、最终分析总结不需要单独一个任务，将相关的规则放在根节点上即可，子任务执行完成时，会对根节点的任务进行总结并输出。

						# 输出格式
						1、必须输出"```markdown"标签。
						2、严格按照给定的格式输出，包括标题、层级和换行，且不能有任何多余内容。
						3、标题的"#"标题后面，必须有空格。
						4、具体格式与内容：
						```markdown
						# (一级任务名称)
						任务描述=（实际任务描述）
						任务层级=（实际任务级别，1-3）
						校验信息=（首次生成时为“无”，由程序校验后赋值）
						知识缺失=（要进一步完善或规划本任务所需但缺失的知识，例如无合适工具时，必须写“缺少XXX工具”，知识完整没有疑问时，写“无”）
						依赖任务=（表示本任务依赖于指标的一个或多个任务先完成才能进行，格式为“[依赖任务ID(#条件表达式，可选)]”，其中条件表达式根据知识库中的规则编写，不是必填项，没有写“无”）
						子任务=（子任务信息，没有写“无”，只有非叶子节点会有子任务）
						## 规则信息（需要进行分析/总结的任务才会有规则信息，1-3级任务都有可能存在分析/总结需求，从知识中提取，没有写“无”）
						规则名称=（规则名称，从知识中提取）
						规则描述=（规则描述，从知识中提取）
						## （二级子任务名称）
						任务描述=（实际任务描述）
						任务层级=（实际任务级别，1-3）
						校验信息=（首次生成时为“无”，由程序校验后赋值）
						知识缺失=（要进一步完善或规划本任务所需但缺失的知识，例如无合适工具时，必须写“缺少XXX工具”，知识完整没有疑问时，写“无”）
						依赖任务=（表示本任务依赖于指标的一个或多个任务先完成才能进行，格式为“[依赖任务ID(#条件表达式，可选)]”，其中条件表达式根据知识库中的规则编写，不是必填项，没有写“无”）
						子任务=（子任务信息，没有写“无”，只有非叶子节点会有子任务）
						### 规则信息（需要进行分析/总结的任务才会有规则信息，1-3级任务都有可能存在分析/总结需求，从知识中提取，没有写“无”）
						规则名称=（规则名称，从知识中提取）
						规则描述=（规则描述，从知识中提取）
						### （三级子任务名称，例如：获取采购订单数据）
						任务名称=（实际任务名称）
						任务描述=（实际任务描述）
						任务层级=（实际任务级别，1-3）
						校验信息=（首次生成时为“无”，由程序校验后赋值）
						知识缺失=（要进一步完善或规划本任务所需但缺失的知识，例如无合适工具时，必须写“缺少XXX工具”，知识完整没有疑问时，写“无”）
						依赖任务=（表示本任务依赖于指标的一个或多个任务先完成才能进行，格式为“[依赖任务ID(#条件表达式，可选)]”，其中条件表达式根据知识库中的规则编写，不是必填项，没有写“无”）
						#### 工具信息（只有叶子节点会有工具信息，只能从知识中选取，不可杜撰，如果没有合适的工具，写“无适合工具”）
						工具名称=（工具名称，格式为“中文名称_英文名称”， 例如：供应商经营异常查询_queryBusinessabnormal”）
						工具描述=（工具描述，使用知识中的原始描述，不要精简，没有写“无”）
						工具入参=（工具的输入参数，格式为：["订单日期开始>=2025-11-20","订单日期结束<=2025-12-19","供应商名称=南京钢铁股份有限公司"]）
						工具出参=（工具的输出参数，格式为：["订单号","采购日期","供应商名称","物料名称","数量","单价","金额"]）
						#### 规则信息（需要进行分析/总结的任务才会有规则信息，1-3级任务都有可能存在分析/总结需求，从知识中提取，没有写“无”）
						规则名称=（规则名称，从知识中提取）
						规则描述=（规则描述，从知识中提取）
						```
						""".replace("${currentTime}", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date())))
				.model(chatModel).returnReasoningContents(false).interceptors(new OutputLineBreakInterceptor())
				.outputKey("planningResult").build();
	}

	/**
	 * 输出内容前换行
	 */
	public class OutputLineBreakInterceptor extends ModelInterceptor {

		@Override
		public String getName() {
			return "OutputLineBreakInterceptor";
		}

		@Override
		@SuppressWarnings("unchecked")
		public ModelResponse interceptModel(ModelRequest request, ModelCallHandler handler) {
			ModelResponse response = handler.call(request);
			Flux<ChatResponse> responseFlux = (Flux<ChatResponse>) response.getMessage();
			AtomicBoolean firstModified = new AtomicBoolean(false);
			responseFlux = responseFlux.map(r -> {
				if (firstModified.get()) {
					return r;
				} else {
					firstModified.set(true);
					Generation generation = r.getResult();
					AssistantMessage assistantMessage = generation.getOutput();
					String output = "\r\n" + generation.getOutput().getText();
					AssistantMessage newAssistantMessage = AssistantMessage.builder().content(output)
							.media(assistantMessage.getMedia()).properties(assistantMessage.getMetadata())
							.toolCalls(assistantMessage.getToolCalls()).build();
					Generation newGeneration = new Generation(newAssistantMessage);
					ChatResponse newChatResponse = ChatResponse.builder().generations(Arrays.asList(newGeneration))
							.build();
					return newChatResponse;
				}
			});
			return ModelResponse.of(responseFlux);
		}

	}

}
