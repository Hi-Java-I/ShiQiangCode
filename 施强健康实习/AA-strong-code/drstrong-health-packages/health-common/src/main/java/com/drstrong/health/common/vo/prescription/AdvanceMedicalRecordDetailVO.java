package com.drstrong.health.common.vo.prescription;

import com.drstrong.health.common.vo.AdvanceConsultationSummaryVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.drstrong.health.common.vo.scale.ScaleCenterAdvanceConsultationSummaryVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * @author zzw
 * @description AdvanceMedicalRecordDetailVO
 * @since 2025/5/08
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("预病历详情")
public class AdvanceMedicalRecordDetailVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("预病历ID")
    private Long advanceMedicalRecordId;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("医生UC ID")
    private Long ucDoctorId;

    @ApiModelProperty("医患绑定,true绑定 false未绑定")
    private Boolean pdBinding;

    @ApiModelProperty("类型1：西药联合，2：配方颗粒")
    private Integer medicalRecordType;

    @ApiModelProperty("联合处方编号")
    private String parentInstanceSn;

    @ApiModelProperty("治疗方案小程序二维码")
    private String codeUrl;

    @ApiModelProperty("顶部确认文案")
    private String topConfirmDesc;

    @ApiModelProperty("患者ID")
    private Long patientId;

    @ApiModelProperty("患者UC_ID")
    private Long ucPatientId;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("患者性别:0-女,1-男")
    private Integer patientGender;

    @ApiModelProperty("患者年龄")
    private Integer patientAge;

    @ApiModelProperty("西医诊断")
    private List<DiagnosisVO> westernDiagnoses;

    @ApiModelProperty("中医证型")
    private List<DiagnosisVO> chineseDiagnoses;

    @ApiModelProperty("处方商品明细")
    private List<MedicineDetailVO> medicineDetailVOList;

    @ApiModelProperty("处方药品费用(元)")
    @Builder.Default
    private BigDecimal medicineAmount = BigDecimal.ZERO;

    @ApiModelProperty("诊疗服务费用(元)")
    @Builder.Default
    private BigDecimal cureServiceAmount = BigDecimal.ZERO;

    @ApiModelProperty("新药费(元)")
    @Builder.Default
    private BigDecimal medicineFee = BigDecimal.ZERO;

    /**
     * postServiceFee = policyFee + serviceRoundOffFee + doctorSelfSetFee
     */
    @ApiModelProperty("诊后病程服务费(元)")
    @Builder.Default
    private BigDecimal postServiceFee = BigDecimal.ZERO;

    /**
     * postServiceFee = policyFee + serviceRoundOffFee + doctorSelfSetFee - policyPreferentialFee
     */
    @ApiModelProperty("诊后病程服务费(优惠后的)(元)")
    @Builder.Default
    private BigDecimal preferentialPostServiceFee = BigDecimal.ZERO;

    @ApiModelProperty("政策费用(元)")
    @Builder.Default
    private BigDecimal policyFee = BigDecimal.ZERO;

    @ApiModelProperty("服务取整费用(元)")
    @Builder.Default
    private BigDecimal serviceRoundOffFee = BigDecimal.ZERO;

    @ApiModelProperty("政策优惠费用(元)")
    @Builder.Default
    private BigDecimal policyPreferentialFee = BigDecimal.ZERO;

    @ApiModelProperty("医生自设费用(元)")
    @Builder.Default
    private BigDecimal doctorSelfSetFee = BigDecimal.ZERO;

    @ApiModelProperty("合计费用(元)")
    @Builder.Default
    private BigDecimal summationAmount = BigDecimal.ZERO;

    @ApiModelProperty("处方复诊信息")
    private RevisitInfoVO revisitInfoVO;

    @ApiModelProperty("【联合处方】权益明细")
    private List<PackageServiceEquityInfoVO> equityInfoList;

    @ApiModelProperty("治疗方案总价(分)")
    @Builder.Default
    private BigDecimal treatmentPlanFee = BigDecimal.ZERO;

    @ApiModelProperty("预病历小结详情")
    private AdvanceConsultationSummaryVO advanceConsultationSummaryVO;

    @ApiModelProperty("量表测评预病历小结详情")
    private ScaleCenterAdvanceConsultationSummaryVO scaleCenterAdvanceConsultationSummaryVO;

    @ApiModelProperty("预病历状态，预病历状态 0：待确认 1：已确认 2:驳回 3:已失效")
    private Integer recordState;

    @ApiModelProperty(value = "开方备注")
    private String remark;

    @ApiModelProperty(value = "主诉")
    private String mainComplaint;

    @ApiModelProperty(value = "协定方药品json字符串")
    private String agreementPres;

    @ApiModelProperty(value = "健康药品json字符串")
    private String healthProducts;

    @ApiModelProperty(value = "推荐处方药品json字符串")
    private String recommendPres;

    @ApiModelProperty(value = "西药json字符串")
    private String westernMedicines;

    @ApiModelProperty(value = "中药材json字符串")
    private String chineseMedicines;

    @ApiModelProperty(value = "埋点参数")
    private String actionEventContent;

    @ApiModelProperty(value = "服用禁忌")
    private String taboo;

    @ApiModelProperty(value = "医嘱")
    private String advice;

    @ApiModelProperty(value = "用法用量")
    private String Usage;

    @ApiModelProperty(value = "三方群聊Id")
    private String groupId;

    @ApiModelProperty(value = "服务包编码")
    private String servicePackageCode;

    @ApiModelProperty(value = "最终服务包")
    private String finalServicePackageCode;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("处方复诊详情")
    public static class RevisitInfoVO implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty(value = "复诊提醒类型: 1-线上问诊 2-线下就诊")
        private Integer revisitType;

        @ApiModelProperty(value = "复诊日期")
        @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
        @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
        private Date reserveDate;

        @ApiModelProperty(value = "复诊提醒日期具体时间端: 1-上午 2-下午")
        private Integer reserveDateDetail;

        @ApiModelProperty(value = "是否无需复诊，默认false")
        private Boolean notNeedReserve = Boolean.FALSE;

        @ApiModelProperty(value = "时间格式xx月xx日 周x")
        private String reserveDateStr;
    }


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("预病历商品详情")
    public static class MedicineDetailVO implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty("skuId")
        private Long skuId;

        @ApiModelProperty("skuCode")
        private String skuCode;

        @ApiModelProperty("sku类型")
        private Integer skuType;

        @ApiModelProperty("sku名称")
        private String skuName;

        @ApiModelProperty("数量(中药-克)")
        private BigDecimal quantity;

        @ApiModelProperty("销售价格(元)")
        private BigDecimal salePrice;

        @ApiModelProperty("备注")
        private String backup;

        @ApiModelProperty("用药周期")
        private Double drugCycle;

        @ApiModelProperty("用药周期单位")
        private String drugCycleUnit;

        @ApiModelProperty("用法用量")
        private String usageStr;

        @ApiModelProperty("sku政策标签信息")
        private List<SkuLabelInfoVO> skuLabelInfoVOList;
    }



}
