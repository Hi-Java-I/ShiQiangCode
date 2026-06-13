package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/7/8 16:40
 * @ClassName: BdPatientInfoMqMsg
 * @Description : 患者完善信息，同步BD端预病历处
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BdPatientInfoMqMsg extends BaseMessage {

    @ApiModelProperty("患者用户中心ID")
    private Long ucPatientId;

    @ApiModelProperty("患者名称")
    private String patientName;

    @ApiModelProperty("患者性别")
    private Integer patientGender;

    @ApiModelProperty("患者年龄")
    private Integer patientAge;
}
