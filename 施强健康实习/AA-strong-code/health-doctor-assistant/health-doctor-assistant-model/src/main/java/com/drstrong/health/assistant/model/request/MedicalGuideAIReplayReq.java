package com.drstrong.health.assistant.model.request;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description MedicalGuideAIReplayReq
 * @since 2024/11/27
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("导诊群AI回复请求对象")
public class MedicalGuideAIReplayReq implements Serializable {

    @Builder.Default
    private String m = "guide_info_extract";

    private MedicalGuideContent p;

    @Builder
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class MedicalGuideContent implements Serializable {

        private String conversation_id;

        private String content;

    }
}
