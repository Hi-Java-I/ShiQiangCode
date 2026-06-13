package com.naiterui.ehp.bs.doctor.service.ai.impl;

import com.naiterui.ehp.bs.doctor.service.ai.IAiChatRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import javax.annotation.Resource;
import java.time.Duration;
import java.util.List;
import java.util.Objects;

/**
 * @ClassName AiChatRecordServiceImpl
 * @Description
 * @Author xuchenkang
 * @Date 2025/6/24 14:08
 */
@Slf4j
@Service
public class AiChatRecordServiceImpl implements IAiChatRecordService {
    @Resource
    private RestTemplate restTemplate;

    @Resource
    private WebClient.Builder webClientBuilder;

    @Value("${ai.chat.record.on.off:true}")
    private Boolean aiOnOff;

    @Value("#{'${ai.chat.record.on.off.ucDoctorId.list:0}'.split(',')}")
    private List<Long> onOffUcDoctorIdList;

    @Value("${ai.chat.record.thirdParty.url:http://192.168.21.135:9621/api/v1/health/consultation-summary}")
    private String thirdPartyUrl;



    @Override
    public Boolean getAiChatRecordOnOff(Long ucDoctorId) {
        if (Boolean.FALSE.equals(aiOnOff)){
            return Boolean.FALSE;
        }
        if (onOffUcDoctorIdList.contains(ucDoctorId)){
            //特殊医生关闭AI逻辑
            log.info("特殊医生关闭AI逻辑：{} ucDoctorId:{}",onOffUcDoctorIdList,ucDoctorId);
            return Boolean.FALSE;
        }
        return Boolean.TRUE;
    }

    @Override
    public String proxyAiUrl() {
        return thirdPartyUrl;
    }

    @Override
    public Flux<String> proxyAiStream(String body) {
        try {
            log.info("开始代理 AI 流式请求");
            return webClientBuilder.build()
                    .post()
                    .uri(thirdPartyUrl)
                    .header("Content-Type", "application/json")
                    .accept(MediaType.TEXT_EVENT_STREAM)
                    .body(Mono.just(body), String.class)
                    .retrieve()
                    .bodyToFlux(String.class);
        }catch (Exception ex){
            log.error("调用AI流式接口失败", ex);
            return Flux.error(new RuntimeException("调用AI服务失败，请稍后再试"));
        }
    }
}
