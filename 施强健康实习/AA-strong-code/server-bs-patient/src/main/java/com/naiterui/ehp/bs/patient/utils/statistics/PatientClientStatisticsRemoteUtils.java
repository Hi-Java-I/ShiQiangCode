package com.naiterui.ehp.bs.patient.utils.statistics;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSON;
import com.naiterui.ehp.bs.patient.dto.statistics.PatientClientStatisticsRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * @author lx
 * @date 2022/11/5 11:07
 */
@Slf4j
@Service
public class PatientClientStatisticsRemoteUtils {

    @Value("${patient.client.statistics.recordUrl}")
    private String recordUrl;

    @Value("${spring.profiles.active}")
    private String env;

    public void record(PatientClientStatisticsRequest request){
        request.setEnv(env);
        String jsonString = JSON.toJSONString(request);

        log.info("远程调用华为云函数记录患者用户行为统计,param={}, url={}", request, recordUrl);
        HttpRequest postRequest = HttpRequest.post(recordUrl);
        postRequest.body(jsonString);
        HttpResponse httpResponse = postRequest.execute();
        log.info("远程调用华为云函数记录患者用户行为统计,result={}", httpResponse);

    }
}
