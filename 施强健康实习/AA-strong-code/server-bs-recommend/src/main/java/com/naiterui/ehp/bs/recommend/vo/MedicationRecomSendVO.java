package com.naiterui.ehp.bs.recommend.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Auther: zhangzhenwu
 * @Date: 2021/09/18
 */
@Data
@ApiModel(value = "发送处方VO")
public class MedicationRecomSendVO {

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    @ApiModelProperty(value = "患者ID")
    private Long patientId;

    @ApiModelProperty(value = "推荐ID")
    private Long recomId;

    @ApiModelProperty(value = "病历ID")
    private String recordId;

    @ApiModelProperty(value = "是否强制推荐")
    private boolean force;

    @ApiModelProperty(value = "预签名id")
    private String uniqueId;

    @ApiModelProperty(value = "环信群组ID")
    private String groupId;

    @ApiModelProperty(value = "问诊ID")
    private Long consultId;
}
