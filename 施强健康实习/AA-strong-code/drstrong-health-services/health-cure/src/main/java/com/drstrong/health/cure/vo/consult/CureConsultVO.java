package com.drstrong.health.cure.vo.consult;

import com.drstrong.health.common.annotation.Fen2Yuan;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.cure.vo.doctor.CureDoctorVO;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
@ApiModel
public class CureConsultVO {

    @ApiModelProperty("问诊id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long consultId;

    @ApiModelProperty("问诊类型：问诊类型：0图文问诊、1音视频问诊、2电话问诊")
    private Integer consultType;

    @ApiModelProperty("问诊类型：问诊类型：0图文问诊、1音视频问诊、2电话问诊")
    private String consultTypeString;

    @ApiModelProperty(value = "群组id")
    private String groupId;

    @ApiModelProperty("问诊状态：0待问诊（待支付）、1进行中、2问诊结束、3超时自动取消，4医生手动取消，5待接诊")
    private Integer consultStatus;

    @Fen2Yuan
    @ApiModelProperty(notes = "价格，单位元")
    private Integer price;

    @ApiModelProperty(notes = "是否免费,0免费 1收费")
    private Integer free;

    @ApiModelProperty("问诊创建时间")
    private Date consultCreateTime;

    @ApiModelProperty("医生")
    private CureDoctorVO doctor;


    @ApiModelProperty("问诊订单状态")
    private Integer consultOrderStatus;

    @ApiModelProperty("价格")
    private Integer priceV2;

    @ApiModelProperty("患者就诊人信息响应体")
    private PatientProfileCommonVO patientProfileCommonVO;
}
