package com.naiterui.ehp.bs.doctor.utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2025/8/1 11:03
 */
public class ConsultationTimeUtil {
        public static boolean hasTimeConflict(String jsonArrayString) {
            // 解析JSON字符串为对象列表
            List<Map<String, int[]>> schedules = parseJsonArray(jsonArrayString);

            // 如果对象数少于2个，不可能冲突
            if (schedules == null || schedules.size() < 2) {
                return false;
            }

            // 初始化7天×2个时间段的占用状态
            boolean[][] occupied = new boolean[7][2];

            // 遍历所有计划
            for (Map<String, int[]> schedule : schedules) {
                // 检查每一天
                for (int day = 1; day <= 7; day++) {
                    String dayKey = String.valueOf(day);

                    if (!schedule.containsKey(dayKey)) {
                        continue; // 跳过不存在键的情况
                    }

                    int[] timeSlots = schedule.get(dayKey);

                    // 检查上午时间段
                    if (timeSlots[0] == 1) {
                        if (occupied[day - 1][0]) {
                            return true; // 发现冲突立即返回
                        }
                        occupied[day - 1][0] = true;
                    }

                    // 检查下午时间段
                    if (timeSlots[1] == 1) {
                        if (occupied[day - 1][1]) {
                            return true; // 发现冲突立即返回
                        }
                        occupied[day - 1][1] = true;
                    }
                }
            }

            return false;
        }

        // 解析JSON数组字符串 - 重写版
        private static List<Map<String, int[]>> parseJsonArray(String json) {
            List<Map<String, int[]>> schedules = new ArrayList<>();

            // 移除所有空白字符
            String cleaned = json.replaceAll("\\s+", "");

            // 检查是否是数组格式
            if (!cleaned.startsWith("[") || !cleaned.endsWith("]")) {
                return schedules;
            }

            // 提取数组内容
            String content = cleaned.substring(1, cleaned.length() - 1);

            // 分割对象
            List<String> objects = new ArrayList<>();
            int braceCount = 0;
            StringBuilder currentObj = new StringBuilder();

            for (int i = 0; i < content.length(); i++) {
                char c = content.charAt(i);

                if (c == '{') {
                    braceCount++;
                } else if (c == '}') {
                    braceCount--;
                }

                currentObj.append(c);

                if (braceCount == 0 && currentObj.length() > 0) {
                    // 移除对象两端的引号
                    String objString = currentObj.toString();
                    if (objString.startsWith("{")) {
                        objString = objString.substring(1);
                    }
                    if (objString.endsWith("}")) {
                        objString = objString.substring(0, objString.length() - 1);
                    }

                    objects.add(objString);
                    currentObj = new StringBuilder();

                    // 跳过下一个逗号（如果存在）
                    if (i + 1 < content.length() && content.charAt(i + 1) == ',') {
                        i++;
                    }
                }
            }

            // 处理最后一个对象
            if (currentObj.length() > 0) {
                String objString = currentObj.toString();
                if (objString.startsWith("{")) {
                    objString = objString.substring(1);
                }
                if (objString.endsWith("}")) {
                    objString = objString.substring(0, objString.length() - 1);
                }
                objects.add(objString);
            }

            // 解析每个对象
            for (String obj : objects) {
                if (!obj.isEmpty()) {
                    Map<String, int[]> schedule = parseJsonObject(obj);
                    if (schedule != null && !schedule.isEmpty()) {
                        schedules.add(schedule);
                    }
                }
            }

            return schedules;
        }

