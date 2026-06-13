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
 * @description OnlineCureRequest
 * @since 2024/6/12
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("在线复诊请求对象")
public class OnlineCureRequest implements Serializable {
    private static final long serialVersionUID = 1242327982708091994L;

    @ApiModelProperty("机构唯一号")
    private String organID;

    @ApiModelProperty("监管平台机构ID")
    private String unitID;

    @ApiModelProperty("机构名称")
    private String organName;

    @ApiModelProperty("互联网医院复诊记录ID")
    private String bussID;

    @ApiModelProperty("复诊医师所属专业代码（诊疗科目代码）")
    private String subjectCode;

    @ApiModelProperty("复诊医师所属专业名称（诊疗科目名称）")
    private String subjectName;

    @ApiModelProperty("医师身份证号")
    private String doctorCertID;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("患者证件号")
    private String patientCertID;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("患者年龄")
    private int age;

    @ApiModelProperty("患者性别")
    private String sex;

    @ApiModelProperty("服务来源 01 入驻浙江省互联网医院平台 02 浙里护理平台 03 自建平台")
    private String platForm;

    @ApiModelProperty("本次复诊诊断 本次互联网问诊的诊断名称，如有多条，使用“|”进行分隔，未回复，无回复或者拒绝的记录填“无” ")
    private String thisDiagnosis;

    @ApiModelProperty("复诊是否回复(0 未回复 1 已回复)")
    private String answerFlag;

    @ApiModelProperty("上传时间")
    private Date updateTime;

    @ApiModelProperty("咨询开始时间")
    private Date applyDate;
}
