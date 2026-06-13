package com.drstrong.health.user.json;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * @author Mars
 * @description 测试json
 * @createDate 2021/9/9 7:59
 */
public class JsonTest {

    public static void main(String[] args) throws JsonProcessingException {
        ObjectMapper mapper = new ObjectMapper();
        JackSonVo jackSonVo = new JackSonVo(100, 100);
        String jsonString = mapper.writeValueAsString(jackSonVo);
        System.out.println("jsonString = " + jsonString);
    }
}
