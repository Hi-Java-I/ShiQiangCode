package com.drstrong.health.cure.vo.consult;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @since 2022/7/5
 */
@Data
public class CureConsultInfoVO {

    @ApiModelProperty("问诊状态：0待问诊（待支付）、1进行中、2问诊结束、3超时自动取消，4医生手动取消，5待接诊")
    private Integer consultStatus;

    @ApiModelProperty(value = "群组id")
    private String groupId;

    @ApiModelProperty("诊费，以分为单位")
    private Integer price;

    @ApiModelProperty(value = "问诊开始时间（时间戳）")
    private Long startDate;

    @ApiModelProperty(value = "问诊结束时间（时间戳）")
    private Long endDate;

    @ApiModelProperty(value = "医生用户中心id")
    private Long doctorId;

    @ApiModelProperty(value = "患者用户中心id")
    private Long patientId;

    @ApiModelProperty(value = "患者id")
    private Long oldPatientId;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @ApiModelProperty(value = "患者头像url")
    private String patientHeadUrl;

}
