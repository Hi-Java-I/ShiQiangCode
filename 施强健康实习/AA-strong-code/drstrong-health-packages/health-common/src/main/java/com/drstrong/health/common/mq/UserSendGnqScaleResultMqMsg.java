package com.drstrong.health.common.mq;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;

/**
 * @author xck
 * @date 2025/06/15 16:44
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserSendGnqScaleResultMqMsg extends BaseMessage {
    /**
     * 群聊类型
     */
    @ApiModelProperty(value = "群聊类型")
    private Integer groupType;

    /**
     * 患者id
     */
    @ApiModelProperty(value = "患者id")
    private Long ucPatientId;

    /**
     * 医生id
     */
    @ApiModelProperty(value = "医生id")
    private Long ucDoctorId;

    /**
     * 量表结果
     */
    @ApiModelProperty(value = "量表结果")
    private Long scaleRecordId;

    /**
     * 项目编码
     */
    @ApiModelProperty(value = "项目编码")
    private String projectCode;


    @Override
    public String getSerialNumber() {
        return String.valueOf(this.ucPatientId);
    }
}
