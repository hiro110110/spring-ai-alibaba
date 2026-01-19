package com.shuanghua.ai.alibaba;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

@Service
public class TimeCalculator {

    @Tool(description = "实现根据时间范围枚举，计算出精确的开始时间和结束时间")
    public List<String>
        getTimeRange(@ToolParam(description = "时间范围，可选值：今天，昨天，明天，本周，一周内，一个月内，三个月内，半年内，一年内") String timeRange) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start, end;

        switch (timeRange) {
            case "今天":
                start = now.toLocalDate().atStartOfDay(); // 00:00:00
                end = now.toLocalDate().atTime(LocalTime.MAX); // 23:59:59.999999999 → 格式化后为 23:59:59
                break;

            case "昨天":
                LocalDate yesterday = now.toLocalDate().minusDays(1);
                start = yesterday.atStartOfDay();
                end = yesterday.atTime(LocalTime.MAX);
                break;

            case "明天":
                LocalDate tomorrow = now.toLocalDate().plusDays(1);
                start = tomorrow.atStartOfDay();
                end = tomorrow.atTime(LocalTime.MAX);
                break;

            case "本周":
                // 以周一为每周开始（可根据需求改为周日）
                DayOfWeek currentDay = now.getDayOfWeek();
                LocalDate weekStart = now.toLocalDate().minusDays(currentDay.getValue() - 1); // Monday = 1
                LocalDate weekEnd = weekStart.plusDays(6);
                start = weekStart.atStartOfDay();
                end = weekEnd.atTime(LocalTime.MAX);
                break;

            case "一周内":
                // 过去7天（含今天）
                start = now.minusDays(6).toLocalDate().atStartOfDay();
                end = now.toLocalDate().atTime(LocalTime.MAX);
                break;

            case "一个月内":
                // 过去30天
                start = now.minusDays(29).toLocalDate().atStartOfDay();
                end = now.toLocalDate().atTime(LocalTime.MAX);
                break;

            case "三个月内":
                // 过去90天
                start = now.minusDays(89).toLocalDate().atStartOfDay();
                end = now.toLocalDate().atTime(LocalTime.MAX);
                break;

            case "半年内":
                // 过去180天
                start = now.minusDays(179).toLocalDate().atStartOfDay();
                end = now.toLocalDate().atTime(LocalTime.MAX);
                break;

            case "一年内":
                // 过去365天
                start = now.minusDays(364).toLocalDate().atStartOfDay();
                end = now.toLocalDate().atTime(LocalTime.MAX);
                break;

            default:
                throw new IllegalArgumentException("不支持的时间范围: " + timeRange);
        }

        // 格式化为字符串（LocalTime.MAX 会被截断为 23:59:59）
        String startStr = start.format(formatter);
        String endStr = end.withNano(0).format(formatter); // 确保纳秒部分为0，避免格式异常

        return Arrays.asList(startStr, endStr);
    }

}
