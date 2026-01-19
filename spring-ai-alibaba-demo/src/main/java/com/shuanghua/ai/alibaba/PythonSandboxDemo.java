package com.shuanghua.ai.alibaba;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class PythonSandboxDemo {

	public static void main(String[] args) throws Exception {

		List<String> command = List.of("docker", "run", "--rm", "-i", "--cpus=1", "--memory=512m", "--pids-limit=64",
				"--read-only", "--tmpfs", "/tmp:rw,size=100m", "python-sandbox:1.0");

		ProcessBuilder pb = new ProcessBuilder(command);
		Process process = pb.start();

		// 1️⃣ 写 Python 代码到 stdin
		try (BufferedWriter writer = new BufferedWriter(
				new OutputStreamWriter(process.getOutputStream(), StandardCharsets.UTF_8))) {

			writer.write(
					"import json\nimport requests\nfrom datetime import datetime, timedelta\n\n# 获取当前时间\nnow = datetime.now()\n# 计算去年十一月\nlast_year = now.year - 1\nnovember_start = datetime(last_year, 11, 1)\nnovember_end = datetime(last_year, 11, 30)  # 十一月有30天\n\n# 格式化日期字符串\nstart_str = november_start.strftime('%Y-%m-%d')\nend_str = november_end.strftime('%Y-%m-%d')\n\n# 第一个API的URL和头信息\nurl1 = 'http://10.10.20.74:9935/pecpurchaseorder/purchaseordertracking'\nheaders1 = {\n    'Authorization': 'eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJjYWNoZUtleSI6IkNPTlNPTEU6VVNFUl9UT0tFTjphZG1pbjozNTk5NTAxNzI4MjcxODQzMzI4IiwiY2xpZW50Q29kZSI6IjgwMCIsImlzcyI6Ik1JTkciLCJpc0FwcCI6ImZhbHNlIiwidXNlckNvZGUiOiJhZG1pbiJ9.OsyMWRXXmsqJb20l1OgxKu7raAWhjC9x_m_wXhiVkGM',\n    'callType': 'inner',\n    'User-Agent': 'Apifox/1.0.0 (https://apifox.com)',\n    'Content-Type': 'application/json',\n    'Accept': '*/*',\n    'Host': '10.10.20.74:9935',\n    'Connection': 'keep-alive'\n}\n\n# 第一个请求的数据\ndata1 = {\n    \"entityName\": \"PurchaseOrder\",\n    \"includes\": [\"purchaseOrderNo\", \"createTime\"],\n    \"page\": 1,\n    \"pageSize\": 100,  # 使用较大的pageSize\n    \"params\": {\n        \"GE_purchaseOrder.createTime\": start_str,\n        \"LE_purchaseOrder.createTime\": end_str\n    }\n}\n\n# 发送第一个请求\nresponse1 = requests.post(url1, headers=headers1, json=data1)\nif response1.status_code != 200:\n    # 处理错误\n    result = {\"error\": f\"First API failed with status code: {response1.status_code}\"}\n    print(json.dumps(result))\nelse:\n    data1_resp = response1.json()\n    # 假设响应中有数据列表，提取采购订单号\n    # 响应结构未知，假设有'data'字段包含列表，每个元素有'purchaseOrderNo'\n    if 'data' in data1_resp and isinstance(data1_resp['data'], list):\n        purchase_order_nos = [item['purchaseOrderNo'] for item in data1_resp['data'] if 'purchaseOrderNo' in item]\n    else:\n        purchase_order_nos = []\n\n    # 如果没有采购订单，直接返回\n    if not purchase_order_nos:\n        result = {\"message\": \"No purchase orders found for last November\", \"data\": []}\n        print(json.dumps(result))\n    else:\n        # 第二个API的URL和头信息\n        url2 = 'http://10.10.20.74:9957/imreceivingnotemcp/queryreceivingnotelist'\n        headers2 = {\n            'Authorization': 'eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJjYWNoZUtleSI6IkNPTlNPTEU6VVNFUl9UT0tFTjphZG1pbjozNTk5NTAxNzI4MjcxODQzMzI4IiwiY2xpZW50Q29kZSI6IjgwMCIsImlzcyI6Ik1JTkciLCJpc0FwcCI6ImZhbHNlIiwidXNlckNvZGUiOiJhZG1pbiJ9.OsyMWRXXmsqJb20l1OgxKu7raAWhjC9x_m_wXhiVkGM',\n            'callType': 'inner',\n            'User-Agent': 'Apifox/1.0.0 (https://apifox.com)',\n            'Content-Type': 'application/json',\n            'Accept': '*/*',\n            'Host': '10.10.20.74:9957',\n            'Connection': 'keep-alive'\n        }\n\n        # 第二个请求的数据\n        data2 = {\n            \"page\": 1,\n            \"pageSize\": 100,\n            \"params\": {\n                \"EQ_returnFlag\": \"退货\",\n                \"IN_purchaseOrderNo\": \",\".join(purchase_order_nos)  # 逗号分隔的字符串\n            }\n        }\n\n        # 发送第二个请求\n        response2 = requests.post(url2, headers=headers2, json=data2)\n        if response2.status_code != 200:\n            result = {\"error\": f\"Second API failed with status code: {response2.status_code}\"}\n            print(json.dumps(result))\n        else:\n            data2_resp = response2.json()\n            # 返回结果\n            result = {\n                \"message\": \"Success\",\n                \"data\": data2_resp  # 直接返回第二个API的响应数据\n            }\n            print(json.dumps(result))");
			writer.flush();
		}

		// 2️⃣ 读 stdout
		String stdout;
		try (InputStream is = process.getInputStream()) {
			stdout = new String(is.readAllBytes(), StandardCharsets.UTF_8);
		}

		// 3️⃣ 读 stderr
		String stderr;
		try (InputStream es = process.getErrorStream()) {
			stderr = new String(es.readAllBytes(), StandardCharsets.UTF_8);
		}

		int exitCode = process.waitFor();

		System.out.println("exitCode = " + exitCode);
		System.out.println("stdout:\n" + stdout);
		System.out.println("stderr:\n" + stderr);
	}
}
