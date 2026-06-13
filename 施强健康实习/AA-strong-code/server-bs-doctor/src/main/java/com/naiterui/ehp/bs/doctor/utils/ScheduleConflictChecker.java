package com.naiterui.ehp.bs.doctor.utils;

import com.drstrong.health.common.exception.BusinessException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class ScheduleConflictChecker {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 检查多个门诊排班是否有冲突
     * @param scheduleJsons 排班JSON字符串列表
     * @return 是否有冲突
     */
    public static boolean checkScheduleConflict(List<String> scheduleJsons) {
        // 解析JSON字符串为排班对象
        List<Map<String, int[]>> schedules = parseScheduleJsons(scheduleJsons);
        
        // 检查冲突
        return checkConflict(schedules);
    }

    /**
     * 解析JSON字符串为排班对象
     * @param scheduleJsons JSON字符串列表
     * @return 排班对象列表
     */
    private static List<Map<String, int[]>> parseScheduleJsons(List<String> scheduleJsons) {
        List<Map<String, int[]>> schedules = new ArrayList<>();
        
        for (int i = 0; i < scheduleJsons.size(); i++) {
            try {
                Map<String, int[]> schedule = objectMapper.readValue(
                    scheduleJsons.get(i),
                    new TypeReference<Map<String, int[]>>() {}
                );
                schedules.add(schedule);
            } catch (Exception e) {
                log.error("出诊时间格式不正确 解析第 {} 个排班失败: {}", i + 1, e.getMessage());
                throw new BusinessException("出诊时间格式不正确");
            }
        }
        
        return schedules;
    }

    /**
     * 检查排班冲突
     * @param schedules 排班列表
     * @return 是否有冲突
     */
    private static boolean checkConflict(List<Map<String, int[]>> schedules) {
        // 初始化冲突列表
        List<String> conflicts = new ArrayList<>();
        
        // 创建时间槽统计表: Map<星期, Map<时间段, 排班次数>>
        Map<String, Map<Integer, Integer>> timeSlotCount = new HashMap<>();
        
        // 初始化时间槽统计表
        for (int day = 1; day <= 7; day++) {
            Map<Integer, Integer> periodCount = new HashMap<>();
            periodCount.put(0, 0); // 早上
            periodCount.put(1, 0); // 中午
            periodCount.put(2, 0); // 晚上
            timeSlotCount.put(String.valueOf(day), periodCount);
        }
        
        // 遍历所有排班
        for (int i = 0; i < schedules.size(); i++) {
            Map<String, int[]> schedule = schedules.get(i);
            
            // 遍历每一天
            for (Map.Entry<String, int[]> entry : schedule.entrySet()) {
                String day = entry.getKey();
                int[] periods = entry.getValue();
                
                // 遍历每个时间段
                for (int period = 0; period < periods.length; period++) {
                    if (periods[period] == 1) { // 如果有排班
                        // 更新统计
                        int count = timeSlotCount.get(day).get(period) + 1;
                        timeSlotCount.get(day).put(period, count);
                        
                        // 检查冲突
                        if (count > 1) {
                            String conflict = String.format("冲突: 第%d个排班表的周%s%s时间段",
                                i + 1, day, getPeriodName(period));
                            conflicts.add(conflict);
                        }
                    }
                }
            }
        }
        
        // 打印冲突信息
        if (!conflicts.isEmpty()) {
            // 一次性构建所有冲突信息
            StringBuilder conflictBuilder = new StringBuilder("发现排班冲突:\n");
            for (String conflict : conflicts) {
                conflictBuilder.append(conflict).append("\n");
            }

            // 一次性打印所有冲突
            log.error(conflictBuilder.toString());
            return true;
        }
        
        return false;
    }
    
    /**
     * 获取时间段名称
     * @param period 时间段索引 (0-早上, 1-中午, 2-晚上)
     * @return 时间段名称
     */
    private static String getPeriodName(int period) {
        switch (period) {
            case 0: return "早上";
            case 1: return "中午";
            case 2: return "晚上";
            default: return "未知";
        }
    }
    
    public static void main(String[] args) {
        // 测试用例1: 无冲突
        System.out.println("测试用例1: 无冲突");
        List<String> schedules1 = new ArrayList<>();
        schedules1.add("{\"1\":[1,0,0],\"2\":[0,1,0],\"3\":[0,0,1],\"4\":[1,0,0],\"5\":[0,1,0],\"6\":[0,0,1],\"7\":[0,0,0]}");
        schedules1.add("{\"1\":[0,1,0],\"2\":[0,0,1],\"3\":[1,0,0],\"4\":[0,1,0],\"5\":[0,0,1],\"6\":[1,0,0],\"7\":[0,0,0]}");
        boolean hasConflict1 = checkScheduleConflict(schedules1);
        System.out.println("是否有冲突: " + hasConflict1);
        System.out.println("-----------------------");
        
        // 测试用例2: 有冲突
        System.out.println("测试用例2: 有冲突");
        List<String> schedules2 = new ArrayList<>();
        schedules2.add("{\"1\":[1,0,0],\"2\":[1,1,0],\"3\":[1,1,0],\"4\":[1,1,0],\"5\":[1,1,0],\"6\":[1,1,0],\"7\":[1,0,0]}");
        schedules2.add("{\"1\":[1,0,0],\"2\":[1,1,0],\"3\":[1,1,0],\"4\":[1,1,0],\"5\":[1,1,0],\"6\":[1,1,0],\"7\":[1,0,0]}");
        boolean hasConflict2 = checkScheduleConflict(schedules2);
        System.out.println("是否有冲突: " + hasConflict2);
        System.out.println("-----------------------");
        
        // 测试用例3: 多个排班冲突
        System.out.println("测试用例3: 多个排班冲突");
        List<String> schedules3 = new ArrayList<>();
        schedules3.add("{\"1\":[1,0,0],\"2\":[0,1,0],\"3\":[0,0,0],\"4\":[0,0,0],\"5\":[0,0,0],\"6\":[0,0,0],\"7\":[0,0,0]}");
        schedules3.add("{\"1\":[1,0,0],\"2\":[0,0,1],\"3\":[0,0,0],\"4\":[0,0,0],\"5\":[0,0,0],\"6\":[0,0,0],\"7\":[0,0,0]}");
        schedules3.add("{\"1\":[0,1,0],\"2\":[0,1,0],\"3\":[0,0,0],\"4\":[0,0,0],\"5\":[0,0,0],\"6\":[0,0,0],\"7\":[0,0,0]}");
        boolean hasConflict3 = checkScheduleConflict(schedules3);
        System.out.println("是否有冲突: " + hasConflict3);
        System.out.println("-----------------------");
        
        // 测试用例4: 复杂冲突
        System.out.println("测试用例4: 复杂冲突");
        List<String> schedules4 = new ArrayList<>();
        schedules4.add("{\"1\":[1,1,1],\"2\":[0,0,0],\"3\":[0,0,0],\"4\":[0,0,0],\"5\":[0,0,0],\"6\":[0,0,0],\"7\":[0,0,0]}");
        schedules4.add("{\"1\":[1,0,0],\"2\":[1,0,0],\"3\":[1,0,0],\"4\":[1,0,0],\"5\":[1,0,0],\"6\":[1,0,0],\"7\":[1,0,0]}");
        schedules4.add("{\"1\":[0,1,0],\"2\":[0,1,0],\"3\":[0,1,0],\"4\":[0,1,0],\"5\":[0,1,0],\"6\":[0,1,0],\"7\":[0,1,0]}");
        boolean hasConflict4 = checkScheduleConflict(schedules4);
        System.out.println("是否有冲突: " + hasConflict4);
    }
}