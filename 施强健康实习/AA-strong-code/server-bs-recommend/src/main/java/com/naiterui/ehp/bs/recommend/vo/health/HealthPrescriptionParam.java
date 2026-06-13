package com.naiterui.ehp.bs.recommend.vo.health;

import java.math.BigDecimal;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.recommend.vo.param.RecommendCureParamVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@ApiModel(value = "创建健康辅助方参数对象")
public class HealthPrescriptionParam {

    @ApiModelProperty(value = "医生ID", required = true)
    private Long doctorId;

    @ApiModelProperty(value = "ucDoctorId")
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者ID", required = true)
    private Long patientId;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @ApiModelProperty(value = "患者年龄")
    private Integer patientAge;

    @ApiModelProperty(value = "患者年龄单位")
    private String patientAgeUnit;

    @ApiModelProperty(value = "患者性别 0:女,1:男")
    private Integer patientGender;

    @ApiModelProperty(value = "辅助方名称")
    private String recomName;

    @ApiModelProperty(value = "药品列表", required = true)
    private List<SkuInfo> items;

    @ApiModelProperty(value = "问诊会话id", required = true)
    private Long sessionId;

//    @ApiModelProperty(value = "环信群组ID")
//    private String groupId;

    @ApiModelProperty(value = "是否联合处方开方，是则不发IM", hidden = true)
    private Boolean isUnion;

    @ApiModelProperty(value = "父实例编号", hidden = true)
    private String parentSn;

    @ApiModelProperty("问诊诊费相关")
    private RecommendCureParamVO recommendCureParamVO;

    @ApiModelProperty(value = "总新药费-价格校验提醒用")
    private BigDecimal drugFee;

    @ApiModelProperty(value = "服务包编码")
    private String servicePackageCode;

    @ApiModelProperty(value = "服务包费用")
    private BigDecimal servicePackageFee;

    @ApiModelProperty(value = "计算价格联合处方编号", hidden = true)
    private String parentPreSn;

    @ApiModelProperty(value = "健康辅助方编号", hidden = true)
    private List<String> serialNumbers;

    @ApiModelProperty(value = "健康辅助方开具入口,1单独，2联合", hidden = true)
    private Integer healthPreEntrance;


    @ApiModelProperty(value = "预病历Id")
    private Long advanceMedicalRecordId;

    @ApiModelProperty(value = "是否存在患者账号", hidden = true)
    private Boolean patientAccountExists;

    @ApiModelProperty(value = "是否为自动续方")
    private Boolean autoRequire = Boolean.FALSE;

}
