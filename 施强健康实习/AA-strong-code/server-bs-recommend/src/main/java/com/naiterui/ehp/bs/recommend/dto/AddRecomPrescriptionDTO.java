package com.naiterui.ehp.bs.recommend.dto;

import com.drstrong.health.common.request.AddPlanEndTimeForRecommendRequest;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bp.bo.emr.params.DrCaseParams;
import com.naiterui.ehp.bs.recommend.vo.DiagnosisRecomVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import com.naiterui.ehp.bs.recommend.vo.param.RecomItemParamVO;
import com.naiterui.ehp.bs.recommend.vo.param.RecommendCureParamVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Max;
import java.io.Serializable;
import java.util.List;


@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@ApiModel(value = "保存推荐处方DTO")
public class AddRecomPrescriptionDTO implements Serializable {

    private static final long serialVersionUID = 288756849279668002L;

    @ApiModelProperty(value = "求药ID", required = true)
    private Long requireId;


    @ApiModelProperty(value = "推荐类型(1:普通推荐,2:求药推荐)")
    private Integer type;

    /**
     * 患者ID
     */
    @ApiModelProperty(value = "患者ID", required = true)
    private Long patientId;

    /**
     * 患者姓名
     */
    @ApiModelProperty(value = "患者姓名", required = true)
    private String patientName;

    /**
     * 患者年龄
     */
    @ApiModelProperty(value = "患者年龄", required = true)
    private Integer patientAge;

    /**
     * 患者年龄单位
     */
    @ApiModelProperty(value = "患者年龄单位[周、个月、岁]")
    private String patientAgeUnit;

    /**
     * 患者性别
     */
    @ApiModelProperty(value = "患者性别", required = true)
    private Integer patientGender;

    /**
     * 时间戳 用于避免重发
     */
    @ApiModelProperty(value = "请求时间戳,用于避免重发", required = true)
    private Long timestamp;

    /**
     * 临床诊断字段：<code>diagnosis</code>
     */
    @ApiModelProperty(value = "诊断信息列表", required = true)
    private List<String> diagnosis;

    /**
     * 临床诊断字段：<code>diagnosis</code>
     */
    @ApiModelProperty(value = "诊断信息列表")
    private List<DiagnosisRecomVO> diagnosisInfoList;


    @ApiModelProperty(value = "中医诊断")
    private List<Diagnosis> diagnoses;

    /**
     * 推荐的药品明细
     */
    @ApiModelProperty(value = "药品列表", required = true)
    private List<RecomItemParamVO> items;

    /**
     * 推荐的药品明细
     */
    @ApiModelProperty(value = "病历对象")
    private DrCaseParams caseParams;

    /**
     * 病历数据收集状态：1：同意， 2：不同意，3：不提示，4：暂不同意
     */
    @ApiModelProperty(value = "病历数据收集状态  1：同意， 2：不同意，3：不提示，4：暂不同意")
    private Integer collectStatus;
    /**
     * 续方来源
     */
    @ApiModelProperty(value = "续方来源——【医生端V3.4.0-by gongbaoqiang】")
    private Long originRecom;

    @ApiModelProperty(value = "处方名称")
    private String recomName;

    @ApiModelProperty(value = "处方来源：1推荐方 2常用方 3历史处方 4新建处方 5续方处方")
    private Integer recomSource;

    @ApiModelProperty(value = "处方ID")
    private Long prescriptionId;


    /**
     * 用户中心的医生用户id
     */
    @ApiModelProperty(value = "用户中心的医生用户id")
    private Long ucDoctorId;

    /**
     * 用户中心的患者用户id
     */
    @ApiModelProperty(value = "用户中心的患者用户id")
    private Long ucPatientId;

    /**
     * 【2.2.1】处方新增主诉
     */
    @ApiModelProperty(value = "主诉")
    @Max(value = 20, message = "主诉不能超过20个字")
    private String mainComplaint;

    @ApiModelProperty(value = "是否预约挂号：1是，0否")
    private Integer isRegister;

    @ApiModelProperty("问诊id")
    private Long consultId;

    @ApiModelProperty(value = "开方备注")
    private String remark;

    @ApiModelProperty(value = "处方编号")
    private String prescriptionSn;

    @ApiModelProperty(value = "处方类型")
    private Integer prescriptionType;

    @ApiModelProperty(value = "处方业务类型")
    private Integer prescriptionBusinessType;

    @ApiModelProperty(value = "开方数量")
    private Integer prescriptionNum;

    @ApiModelProperty("问诊诊费相关")
    private RecommendCureParamVO recommendCureParamVO = new RecommendCureParamVO();

    @ApiModelProperty("复诊提醒设置")
    private AddPlanEndTimeForRecommendRequest addPlanEndTimeForRecommendRequest = new AddPlanEndTimeForRecommendRequest();
}
