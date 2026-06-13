package com.naiterui.ehp.bs.cms.modules.recommend.vo;

import com.drstrong.health.common.response.prescription.PrescriptionBusinessRelationResponse;
import com.drstrong.health.common.vo.AssociationDetailVo;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.naiterui.ehp.bp.bo.recommend.chinese.UsageBO;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.Diagnosis;
import com.naiterui.ehp.bs.cms.modules.recommend.vo.sub.MedicineVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@ApiModel(value = "推荐方列表VO")
@Data
public class PrescriptionRecomVO implements Serializable {

    private static final long serialVersionUID = -8261914621875910572L;
    @ApiModelProperty(value = "ID")
    private Long id;
    @ApiModelProperty(value = "处方种类：1 西药处方 2 中药处方")
    private Integer recomType;
    @ApiModelProperty(value = "互联网医院/使用医院ID：0 桐庐与海南 1 海南 2桐庐 ")
    private Integer agencyId;
    @ApiModelProperty(value = "使用医院名称")
    private String agencyName;
    @ApiModelProperty(value = "互联网医院名称")
    private String newAgencyName;
    @ApiModelProperty(value = "诊断")
    private List<Diagnosis> diagnoses;

    @ApiModelProperty(value = "诊断")
    private List<DiagnosisRecomVO> diagnosisInfoList;
    @ApiModelProperty(value = "推荐处方名称")
    private String name;
    @ApiModelProperty(value = "药品")
    private List<MedicineVO> medicines;
    @ApiModelProperty(value = "中药用法用量")
    private String usageDosage;
    @ApiModelProperty(value = "西药用法用量")
    private List<String> usageDosageList;
    @ApiModelProperty(value = "中药用法用量")
    private UsageBO usage;
    @ApiModelProperty(value = "使用禁忌")
    private String prescriptionTaboo;
    @ApiModelProperty(value = "推荐理由")
    private String recomReason;
    @ApiModelProperty(value = "使用状态：0 使用 1 不使用")
    private Integer invalid;
    @ApiModelProperty(value = "有效状态：0 无效 1 有效")
    private Integer effective;
    @ApiModelProperty(value = "来源")
    private String source;
    @ApiModelProperty(value = "关联医生")
    private String doctor;
    @ApiModelProperty(value = "使用次数")
    private Integer frequency;
    @ApiModelProperty(value = "处方编号")
    private String prescriptionSn;

    @ApiModelProperty(value = "推荐处方的政策值")
    private BigDecimal policyValue;

    @ApiModelProperty(value = "来源备注")
    private String sourceRemark;
    @ApiModelProperty("有效率")
    private String validRate;
    @ApiModelProperty("治愈率")
    private String cureRate;
    @ApiModelProperty("协定方列表")
    private List<PrescriptionBusinessRelationResponse> prescriptionBusinessRelationResponses;
    @ApiModelProperty("是否使用过：1:使用过 0：未使用")
    private Integer used;
    @ApiModelProperty("关联处方明细")
    private AssociationDetailVo associationDetailVo;
    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty(value = "审核状态(0:待审核,1:通过,2:不通过)")
    private Integer auditStatus;

    @ApiModelProperty(value = "大区名")
    private String areaName;

    @ApiModelProperty(value = "部门名")
    private String deptName;

    @ApiModelProperty(value = "绑定BD erpId")
    private String erpId;

    @ApiModelProperty(value = "绑定BD")
    private String bdName;

    @ApiModelProperty(value = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date changedAt;

}
