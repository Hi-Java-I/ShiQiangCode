package com.drstrong.health.datasync.constants.domain.model.supervision.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @author huangpeng
 * @description OnlineConsultationRequest
 * @since 2024/6/7
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("在线咨询请求对象")
public class OnlineConsultationRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("机构唯一号")
    private String organID;

    @ApiModelProperty("监管平台机构ID")
    private String unitID;

    @ApiModelProperty("机构名称")
    private String organName;

    @ApiModelProperty("咨询记录Id")
    private String bussID;

    @ApiModelProperty("咨询医(药、护)师所属 专业代码（诊疗科目代码）")
    private String subjectCode;

    @ApiModelProperty("咨询医(药、护)师所属 专业名称（诊疗科目名称）")
    private String subjectName;

    @ApiModelProperty("医(药、护)师身份证号")
    private String doctorCertID;

    @ApiModelProperty("患者证件")
    private String patientCertType;

    @ApiModelProperty("患者证件号")
    private String patientCertID;

    @ApiModelProperty("患者性别")
    private String sex;

    @ApiModelProperty("咨询类别")
    private String consultationType;

    @ApiModelProperty("咨询属性")
    private String onsultationAttribute;

    @ApiModelProperty("咨询是否回复")
    private String answerFlag;

    @ApiModelProperty("服务来源")
    private String platForm;

    @ApiModelProperty("上传时间")
    private Date updateTime;

    @ApiModelProperty("咨询开始时间")
    private Date applyDate;
}