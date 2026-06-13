package com.naiterui.ehp.bs.doctor.controller.ai;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bs.doctor.controller.LoginController;
import com.naiterui.ehp.bs.doctor.dto.activity.ActivityMindBodyDTO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.ai.IAiChatRecordService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import javax.annotation.Resource;
import java.util.Objects;

/**
 * @ClassName AiChatRecordController
 * @Description
 * @Author xuchenkang
 * @Date 2025/6/24 14:03
 */
@RestController
@RequestMapping("/ai")
public class AiChatRecordController {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoginController.class);

    @Resource
    private IAiChatRecordService aiChatRecordService;

    @GetMapping("getAiChatRecordOnOff")
    public CommonResponse<Boolean> getAiChatRecordOnOff() {
        Long ucDoctorId = UserUtil.getUserId();
        return CommonResponse.success(aiChatRecordService.getAiChatRecordOnOff(ucDoctorId));
    }

    @GetMapping("proxyAiUrl")
    public CommonResponse<String> proxyAiUrl() {
        return CommonResponse.success(aiChatRecordService.proxyAiUrl());
    }

    @PostMapping(value = "/proxyAiStream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> proxyAiStream(@RequestBody String body) {
        // body 是 JSON 字符串，前端需 URL 编码
        return aiChatRecordService.proxyAiStream(body);
    }
}
