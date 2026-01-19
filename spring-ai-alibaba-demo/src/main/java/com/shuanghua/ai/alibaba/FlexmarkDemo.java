package com.shuanghua.ai.alibaba;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.vladsch.flexmark.ast.*;
import com.vladsch.flexmark.parser.Parser;
import com.vladsch.flexmark.util.ast.Document;
import com.vladsch.flexmark.util.ast.NodeVisitor;
import com.vladsch.flexmark.util.ast.VisitHandler;
import com.vladsch.flexmark.util.data.MutableDataSet;

import java.io.File;
import java.util.*;

public class FlexmarkDemo {

	static class Task {
		private String name;
		private String description;
		private int level;
		private String validationMsg;
		private String knowledgeMissing;
		private List<String> depends = new ArrayList<>();
		private List<String> childrenIds = new ArrayList<>();
		private List<RuleInfo> rules = new ArrayList<>();
		private List<Task> children = new ArrayList<>();
		private ToolInfo tool;

		// Getters and setters
		public String getName() {
			return name;
		}

		public void setName(String name) {
			this.name = name;
		}

		public String getDescription() {
			return description;
		}

		public void setDescription(String description) {
			this.description = description;
		}

		public int getLevel() {
			return level;
		}

		public void setLevel(int level) {
			this.level = level;
		}

		public String getValidationMsg() {
			return validationMsg;
		}

		public void setValidationMsg(String validationMsg) {
			this.validationMsg = validationMsg;
		}

		public String getKnowledgeMissing() {
			return knowledgeMissing;
		}

		public void setKnowledgeMissing(String knowledgeMissing) {
			this.knowledgeMissing = knowledgeMissing;
		}

		public List<String> getDepends() {
			return depends;
		}

		public void setDepends(List<String> depends) {
			this.depends = depends;
		}

		public List<String> getChildrenIds() {
			return childrenIds;
		}

		public void setChildrenIds(List<String> childrenIds) {
			this.childrenIds = childrenIds;
		}

		public List<RuleInfo> getRules() {
			return rules;
		}

		public void setRules(List<RuleInfo> rules) {
			this.rules = rules;
		}

		public List<Task> getChildren() {
			return children;
		}

		public void setChildren(List<Task> children) {
			this.children = children;
		}

		public ToolInfo getTool() {
			return tool;
		}

		public void setTool(ToolInfo tool) {
			this.tool = tool;
		}
	}

	static class RuleInfo {
		private String name;
		private String description;

		public String getName() {
			return name;
		}

		public void setName(String name) {
			this.name = name;
		}

		public String getDescription() {
			return description;
		}

		public void setDescription(String description) {
			this.description = description;
		}
	}

	static class ToolInfo {
		private String name;
		private String description;
		private List<String> inParams = new ArrayList<>();
		private List<String> outParams = new ArrayList<>();

		public String getName() {
			return name;
		}

		public void setName(String name) {
			this.name = name;
		}

		public String getDescription() {
			return description;
		}

		public void setDescription(String description) {
			this.description = description;
		}

		public List<String> getInParams() {
			return inParams;
		}

		public void setInParams(List<String> inParams) {
			this.inParams = inParams;
		}

		public List<String> getOutParams() {
			return outParams;
		}

		public void setOutParams(List<String> outParams) {
			this.outParams = outParams;
		}
	}

