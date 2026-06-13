package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author huangpeng
 * @description PatientGuideDelayCheckIMMqMsg
 * @since 2024/11/26
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PatientGuideDelayCheckIMMqMsg extends BaseMessage {

    @ApiModelProperty("患者导诊群ID")
    private String groupId;

    @ApiModelProperty("患者ucID")
    private Long patientUcId;
}
