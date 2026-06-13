package com.drstrong.health.common.mq;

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
 * @author liuqiuyi
 * @date 2025/11/19 10:34
 */
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("自动审核预病历消息")
public class AutoAdvanceMedicalRecordMqMsg extends BaseMessage {
    @ApiModelProperty("预病例记录ID")
    private Long advanceMedicalRecordId;

    @ApiModelProperty(value = "陪诊记录ID")
    private Long accompanyPatientsRecordId;
}
