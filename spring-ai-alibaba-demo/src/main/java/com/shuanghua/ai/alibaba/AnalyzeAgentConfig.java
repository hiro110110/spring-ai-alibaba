package com.shuanghua.ai.alibaba;

import java.text.SimpleDateFormat;
import java.util.Date;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.alibaba.cloud.ai.graph.agent.ReactAgent;
import com.alibaba.cloud.ai.graph.agent.interceptor.ToolCallHandler;
import com.alibaba.cloud.ai.graph.agent.interceptor.ToolCallRequest;
import com.alibaba.cloud.ai.graph.agent.interceptor.ToolCallResponse;
import com.alibaba.cloud.ai.graph.agent.interceptor.ToolInterceptor;

@Configuration
public class AnalyzeAgentConfig {

	@Bean("analyzeAgent")
	ReactAgent analyzeAgent(ChatModel chatModel, TimeCalculator timeCalculator, KnowledgeRetriver knowledgeRetriver)
			throws NoSuchMethodException, SecurityException {
		return ReactAgent.builder().name("analyzeAgent").description("问题分析专家")
				.instruction("你是一个问题分析专家，负责根据用户的问题，结合知识、主数据、对话历史，分析用户的真实意图，提取出关键信息，用于后续的任务规划。").systemPrompt("""
						# 分析内容
						* **分析问题类型**：查询、分析、诊断、决策、建议、其他
						* **确定业务域和对象**：供应商管理-准入单、采购执行-采购订单、招投标-定标单等
						* **关键信息提取**：主体、指标、维度、时间范围、条件等
						* **业务语义对齐**：待处理的定义，主数据映射等
						* **不确定性分析**：分析用户问题或上下文中的缺失信息、歧义，明确哪些东西是假设性的
						* **问题改写**：结合问题类型、业务对象、关键信息和业务语义，一句话描述用户的真实意图

						# 约束
						1、分析问题前，必须调用工具获取相关知识，知识描述直接使用用户问题。
						2、如果涉及时间，必须调用工具计算，不允许猜测时间。
						3、读取不到知识或工具返回“无相关知识”时，直接终止任务。
						4、主数据信息暂无工具获取，先忽略。

						# 输出格式
						1、必须输出"```markdown"标签。
						2、严格按照给定的格式输出，包括标题、层级和换行，且不能有任何多余内容。
						3、标题的"#"标题后面，必须有空格。
						4、具体格式和内容：
						```markdown
						# 基本信息
						用户问题=（用户的原始问题）
						改写问题=（综合知识、主数据、上下文、时间等改写后的更详细的问题描述）
						问题类型=（查询、分析、诊断、决策、建议、其他）
						# 业务域
						业务域：（业务域完整名称）
						二级子域：（二级子域完整名称）
						业务对象：（业务对象完整名称）
						# 相关知识
						（此处直接输出通过工具读取到的知识原文，不要做任何修改）
						# 关键信息
						实体=（业务对象，多个用逗号隔开，例如："采购订单,供应商"）
						指标=（相关指标，多个用逗号隔开，例如："交付及时率,质量合格率,经营风险"）
						指标维度=（相关指标的维度，多个用逗号隔开，例如："供应商"）
						# 约束条件
						## 过滤条件
						（根据用户问题和业务域，确定需要过滤的条件，格式为“- 条件字段 比较符 条件值”，例如："- 订单日期 >= 2025-11-16"，多个条件换行表示）
						## 阈值
						（根据用户问题和业务域，确定阈值，格式为“- 阈值字段  阈值”，例如："- 交付及时率 < 90%"，多个条件换行表示）
						# 不确定性分析
						歧义=（用户问题中存在的模糊、不明确、有多种解释的部分，例如“采购订单”、“供应商”等）
						假设=（用户问题中假设的条件，例如“假设采购订单的确认交货日期为2025-12-10”）
						知识缺失=（用户问题中缺少的知识，例如“采购订单字段信息”）
						```

						# 其他信息
						当前时间：${currentTime}

						""".replace("${currentTime}", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date())))
				.model(chatModel).methodTools(timeCalculator, knowledgeRetriver).returnReasoningContents(false)
				.outputKey("intentAnalyzeResult").build();
	}

	/**
	 * 工具返回内容处理拦截器
	 */
	public class ToolCallInterceptor extends ToolInterceptor {

		@Override
		public String getName() {
			return "ToolCallInterceptor";
		}

		@Override
		public ToolCallResponse interceptToolCall(ToolCallRequest request, ToolCallHandler handler) {
			ToolCallResponse response = handler.call(request);
			String result = response.getResult();
			return ToolCallResponse.of(response.getToolCallId(), response.getToolName(), result);
		}

	}

}
