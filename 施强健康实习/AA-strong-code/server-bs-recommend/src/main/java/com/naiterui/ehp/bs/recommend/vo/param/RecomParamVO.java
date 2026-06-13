package com.naiterui.ehp.bs.recommend.vo.param;

import com.drstrong.health.common.request.AddPlanEndTimeForRecommendRequest;
import com.drstrong.health.common.vo.prescription.PackageServiceEquityInfoVO;
import com.drstrong.health.eventtrace.model.event.content.PrescriptionActionEventContent;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bp.bo.emr.params.DrCaseParams;
import com.naiterui.ehp.bs.recommend.bo.CombinationPrescriptionBO;
import com.naiterui.ehp.bs.recommend.bo.RevisitRemindInfoBO;
import com.naiterui.ehp.bs.recommend.dto.prescription.UnionPrescriptionInfoDTO;
import com.naiterui.ehp.bs.recommend.vo.DiagnosisRecomVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import com.naiterui.ehp.bs.recommend.vo.health.SkuInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Max;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 调用推荐用药接口的参数对象
 *
 * @author guoyongxiang
 * @since 2.9.0
 */

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@ApiModel(value = "创建推荐单VO")
public class RecomParamVO implements Serializable {

    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -6060029749020523334L;

    @ApiModelProperty(value = "求药ID")
    private Long requireId;

    @ApiModelProperty(value = "续方父编号")
    private String parentInstanceSn;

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
    private List<Diagnosis> chineseDiagnosis;

    @ApiModelProperty(value = "西医诊断")
    private List<Diagnosis> westernDiagnosis;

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

    @ApiModelProperty(value = "处方开具入口：1推荐方 2常用方 3历史处方 4新建处方 5续方处方 6续方开方（医生）7续方开方（患者） 8协定方")
    private Integer recomSource;

    @ApiModelProperty(value = "处方ID")
    private Long prescriptionId;


    /**
     * 用户中心的医生用户id
     */
    @ApiModelProperty(value = "用户中心的医生用户id")
    private Long ucDoctorId;

    @ApiModelProperty(value = "用医生用户id")
    private Long doctorId;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    /**
     * 用户中心的患者用户id
     */
    @ApiModelProperty(value = "用户中心的患者用户id")
    private Long ucPatientId;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;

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

    //服用禁忌、医嘱 两个字段合并为嘱托
    @ApiModelProperty(value = "服用禁忌")
    private String taboo;

    @ApiModelProperty(value = "医嘱")
    private String advice;

    @ApiModelProperty(value = "处方模板Id")
    @Deprecated
    private Long prescriptionTemplateId;

    @ApiModelProperty(value = "联合处方内部BO")
    private CombinationPrescriptionBO combinationPrescription;

    @ApiModelProperty("问诊诊费相关")// TODO 不在这里设置默认值
    private RecommendCureParamVO recommendCureParamVO;

    @ApiModelProperty("复诊提醒设置")// TODO 不在这里设置默认值
    private AddPlanEndTimeForRecommendRequest addPlanEndTimeForRecommendRequest;

    @ApiModelProperty(value = "复诊提醒基础信息")
    private RevisitRemindInfoBO revisitRemindInfo;

    @ApiModelProperty(value = "（医生修改后）复诊提醒基础信息")
    private RevisitRemindInfoBO newRevisitRemindInfo;

    //===================================================联合处方====================================================//

    @ApiModelProperty(value = "健康用品列表")
    private List<SkuInfo> healthProducts;

    @ApiModelProperty(value = "协定方")
    private List<UnionPrescriptionInfoDTO> agreementPres;

    @ApiModelProperty(value = "推荐处方")
    private List<UnionPrescriptionInfoDTO> recommendPres;

    @ApiModelProperty(value = "西药")
    private List<RecomItemParamVO> westernMedicines;

    @ApiModelProperty(value = "推荐方模板编号列表")
    private List<String> recomTemplateSnList;

    @ApiModelProperty(value = "总新药费-校验提醒用")
    private BigDecimal drugFee;

    @ApiModelProperty(value = "服务包编码")
    private String servicePackageCode;

    @ApiModelProperty(value = "服务包费用")
    private BigDecimal servicePackageFee;

    @ApiModelProperty(value = "是否拆方")
    private Boolean unpackPrescription;

    @ApiModelProperty(value = "拆方父编号")
    private String unpackPrescriptionParenSn;

    @ApiModelProperty(value = "预病历Id")
    private Long advanceMedicalRecordId;

    @ApiModelProperty(value = "预病历类型，类型1：西药联合，2：配方颗粒，3：用药建议，4：量表测评预病历")
    private Integer advanceMedicalRecordType;

    @ApiModelProperty(value = "是否存在患者账号", hidden = true)
    private Boolean patientAccountExists;

    @ApiModelProperty(value = "新药费(元)" , hidden = true)
    private BigDecimal medicineFee = BigDecimal.ZERO;

    /**
     * postServiceFee = policyFee + serviceRoundOffFee + doctorSelfSetFee
     */
    @ApiModelProperty(value = "诊后病程服务费(元)", hidden = true)
    private BigDecimal postServiceFee = BigDecimal.ZERO;

    /**
     * postServiceFee = policyFee + serviceRoundOffFee + doctorSelfSetFee - policyPreferentialFee
     */
    @ApiModelProperty(value = "诊后病程服务费(优惠后的)(元)", hidden = true)
    private BigDecimal preferentialPostServiceFee = BigDecimal.ZERO;

    @ApiModelProperty(value = "政策费用(元)", hidden = true)
    private BigDecimal policyFee = BigDecimal.ZERO;

    @ApiModelProperty(value = "服务取整费用(元)", hidden = true)
    private BigDecimal serviceRoundOffFee = BigDecimal.ZERO;

    @ApiModelProperty(value = "政策优惠费用(元)")
    private BigDecimal policyPreferentialFee = BigDecimal.ZERO;

    @ApiModelProperty(value = "医生自设费用(元)", hidden = true)
    private BigDecimal doctorSelfSetFee = BigDecimal.ZERO;

    @ApiModelProperty(value = "合计费用(元)", hidden = true)
    private BigDecimal summationAmount = BigDecimal.ZERO;

    @ApiModelProperty(value = "权益明细", hidden = true)
    private List<PackageServiceEquityInfoVO> equityInfoList;

    @ApiModelProperty(value = "医生开方埋点行为参数")
    private PrescriptionActionEventContent actionEventContent;

    @ApiModelProperty(value = "优惠前价格")
    private BigDecimal finalServicePackageFee = BigDecimal.ZERO;

    @ApiModelProperty(value = "当前登录用户角色")
    private Integer currentRoleId;

    @ApiModelProperty(value = "是否为自动续方")
    private Boolean autoRequire = Boolean.FALSE;

    @ApiModelProperty(value = "是否为系统自动处方")
    private Boolean systemAutoPrescription;
}
