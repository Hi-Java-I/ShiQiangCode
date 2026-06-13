//package com.drstrong.health.cure.util;
//
//import cn.hutool.core.io.FileUtil;
//import cn.hutool.json.JSONObject;
//import cn.hutool.json.JSONUtil;
//
//import java.util.HashSet;
//import java.util.List;
//import java.util.Set;
//
//public class ExtractAckMessageIdsWithHutool {
//
//    public static void main(String[] args) {
//        String filePath = "F:\\study/huanxin.txt"; // 请替换为你的文件路径
//        Set<String> uniqueAckIds = extractAckMessageIdsOptimized(filePath);
//        // System.out.println("Unique ack_message_id values:");
//        // uniqueAckIds.forEach(System.out::println);
//    }
//
//    private static Set<String> extractAckMessageIdsOptimized(String filePath) {
//        Set<String> ackIds = new HashSet<>();
//        String regex = "(?<=\"ack_message_id\":\")\\d+(?=\",)";
//
//        int count = 0;
//        List<String> lines = FileUtil.readLines(filePath, "UTF-8"); // 使用Hutool按行读取文件
//        for (String line : lines) {
//            if (line.contains("send发送同步消息")) {
//                // count++;
//                int indexBegin = line.lastIndexOf("content='") + 9;
//                int indexEnd = line.length() - 2;
//                String substring = line.substring(indexBegin, indexEnd);
//                // System.out.println(substring);
//                JSONObject jsonObject = JSONUtil.parseObj(substring);
//                String payload = jsonObject.get("payload").toString();
//                JSONObject payloadStr = JSONUtil.parseObj(payload);
//                if (payloadStr.get("ack_message_id").toString().length() != 19) {
//                    //count++;
//                     //System.out.println(substring);
//                    // System.out.println(jsonObject.get("ack_message_id"));
//                } else {
//                     count++;
//                     System.out.println(substring);
//                }
//            }
//        }
//        System.out.println(count);
//        return ackIds;
//    }
//}