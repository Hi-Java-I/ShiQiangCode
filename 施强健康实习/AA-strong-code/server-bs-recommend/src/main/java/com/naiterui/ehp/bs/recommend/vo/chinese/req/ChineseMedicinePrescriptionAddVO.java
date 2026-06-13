package com.naiterui.ehp.bs.recommend.vo.chinese.req;

import com.drstrong.health.common.request.AddPlanEndTimeForRecommendRequest;
import com.drstrong.health.common.vo.prescription.ChinesePrescriptionInfoVO;
import com.drstrong.health.common.vo.prescription.PackageServiceEquityInfoVO;
import com.drstrong.health.common.vo.prescription.PrescriptionVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.recommend.bo.CombinationPrescriptionBO;
import com.naiterui.ehp.bs.recommend.bo.RevisitRemindInfoBO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.MedicineDetail;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Summation;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Usage;
import com.naiterui.ehp.bs.recommend.vo.param.RecommendCureParamVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@ApiModel(value = "添加中医处方对象")
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChineseMedicinePrescriptionAddVO implements Serializable {

    private static final long serialVersionUID = 7192685410109396938L;

    @ApiModelProperty(value = "求药ID")
    private Long requireId;

    @ApiModelProperty(value = "医生ID")
    @NotNull(message = "医生ID不能为空")
    private Long doctorId;

    @ApiModelProperty(value = "处方命名")
    private String name;

    @ApiModelProperty(value = "诊断")
    @NotEmpty(message = "诊断不能为空")
    private List<Diagnosis> diagnoses;

    /**
     * 【协定方合规化需求】中医协定方可以开中西医诊断
     */
    @ApiModelProperty(value = "西医诊断")
    private List<Diagnosis> westernDiagnoses;

    @ApiModelProperty(value = "药品详情")
    //协定方药品内部处理
    //@NotEmpty(message = "药品详情不能为空")
    private List<MedicineDetail> medicineDetails;

    @ApiModelProperty(value = "小计")
    @NotNull(message = "小计不能为空")
    private Summation summation;

    @ApiModelProperty(value = "用法用量")
    @NotNull(message = "用法用量不能为空")
    private Usage usage;

    @ApiModelProperty(value = "服用禁忌")
    @NotBlank(message = "服用禁忌不能为空")
    private String taboo;

    @ApiModelProperty(value = "医嘱")
    private String advice;

    @ApiModelProperty(value = "复诊提醒")
    private Integer consultReminder;

    @ApiModelProperty(value = "患者ID", required = true)
    private Long patientId;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty(value = "患者姓名", required = true)
    private String patientName;

    @ApiModelProperty(value = "患者年龄", required = true)
    private Integer patientAge;

    @ApiModelProperty(value = "患者年龄单位[周、个月、岁]")
    private String patientAgeUnit;

    @ApiModelProperty(value = "患者性别", required = true)
    private Integer patientGender;

    @ApiModelProperty(value = "请求时间戳,用于避免重发", required = true)
    @NotNull(message = "请求时间戳不能为空")
    private Long timestamp;

    @ApiModelProperty(value = "续方来源")
    private Long originRecom;

    @ApiModelProperty(value = "处方来源：1推荐方 2常用方 3历史处方 4新建处方 5续方处方")
    private Integer recomSource;

    @ApiModelProperty(value = "处方ID")
    private Long prescriptionId;

    @ApiModelProperty(value = "是否预约挂号：1是，0否")
    private Integer isRegister;

    /**
     * 用户中心的医生用户id
     */
    @ApiModelProperty(value = "用户中心的医生用户id")
    private Long ucDoctorId;


    @ApiModelProperty(value = "用户中心的患者用户id")
    private Long ucPatientId;

    @ApiModelProperty(value = "症状描述")
    private String mainComplaint;

    @ApiModelProperty(value = "药房备注")
    private String pharmacyRemark;

    @ApiModelProperty(value = "医生用药声明")
    @Length(max = 50, message = "用药声明超过长度限制")
    private String useMedicineStatement;

    @ApiModelProperty(value = "1配方颗粒  2丸剂")
    private Integer dosageType;

    /**
     * 是否需要校验相反药材
     */
    private Boolean chineseMedicineConflictFlag;

    /**
     * 是否需要保存用药声明
     */
    private Boolean needSaveUseMedicineStatement;

    /**
     * 医生名称
     */
    private String doctorName;

    @ApiModelProperty(value = "处方名称")
    private String prescriptionName;

    @ApiModelProperty(value = "处方编号")
    private String prescriptionSn;

    @ApiModelProperty(value = "开方备注")
    private String remark;

    @ApiModelProperty(value = "处方业务类型 1:协定方 2:常用方 3:健康辅助方 4:推荐处方")
    private Integer prescriptionBusinessType;

    @ApiModelProperty(value = "开方数量")
    private Integer prescriptionNum;

    @ApiModelProperty(value = "处方信息")
    private PrescriptionVO prescriptionVO;

    @ApiModelProperty("问诊id")
    private Long consultId;

    @ApiModelProperty("处方扩展信息")
    private ChinesePrescriptionInfoVO chinesePrescriptionInfoVO;

    @ApiModelProperty("问诊诊费相关")
    private RecommendCureParamVO recommendCureParamVO;

    @ApiModelProperty("复诊提醒设置")
    private AddPlanEndTimeForRecommendRequest addPlanEndTimeForRecommendRequest;

    @ApiModelProperty("联合处方内部传参使用")
    private CombinationPrescriptionBO combinationPrescription;


    /**
     * 注：以下字段联合处方内部发送使用参数
     */
    @ApiModelProperty("组合发送")
    private Boolean combinationSend;
    @ApiModelProperty("组合发送")
    private Boolean externalCombinationSend;

    @ApiModelProperty(value = "复诊提醒基础信息")
    private RevisitRemindInfoBO revisitRemindInfo;

    @ApiModelProperty(value = "（医生修改后）复诊提醒基础信息")
    private RevisitRemindInfoBO newRevisitRemindInfo;

    @ApiModelProperty(value = "父实例编号")
    private String parentInstanceSn;

    @ApiModelProperty(value = "无需审核", hidden = true)
    private Boolean noNeedAudit;

    @ApiModelProperty(value = "续方父编号")
    private String requireParentSn;

    @ApiModelProperty(value = "服务包编码")
    private String servicePackageCode;

    @ApiModelProperty(value = "服务包费用")
    private BigDecimal servicePackageFee;

    @ApiModelProperty(value = "总新药费-校验提醒用")
    private BigDecimal drugFee;

    @ApiModelProperty(value = "最终服务包")
    private String finalServicePackageCode;

    @ApiModelProperty(value = "最终服务包费用")
    private BigDecimal finalServicePackageFee;

    @ApiModelProperty(value = "处方费用(元)")
    private BigDecimal prescriptionFee;

    @ApiModelProperty(value = "预病历Id")
    private Long advanceMedicalRecordId;

    @ApiModelProperty(value = "预病历类型")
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

    @ApiModelProperty(value = "当前登录用户角色")
    private Integer currentRoleId;

    @ApiModelProperty(value = "版本号兼容", hidden = true)
    private String version;

    @ApiModelProperty(value = "是否为自动续方")
    private Boolean autoRequire = Boolean.FALSE;

    @ApiModelProperty(value = "是否为系统自动处方")
    private Boolean systemAutoPrescription;
}