	public static void main(String[] args) {
		String markdown = """
				# 分析近一个月给南京钢铁的采购订单风险
				任务描述=分析从2025年12月9日到2026年1月7日期间，向供应商“南京钢铁”下达的所有采购订单是否存在风险，包括订单重大风险（如订单逾期且物料库存低于安全库存且供应商存在经营风险）、待供应商确认的订单、需采购方确认的变更订单等风险情况
				任务层级=1
				校验信息=无
				知识缺失=无
				依赖任务=无
				子任务=获取待确认订单、获取变更订单、获取未完成订单、分析订单重大风险
				## 规则信息
				规则名称=订单重大风险
				规则描述=当订单存在逾期，且该物料的库存低于安全库存，且供应商存在经营风险，则存在重大风险
				## 获取待确认订单
				任务描述=查询近一个月（2025-12-09至2026-01-07）供应商为“南京钢铁”且确认状态为“待确认”的采购订单
				任务层级=2
				校验信息=无
				知识缺失=无
				依赖任务=无
				子任务=无
				### 规则信息
				规则名称=待供应商确认的订单
				规则描述=采购订单主单的[确认状态]为待确认的订单
				### 工具信息
				工具名称=采购订单查询_queryPurchaseOrderTracking
				工具描述=采购订单查询是一个数据查询接口，可以查询采购订单基本信息以及对应的采购订单明细信息。该接口支持基于采购订单的2类场景查询：1、采购订单基本信息 – 只查询采购订单基本信息；2、采购订单明细信息 – 可查询采购订单基本信息，以及相关的采购订单明细信息。若查询的条件只包含采购订单相关信息，则直接调用此接口查询数据。
				工具入参=["订单日期开始>=2025-12-09","订单日期结束<=2026-01-07","供应商名称=南京钢铁","确认状态=待确认"]
				工具出参=["订单号","采购日期","供应商名称","物料名称","数量","单价","金额","确认状态","单据状态"]
				## 获取变更订单
				任务描述=查询近一个月（2025-12-09至2026-01-07）供应商为“南京钢铁”且确认状态为“变更”的采购订单
				任务层级=2
				校验信息=无
				知识缺失=无
				依赖任务=无
				子任务=无
				### 规则信息
				规则名称=需采购方确认的变更订单
				规则描述=采购订单主单的[确认状态]为变更的订单
				### 工具信息
				工具名称=采购订单查询_queryPurchaseOrderTracking
				工具描述=采购订单查询是一个数据查询接口，可以查询采购订单基本信息以及对应的采购订单明细信息。该接口支持基于采购订单的2类场景查询：1、采购订单基本信息 – 只查询采购订单基本信息；2、采购订单明细信息 – 可查询采购订单基本信息，以及相关的采购订单明细信息。若查询的条件只包含采购订单相关信息，则直接调用此接口查询数据。
				工具入参=["订单日期开始>=2025-12-09","订单日期结束<=2026-01-07","供应商名称=南京钢铁","确认状态=变更"]
				工具出参=["订单号","采购日期","供应商名称","物料名称","数量","单价","金额","确认状态","单据状态"]
				## 获取未完成订单
				任务描述=查询近一个月（2025-12-09至2026-01-07）供应商为“南京钢铁”且单据状态不为“关闭”或“取消”的采购订单
				任务层级=2
				校验信息=无
				知识缺失=无
				依赖任务=无
				子任务=无
				### 规则信息
				规则名称=未完成的订单
				规则描述=采购订单主单的[单据状态]不等于关闭、取消的订单
				### 工具信息
				工具名称=采购订单查询_queryPurchaseOrderTracking
				工具描述=采购订单查询是一个数据查询接口，可以查询采购订单基本信息以及对应的采购订单明细信息。该接口支持基于采购订单的2类场景查询：1、采购订单基本信息 – 只查询采购订单基本信息；2、采购订单明细信息 – 可查询采购订单基本信息，以及相关的采购订单明细信息。若查询的条件只包含采购订单相关信息，则直接调用此接口查询数据。
				工具入参=["订单日期开始>=2025-12-09","订单日期结束<=2026-01-07","供应商名称=南京钢铁","单据状态!=关闭","单据状态!=取消"]
				工具出参=["订单号","采购日期","供应商名称","物料名称","数量","单价","金额","确认状态","单据状态"]
				## 分析订单重大风险
				任务描述=分析近一个月（2025-12-09至2026-01-07）供应商为“南京钢铁”的采购订单是否存在重大风险（订单逾期且物料库存低于安全库存且供应商存在经营风险）
				任务层级=2
				校验信息=无
				知识缺失=无
				依赖任务=无
				子任务=获取供应商经营风险、获取订单逾期及物料库存信息
				### 规则信息
				规则名称=订单重大风险
				规则描述=当订单存在逾期，且该物料的库存低于安全库存，且供应商存在经营风险，则存在重大风险
				### 获取供应商经营风险
				任务描述=查询供应商“南京钢铁”是否存在经营异常
				任务层级=3
				校验信息=无
				知识缺失=无
				依赖任务=无
				子任务=无
				#### 工具信息
				工具名称经营=供应商异常查询_queryBusinessabnormal
				工具描述=该接口支持查询供应商经营异常。
				工具入参=["供应商名称=南京钢铁"]
				工具出参=["供应商名称","经营异常状态"]
				#### 规则信息
				规则名称=无
				规则描述=无
				### 获取订单逾期及物料库存信息
				任务描述=查询近一个月（2025-12-09至2026-01-07）供应商为“南京钢铁”的采购订单的逾期情况，并关联查询订单中物料的库存与安全库存信息
				任务层级=3
				校验信息=无
				知识缺失=无
				依赖任务=无
				子任务=无
				#### 工具信息
				工具名称=采购订单跟踪查询_queryPurchaseOrderExecutionDetail
				工具描述=采购订单跟踪查询是一个聚合查询接口，它通过建立采购订单、送货单、收退货数据这三个核心实体间的关联关系，构建了一个统一的数据模型，此数据模型内的订单数据均为非取消状态的订单。该接口支持多维度、跨实体的灵活查询，意味着用户可以从任一实体的条件入口发起请求。接口会基于条件，自动关联并返回一个完整的数据图谱，其中不仅包括订单信息，还聚合了所有与之关联的送货信息、收货明细、收货明细质检结果。
				工具入参=["订单日期开始>=2025-12-09","订单日期结束<=2026-01-07","供应商名称=南京钢铁"]
				工具出参=["订单号","物料编码","物料名称","订单数量","已收货数量","计划交货日期","实际交货日期","工厂","库存量","安全库存量"]
				#### 规则信息
				规则名称=无
				规则描述=无
				""";

		try {
			// 解析Markdown并转换为Task树结构
			Task rootTask = parseMarkdownToTaskTree(markdown);

			// 转换为JSON写入文件
			writeTaskTreeToJson(rootTask, "output.json");

			System.out.println("任务树已成功写入output.json文件");

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * 解析Markdown文本并转换为Task树结构
	 */
	private static Task parseMarkdownToTaskTree(String markdown) {
		// 配置Flexmark解析器
		MutableDataSet options = new MutableDataSet();
		Parser parser = Parser.builder(options).build();
		Document document = parser.parse(markdown);

		// 创建任务映射表，用于建立父子关系
		final Map<String, Task> taskMap = new HashMap<>();
		final Task[] rootTask = { null };
		final String[] lastTaskName = { null };

		// 用于记录任务在Markdown中出现的顺序
		final List<String> taskOrder = new ArrayList<>();

		// 遍历Markdown节点
		NodeVisitor visitor = new NodeVisitor(new VisitHandler<>(Heading.class, node -> {
			int level = node.getLevel();
			String text = node.getText().toString();

			// 跳过规则信息和工具信息的标题
			if (text.contains("规则信息") || text.contains("工具信息")) {
				return;
			}

			// 创建任务
			Task task = new Task();
			task.setName(text);
			task.setLevel(level);

			// 如果是根任务（级别为1），设置为根任务
			if (level == 1) {
				rootTask[0] = task;
			}

			// 将任务添加到映射表
			taskMap.put(text, task);
			lastTaskName[0] = text;

			// 记录任务出现的顺序
			taskOrder.add(text);
		}), new VisitHandler<>(Paragraph.class, node -> {
			processKeyValuePairs(node.getChars().toString(), taskMap, lastTaskName[0]);
		}), new VisitHandler<>(BulletList.class, node -> {
			processKeyValuePairs(node.getChars().toString(), taskMap, lastTaskName[0]);
		}));

		visitor.visit(document);

		// 建立任务树结构，传入任务顺序信息
		buildTaskTree(taskMap, rootTask[0], taskOrder);

		return rootTask[0];
	}

	/**
	 * 处理键值对格式的文本
	 */
	private static void processKeyValuePairs(String text, Map<String, Task> taskMap, String lastTaskName) {
		// 将文本按行分割，处理每一行的键值对
		String[] lines = text.split("\n");
		for (String line : lines) {
			line = line.trim();
			if (line.isEmpty())
				continue;

			// 处理键值对格式
			if (line.contains("=")) {
				String[] parts = line.split("=", 2);
				if (parts.length == 2) {
					String key = parts[0].trim();
					String value = parts[1].trim();

					// 获取当前任务
					Task currentTask = getCurrentTask(taskMap, lastTaskName);
					if (currentTask == null) {
						continue;
					}

					// 根据键名设置对应的属性
					switch (key) {
					case "任务描述":
						currentTask.setDescription(value);
						break;
					case "任务层级":
						try {
							int level = Integer.parseInt(value);
							currentTask.setLevel(level);
						} catch (NumberFormatException e) {
							System.err.println("无法解析任务层级: " + value);
						}
						break;
					case "校验信息":
						currentTask.setValidationMsg(value);
						break;
					case "知识缺失":
						currentTask.setKnowledgeMissing(value);
						break;
					case "依赖任务":
						currentTask.setDepends(parseListValue(value));
						break;
					case "子任务":
						currentTask.setChildrenIds(parseListValue(value));
						break;
					case "规则名称":
						// 创建规则信息并添加到当前任务
						RuleInfo rule = new RuleInfo();
						rule.setName(value);
						addRuleToTask(currentTask, rule);
						break;
					case "规则描述":
						// 设置当前规则的描述
						setLastRuleDescription(currentTask, value);
						break;
					case "工具名称":
						// 创建工具信息并添加到当前任务
						ToolInfo tool = new ToolInfo();
						tool.setName(value);
						currentTask.setTool(tool);
						break;
					case "工具描述":
						// 设置当前工具的描述
						if (currentTask.getTool() != null) {
							currentTask.getTool().setDescription(value);
						}
						break;
					case "工具入参":
						// 设置当前工具的入参
						if (currentTask.getTool() != null) {
							currentTask.getTool().setInParams(parseParamsList(value));
						}
						break;
					case "工具出参":
						// 设置当前工具的出参
						if (currentTask.getTool() != null) {
							currentTask.getTool().setOutParams(parseParamsList(value));
						}
						break;
					}
				}
			}
		}
	}

	/**
	 * 获取当前任务
	 */
	private static Task getCurrentTask(Map<String, Task> taskMap, String taskName) {
		if (taskName != null && taskMap.containsKey(taskName)) {
			return taskMap.get(taskName);
		}
		return null;
	}

	/**
	 * 解析列表值（如依赖任务、子任务）
	 */
	private static List<String> parseListValue(String value) {
		if ("无".equals(value)) {
			return new ArrayList<>();
		}

		String cleanedValue = value.replaceAll("[\\[\\]]", "");
		String[] items = cleanedValue.split(",");
		List<String> result = new ArrayList<>();
		for (String item : items) {
			result.add(item.trim());
		}
		return result;
	}

	/**
	 * 解析参数列表（如工具入参、工具出参）
	 */
	private static List<String> parseParamsList(String value) {
		if ("无".equals(value)) {
			return new ArrayList<>();
		}

		// 如果是JSON数组格式，直接解析
		if (value.startsWith("[") && value.endsWith("]")) {
			try {
				// 使用Jackson解析JSON数组
				ObjectMapper mapper = new ObjectMapper();
				List<String> jsonList = mapper.readValue(value, new TypeReference<List<String>>() {
				});
				return jsonList;
			} catch (Exception e) {
				// 如果解析失败，继续使用原始字符串
			}
		}

		// 否则返回包含原始字符串的列表
		List<String> result = new ArrayList<>();
		result.add(value);
		return result;
	}

	/**
	 * 添加规则到任务
	 */
	private static void addRuleToTask(Task task, RuleInfo rule) {
		if (task.getRules() == null) {
			task.setRules(new ArrayList<>());
		}
		task.getRules().add(rule);
	}

	/**
	 * 设置最后一条规则的描述
	 */
	private static void setLastRuleDescription(Task task, String description) {
		if (task.getRules() != null && !task.getRules().isEmpty()) {
			RuleInfo lastRule = task.getRules().get(task.getRules().size() - 1);
			lastRule.setDescription(description);
		}
	}

	/**
	 * 建立任务树结构
	 */
	private static void buildTaskTree(Map<String, Task> taskMap, Task rootTask, List<String> taskOrder) {
		// 创建一个列表，保持任务在Markdown中出现的顺序
		List<Task> tasksInOrder = new ArrayList<>();

		// 首先添加根任务
		if (rootTask != null) {
			tasksInOrder.add(rootTask);
		}

		// 按照任务在Markdown中出现的顺序添加任务
		for (String taskName : taskOrder) {
			Task task = taskMap.get(taskName);
			if (task != null && task != rootTask) {
				tasksInOrder.add(task);
			}
		}

		// 建立父子关系
		for (int i = 0; i < tasksInOrder.size(); i++) {
			Task task = tasksInOrder.get(i);
			if (task.getLevel() == 1) {
				continue; // 跳过根任务
			}

			// 查找父任务
			Task parentTask = findParentTask(task, tasksInOrder, i);
			if (parentTask != null) {
				parentTask.getChildren().add(task);
			}
		}
	}

	/**
	 * 查找父任务
	 */
	private static Task findParentTask(Task childTask, List<Task> allTasks, int childIndex) {
		// 查找层级比当前任务小1的任务，并且在任务列表中位于当前任务之前
		int parentLevel = childTask.getLevel() - 1;

		// 从当前任务的位置往前遍历，找到最近的父级任务
		for (int i = childIndex - 1; i >= 0; i--) {
			Task task = allTasks.get(i);
			if (task.getLevel() == parentLevel) {
				return task;
			}
		}

		return null;
	}

	/**
	 * 将Task树转换为JSON并写入文件
	 */
	private static void writeTaskTreeToJson(Task rootTask, String fileName) throws Exception {
		ObjectMapper mapper = new ObjectMapper();
		mapper.enable(SerializationFeature.INDENT_OUTPUT);

		// 创建输出目录
		File outputFile = new File(fileName);

		// 写入JSON文件
		mapper.writeValue(outputFile, rootTask);
	}
}