package com.drstrong.health.common.mq;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author liping
 * @since 2022/11/29
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CureReserveMqMsg extends BaseMessage {

    @ApiModelProperty("订单号")
    private String reserveSn;
    @ApiModelProperty("患者id")
    private Long patientId;
    @ApiModelProperty("患者ucid")
    private Long ucPatientId;
    @ApiModelProperty("患者姓名")
    private String patientName;
    @ApiModelProperty("医生id")
    private Long doctorId;
    @ApiModelProperty("医生ucid")
    private Long ucDoctorId;
    @ApiModelProperty("医生姓名")
    private String doctorName;
    @ApiModelProperty("bd用户中心id")
    private Long ucBdId;
    @ApiModelProperty("bd姓名")
    private String ucBdName;
    @ApiModelProperty("私聊群id")
    private String groupId;

    @Override
    public String getSerialNumber() {
        return this.reserveSn;
    }

}
