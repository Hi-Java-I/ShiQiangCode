package com.drstrong.health.assistant.model.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author huangpeng
 * @description MedicalGuideCommunicationReq
 * @since 2024/11/27
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("导诊群患者沟通请求对象")
public class MedicalGuideCommunicationReq implements Serializable {

    @ApiModelProperty("患者发送的消息文本")
    private String msg;
}
