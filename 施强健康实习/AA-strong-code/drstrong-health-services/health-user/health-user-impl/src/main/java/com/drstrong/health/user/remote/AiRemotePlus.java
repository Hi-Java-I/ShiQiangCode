package com.drstrong.health.user.remote;

import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.user.feign.AiFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.List;

/**
 * ai api 接口 plus
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 17:16 2025/3/19
 * @description ：ai api 接口 plus
 */
@Component
@Slf4j
public class AiRemotePlus {

    @Value("${activity.scale.ai.url:http://192.168.21.135:9002/api/v1/chat}")
    private String aiUrl;


    public String chat(String prompt, Boolean stream, String model,  List<String> files) {
        try {
            String chat = AiFeignClient.chat(aiUrl,prompt, stream, model, files);
            return chat;
        }catch (Exception e) {
            log.error("Ai接口调用异常", e);
            throw new BusinessException(ResultStatus.SERVICE_UNAVAILABLE);
        }
    }
}
