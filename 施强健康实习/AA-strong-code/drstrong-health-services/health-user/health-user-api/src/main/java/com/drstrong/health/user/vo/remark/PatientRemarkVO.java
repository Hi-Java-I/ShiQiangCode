package com.drstrong.health.user.vo.remark;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author liping
 * @since 2022/8/9
 */
@Data
@ApiModel
public class PatientRemarkVO {

    @ApiModelProperty("备注内容")
    private String beRemarkContent;

    @ApiModelProperty("被备注人id")
    private Long beRemarkId;

    @ApiModelProperty("被备注内容类别：1-名称，2-其他")
    private Integer beRemarkType;

    @ApiModelProperty("被备注人用户中心id")
    private Long beRemarkUcUserId;

    @ApiModelProperty("扩展字段")
    private Long businessId;

    /**
     *  就诊人ID
     */
    @ApiModelProperty("就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("患者ucID")
    private Long ucPatientId;

    /**
     *  就诊人详情
     */
    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;


    @ApiModelProperty("备注人角色")
    private String remarkRole;

    @ApiModelProperty("备注人名称")
    private String remarkName;

    @ApiModelProperty("修改时间")
    private Date changedAt;

}
