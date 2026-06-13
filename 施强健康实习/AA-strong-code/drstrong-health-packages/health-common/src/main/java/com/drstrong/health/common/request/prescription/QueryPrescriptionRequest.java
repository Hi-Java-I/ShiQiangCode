package com.drstrong.health.common.request.prescription;

import com.drstrong.health.common.model.PageRequestDTO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 处方查询request
 *
 * @author zhangzhenwu
 * @since 2023-12-13
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class QueryPrescriptionRequest extends PageRequestDTO implements Serializable {

    private static final long serialVersionUID = -1810811025667086825L;

    @ApiModelProperty(value = "审核状态:0-待省总审核,1-待医生审核,3审核通过,2-审核不通过")
    private Integer auditStatus;

    /**
     * 处方id
     */
    @ApiModelProperty("处方id")
    private Long id;

    /**
     * 处方名称
     */
    @ApiModelProperty("处方名称")
    private String prescriptionName;

    /**
     * 处方编号
     */
    @ApiModelProperty("处方编号")
    private List<String> prescriptionSnList;


    /**
     *  就诊人ID
     */
    @ApiModelProperty("就诊人ID")
    private Long patientProfileId;


    /**
     * 处方编号
     */
    @ApiModelProperty("处方编号")
    private String prescriptionSn;

    /**
     * 方号
     */
    @ApiModelProperty("方号")
    private String prescriptionNumber;

    /**
     * 处方诊断
     */
    @ApiModelProperty("处方诊断")
    private List<PrescriptionDiagnosesRequest> diagnoses;

    /**
     * 处方类型 1:西医处方 2:中医处方 3:健康辅助方 4:推荐处方
     */
    @ApiModelProperty("处方类型 1:西医处方 2:中医处方 3:健康辅助方 4:推荐处方")
    private Integer prescriptionType;

    @ApiModelProperty("查询管辖内的数据(BD端协定方列表查询使用)")
    private Boolean queryWithinPermissions = Boolean.FALSE;

    /**
     * 处方业务类型 1:协定方 2:常用方 3:健康辅助方 4:推荐处方
     */
    @ApiModelProperty("处方业务类型 1:协定方 2:常用方 3:健康辅助方 4:推荐处方")
    private Integer prescriptionBusinessType;


    /**
     * 处方所属人类型 1:平台 2:医生 3:合作
     */
    @ApiModelProperty("处方来源类型 1:平台 2:医生 3:合作")
    private Integer sourceType;

    /**
     * 处方来源人uc_Id
     */
    @ApiModelProperty("处方来源人uc_Id")
    private Long sourceUcId;


    /**
     * 有效状态，0：无效，1：有效
     */
    @ApiModelProperty("有效状态，0：无效，1：有效")
    private Integer efficientStatus;


    /**
     * 互联网医院ID：0 桐庐与海南 1 海南 2桐庐
     */
    @ApiModelProperty("互联网医院ID：0 桐庐与海南 1 海南 2桐庐")
    private Integer agencyId;


    /**
     * 功效
     */
    @ApiModelProperty("功效")
    private String efficacy;


    /**
     * 使用状态：0 未使用 1 使用
     */
    @ApiModelProperty("使用状态：0 未使用 1 使用")
    private Integer useState;


    /**
     * 诊断名称
     */
    @ApiModelProperty("诊断名称")
    private String diagnosisName;

    /**
     * 医生端(药方名称、诊断、证型、功效搜索)组合查询
     */
    @ApiModelProperty("药方名称、诊断、证型、功效搜索")
    private String combinationContent;

    /**
     * 医生id
     */
    @ApiModelProperty("医生id")
    private Long doctorId;

    /**
     * 医生用户中心id
     */
    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;

    /**
     * 患者id
     */
    @ApiModelProperty("患者id")
    private Long patientId;

    /**
     * 患者用户中心id
     */
    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("中宝成品编码")
    private String zbProductCode;

    private List<Long> ucDoctorIdList;

    @ApiModelProperty("列表查询类型:1-无过滤条件,2-过滤掉非自研合作协定方")
    private Integer queryType = 1;

    @ApiModelProperty("关联联合用药 0否 1是")
    private Integer relationUnionDrug;
}