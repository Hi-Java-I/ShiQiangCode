package com.drstrong.health.common.request;

import com.drstrong.health.common.vo.recom.DiagnosisVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/6/25 17:46
 * @ClassName: QueryCombinationPrescriptionReq
 * @Description : 查询推荐方Req
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("查询推荐方Req")
public class QueryCombinationPrescriptionReq {

    @ApiModelProperty("医生用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("互联网医院ID，1海南，2桐庐")
    private Integer agencyId;

    @ApiModelProperty("诊断/证型IDList（推荐处方用）")
    private List<Long> diagnosisIdList;

    @ApiModelProperty("诊断/证型VOList（推荐方用）")
    private List<DiagnosisVO> diagnosisVOList;

    @ApiModelProperty("推荐方SN（1号方）")
    private List<String> prescriptionSnList;

    @ApiModelProperty("推荐方搜索Key")
    private String combinationPrescriptionNameKey;

    @ApiModelProperty("当前登录用户角色ID")
    private Integer currentRoleId;

    /**
     * 详情需要多查一些影响速率的参数，跟列表进行拆离
     */
    @ApiModelProperty("是否是查询详情")
    @Builder.Default
    private Boolean queryDetailFlag = Boolean.FALSE;

    @ApiModelProperty("患者用户中心ID")
    private Long ucPatientId;

    /**
     * 用于查询联合习惯用药推荐方（虚拟推荐方）详情
     */
    @ApiModelProperty("治疗方案父SN")
    private String parentInstanceSn;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;
}