        // 解析单个JSON对象 - 重写版
        private static Map<String, int[]> parseJsonObject(String json) {
            Map<String, int[]> schedule = new HashMap<>();

            // 分割键值对
            List<String> entries = new ArrayList<>();
            int bracketCount = 0;
            StringBuilder currentEntry = new StringBuilder();

            for (int i = 0; i < json.length(); i++) {
                char c = json.charAt(i);

                if (c == '[') {
                    bracketCount++;
                } else if (c == ']') {
                    bracketCount--;
                }

                if (c == ',' && bracketCount == 0) {
                    entries.add(currentEntry.toString());
                    currentEntry = new StringBuilder();
                } else {
                    currentEntry.append(c);
                }
            }

            // 添加最后一个条目
            if (currentEntry.length() > 0) {
                entries.add(currentEntry.toString());
            }

            // 解析每个条目
            for (String entry : entries) {
                String[] parts = entry.split(":", 2);
                if (parts.length != 2) continue;

                // 处理键
                String key = parts[0].replace("\"", "").trim();
                if (key.isEmpty() || !key.matches("[1-7]")) continue;

                // 处理值数组
                String valueStr = parts[1].trim();
                if (valueStr.startsWith("[") && valueStr.endsWith("]")) {
                    String numbers = valueStr.substring(1, valueStr.length() - 1);
                    String[] numStrs = numbers.split(",");
                    if (numStrs.length < 3) continue;

                    try {
                        int num1 = Integer.parseInt(numStrs[0].trim());
                        int num2 = Integer.parseInt(numStrs[1].trim());
                        int num3 = Integer.parseInt(numStrs[2].trim());

                        schedule.put(key, new int[]{num1, num2, num3});
                    } catch (NumberFormatException e) {
                        // 忽略解析错误
                    }
                }
            }

            return schedule;
        }

        // 测试代码
        public static void main(String[] args) {
            // 测试用例1: 无冲突
            String noConflict = "["
                    + "{\"1\":[1,0,0],\"2\":[0,1,0],\"3\":[0,0,0],\"4\":[0,0,0],\"5\":[0,0,0],\"6\":[0,0,0],\"7\":[0,0,0]},"
                    + "{\"1\":[0,1,0],\"2\":[1,0,0],\"3\":[0,0,0],\"4\":[0,0,0],\"5\":[0,0,0],\"6\":[0,0,0],\"7\":[0,0,0]}"
                    + "]";

            // 测试用例2: 有冲突 (周一上午冲突)
            String withConflict = "["
                    + "{\"1\":[1,0,0],\"2\":[0,1,0],\"3\":[0,0,0],\"4\":[0,0,0],\"5\":[0,1,0],\"6\":[0,0,0],\"7\":[0,0,0]},"
                    + "{\"1\":[1,1,0],\"2\":[1,0,0],\"3\":[0,0,0],\"4\":[0,0,0],\"5\":[0,1,0],\"6\":[0,0,0],\"7\":[0,0,0]}"
                    + "]";

            // 测试用例3: 有冲突 (周五下午冲突)
            String withConflict2 = "["
                    + "{\"1\":[0,0,0],\"2\":[0,0,0],\"3\":[0,0,0],\"4\":[0,0,0],\"5\":[0,1,0],\"6\":[0,0,0],\"7\":[0,0,0]},"
                    + "{\"1\":[0,0,0],\"2\":[0,0,0],\"3\":[0,0,0],\"4\":[0,0,0],\"5\":[0,1,0],\"6\":[0,0,0],\"7\":[0,0,0]}"
                    + "]";

            // 测试用例4: 单个对象
            String singleObject = "[{\"1\":[1,0,0],\"2\":[0,1,0]}]";

            // 测试用例5: 错误格式
            String invalidFormat = "invalid json format";

            // 测试用例6: 空输入
            String empty = "[]";

            System.out.println("无冲突测试: " + hasTimeConflict(noConflict));    // false
            System.out.println("有冲突测试(周一): " + hasTimeConflict(withConflict));   // true
            System.out.println("有冲突测试(周五): " + hasTimeConflict(withConflict2)); // true
            System.out.println("单个对象测试: " + hasTimeConflict(singleObject));     // false
            System.out.println("错误格式测试: " + hasTimeConflict(invalidFormat));     // false
            System.out.println("空输入测试: " + hasTimeConflict(empty));             // false
        }
    }