package com.drstrong.health.common.response.cure;


import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;


@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("电话咨询已确认")
public class ConsultReservationConfirmedResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("医生账户中心Id")
    private Long ucDoctorId;

    @ApiModelProperty("患者账户中心Id")
    private Long ucPatientId;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("患者Id")
    private Long patientId;

    @ApiModelProperty("关联问诊id")
    private String consultId;

    @ApiModelProperty("问诊状态")
    private Integer consultStatus;

    @ApiModelProperty("问诊类型")
    private Integer consultType;

    @ApiModelProperty("就诊人姓名")
    private String patientName;

    @ApiModelProperty("确认开始通话时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date confirmStartTime;

    @ApiModelProperty("确认结束通话时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date confirmEndTime;

    @ApiModelProperty("支付时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date payTime;

}
