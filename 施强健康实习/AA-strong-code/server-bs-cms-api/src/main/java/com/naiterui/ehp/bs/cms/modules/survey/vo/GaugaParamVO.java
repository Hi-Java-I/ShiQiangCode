package com.naiterui.ehp.bs.cms.modules.survey.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 随访量表实际推送数据
 */
@Data
public class GaugaParamVO implements Serializable {
    private static final long serialVersionUID = -6012191842571L;

    @ApiModelProperty(value = "患者ID")
    private Long patientId;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @ApiModelProperty(value = "处方Id")
    private Long recomId;

    @ApiModelProperty(value = "处方类型 0线上 1线下")
    private Integer onLine;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "互联网医院Id")
    private Integer agencyId;

    @ApiModelProperty(value = "随访量表ID")
    private Long surveyId;

    @ApiModelProperty(value = "随访量表发送记录ID")
    private Long surveySendId;

    @ApiModelProperty(value = "推送状态：0:待推送，1:已推送，2:已提交，3:已指导")
    private Integer status;
    
}
