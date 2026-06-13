package com.drstrong.health.common.mq.patient;

import com.drstrong.health.common.mq.BaseMessage;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

/**
 * 更新患者基础信息的入参类
 *
 * @author liuqiuyi
 * @date 2025/8/17 21:43
 */
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("更新患者基础信息的入参类")
public class UpdatePatientBaseInfoMqMsg extends BaseMessage {
    private static final long serialVersionUID = 1L;

    private Long patientId;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;

    private Long ucPatientId;
    private String patientName;
    private Integer age;
    private String gender;

    @ApiModelProperty("业务id")
    private String businessId;
}
