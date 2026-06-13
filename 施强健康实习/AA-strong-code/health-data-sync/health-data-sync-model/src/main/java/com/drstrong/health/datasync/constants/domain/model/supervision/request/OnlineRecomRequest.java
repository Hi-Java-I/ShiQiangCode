package com.drstrong.health.datasync.constants.domain.model.supervision.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author huangpeng
 * @description OnlineRecomRequest
 * @since 2024/6/12
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("在线处方请求对象")
public class OnlineRecomRequest implements Serializable {
    private static final long serialVersionUID = -7440393880096986631L;

    @ApiModelProperty("机构唯一号")
    private String organID;

    @ApiModelProperty("监管平台机构ID")
    private String unitID;

    @ApiModelProperty("机构名称")
    private String organName;

    @ApiModelProperty("处方对应的复诊ID")
    private String bussID;

    @ApiModelProperty("上次就诊诊断名称")
    private String originalDiagnosis;

    @ApiModelProperty("复诊医师所属专业代码（诊疗科目代码）")
    private String subjectCode;

    @ApiModelProperty("医师身份证号")
    private String doctorCertID;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("审方医师身份证号")
    private String auditDoctorCertID;

    @ApiModelProperty("患者证件号")
    private String patientCertID;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("患者性别")
    private String sex;

    @ApiModelProperty("处方编号")
    private String recipeUniqueID;

    @ApiModelProperty("处方编号")
    private String recipeID;

    @ApiModelProperty("处方笺文件ID")
    private String recipeFileId;

    @ApiModelProperty("开方时间")
    private Date datein;

    @ApiModelProperty("服务来源")
    private String platForm;

    @ApiModelProperty("上传时间")
    private Date updateTime;

    @ApiModelProperty("处方明细")
    private List<RecomDetailInfo> orderList;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("在线处方明细请求对象")
    public static class RecomDetailInfo implements Serializable {

        private static final long serialVersionUID = 3676507290298660523L;

        @ApiModelProperty("药品名称")
        private String drname;

        @ApiModelProperty("药品代码")
        private String drcode;
    }

}
