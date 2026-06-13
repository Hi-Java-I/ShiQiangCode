//package com.naiterui.ehp.bs.recommend.handler;
//
//import com.baomidou.mybatisplus.extension.handlers.AbstractJsonTypeHandler;
//import com.fasterxml.jackson.core.type.TypeReference;
//import com.fasterxml.jackson.databind.ObjectMapper;
//
//import java.util.List;
//
//public class CustomJsonTypeHandler extends AbstractJsonTypeHandler<List<Long>> {
//    private static final ObjectMapper objectMapper = new ObjectMapper();
//
//    @Override
//    protected List<Long> parse(String json) {
//        try {
//            return objectMapper.readValue(json, new TypeReference<List<Long>>() {});
//        } catch (Exception e) {
//            throw new RuntimeException("Failed to parse JSON to List<Long>", e);
//        }
//    }
//
//    @Override
//    protected String toJson(List<Long> obj) {
//        try {
//            return objectMapper.writeValueAsString(obj);
//        } catch (Exception e) {
//            throw new RuntimeException("Failed to convert List<Long> to JSON", e);
//        }
//    }
//}