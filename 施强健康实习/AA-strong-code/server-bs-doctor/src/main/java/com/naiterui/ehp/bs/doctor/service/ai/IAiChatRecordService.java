package com.naiterui.ehp.bs.doctor.service.ai;

import reactor.core.publisher.Flux;

/**
 * @ClassName AiCharRecordService
 * @Description
 * @Author xuchenkang
 * @Date 2025/6/24 14:06
 */
public interface IAiChatRecordService {

    Boolean getAiChatRecordOnOff(Long ucDoctorId);

    String proxyAiUrl();

    Flux<String> proxyAiStream(String body);
}
