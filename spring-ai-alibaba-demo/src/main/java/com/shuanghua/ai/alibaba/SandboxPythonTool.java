package com.shuanghua.ai.alibaba;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class SandboxPythonTool {

	private static final Logger LOGGER = LoggerFactory.getLogger(SandboxPythonTool.class);

	@Tool(name = "Python执行工具", description = "执行Python代码，并通过stdout返回结果")
	public String callPython(@ToolParam(description = "Python代码", required = true) String code) {
		LOGGER.info("开始执行python代码：\n{}", code);
		try {
			List<String> command = List.of("docker", "run", "--rm", "-i", "--cpus=1", "--memory=512m",
					"--pids-limit=64", "--read-only", "--tmpfs", "/tmp:rw,size=100m", "python-sandbox:1.0");

			ProcessBuilder pb = new ProcessBuilder(command);
			Process process = pb.start();

			try (BufferedWriter writer = new BufferedWriter(
					new OutputStreamWriter(process.getOutputStream(), StandardCharsets.UTF_8))) {

				writer.write(code);
				writer.flush();
			}

			String stdout;
			try (InputStream is = process.getInputStream()) {
				stdout = new String(is.readAllBytes(), StandardCharsets.UTF_8);
			}

			String stderr;
			try (InputStream es = process.getErrorStream()) {
				stderr = new String(es.readAllBytes(), StandardCharsets.UTF_8);
			}

			int exitCode = process.waitFor();

			String output = StringUtils.isBlank(stdout) ? stderr : stdout;
			LOGGER.info("执行结果：{} - {}", exitCode, output);
			return output;
		} catch (IOException | InterruptedException e) {
			return e.getMessage();
		}
	}

}
