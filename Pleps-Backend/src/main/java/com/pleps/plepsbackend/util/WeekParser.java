package com.pleps.plepsbackend.util;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 周次解析工具类
 * 支持解析高校课表中常见的周次格式
 * 
 * 支持格式：
 * - "1-16周" -> [1,2,3,...,16]
 * - "1-16周(单)" -> [1,3,5,...,15]
 * - "1-16周(双)" -> [2,4,6,...,16]
 * - "1,3,5,7周" -> [1,3,5,7]
 * - "1-8,10-16周" -> [1,2,...,8,10,11,...,16]
 * - "1-8周(单),10-16周" -> [1,3,5,7,10,11,...,16]
 */
public class WeekParser {

    // 匹配范围格式: 1-16周、1-16周(单)、1-16周(双)
    private static final Pattern RANGE_PATTERN = Pattern.compile("(\\d+)-(\\d+)周(?:\\((单|双)\\))?");
    
    // 匹配列表格式: 1,3,5,7周
    private static final Pattern LIST_PATTERN = Pattern.compile("([\\d,]+)周");

    /**
     * 解析周次字符串，返回周次列表
     * @param weekStr 周次字符串，如 "1-16周(双)"
     * @return 周次列表，如 [2,4,6,8,10,12,14,16]
     */
    public static List<Integer> parse(String weekStr) {
        List<Integer> weeks = new ArrayList<>();
        
        if (weekStr == null || weekStr.trim().isEmpty()) {
            return weeks;
        }

        // 去除空格
        weekStr = weekStr.replaceAll("\\s+", "");

        // 按逗号分割处理多个部分（如 "1-8周,10-16周"）
        String[] parts = weekStr.split(",(?=\\d)");
        
        for (String part : parts) {
            // 尝试匹配范围格式
            Matcher rangeMatcher = RANGE_PATTERN.matcher(part);
            if (rangeMatcher.find()) {
                int start = Integer.parseInt(rangeMatcher.group(1));
                int end = Integer.parseInt(rangeMatcher.group(2));
                String type = rangeMatcher.group(3); // 单/双/null
                
                for (int i = start; i <= end; i++) {
                    if (type == null) {
                        // 普通范围，全部添加
                        weeks.add(i);
                    } else if ("单".equals(type) && i % 2 == 1) {
                        // 单周
                        weeks.add(i);
                    } else if ("双".equals(type) && i % 2 == 0) {
                        // 双周
                        weeks.add(i);
                    }
                }
                continue;
            }
            
            // 尝试匹配列表格式
            Matcher listMatcher = LIST_PATTERN.matcher(part);
            if (listMatcher.find()) {
                String[] nums = listMatcher.group(1).split(",");
                for (String num : nums) {
                    if (!num.isEmpty()) {
                        weeks.add(Integer.parseInt(num));
                    }
                }
            }
        }
        
        // 去重并排序
        return weeks.stream().distinct().sorted().toList();
    }

    /**
     * 将周次列表转换为JSON字符串
     * @param weeks 周次列表
     * @return JSON字符串，如 "[1,2,3,4]"
     */
    public static String toJson(List<Integer> weeks) {
        if (weeks == null || weeks.isEmpty()) {
            return "[]";
        }
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < weeks.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(weeks.get(i));
        }
        sb.append("]");
        return sb.toString();
    }

    /**
     * 从JSON字符串解析周次列表
     * @param json JSON字符串，如 "[1,2,3,4]"
     * @return 周次列表
     */
    public static List<Integer> fromJson(String json) {
        List<Integer> weeks = new ArrayList<>();
        if (json == null || json.isEmpty()) {
            return weeks;
        }
        
        // 去除方括号和空格
        String content = json.replaceAll("[\\[\\]\\s]", "");
        if (content.isEmpty()) {
            return weeks;
        }
        
        String[] nums = content.split(",");
        for (String num : nums) {
            if (!num.isEmpty()) {
                weeks.add(Integer.parseInt(num.trim()));
            }
        }
        return weeks;
    }

    /**
     * 检查指定周是否在周次列表中
     * @param weeksJson 周次JSON字符串
     * @param week 要检查的周次
     * @return 是否包含
     */
    public static boolean containsWeek(String weeksJson, int week) {
        List<Integer> weeks = fromJson(weeksJson);
        return weeks.contains(week);
    }
}
