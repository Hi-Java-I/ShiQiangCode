package com.drstrong.health.common.vo.prescription;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Pair;
import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.enums.RequireApplyProcessEnum;
import com.drstrong.health.common.utils.DateUtils;
import com.drstrong.health.common.vo.EffectiveRateVO;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.common.vo.recom.DiagnosisVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.google.common.collect.Sets;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * @author huangpeng
 * @description UnitePrescriptionDetailVO
 * @since 2024/8/26
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("联合处方详情")
public class UnitePrescriptionDetailVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("父处方笺ID(历史处方使用子处方ID)")
    private Long recommendId;

    @ApiModelProperty("父处方笺编号(历史处方使用子处方编号)")
    private String serialNumber;

    @ApiModelProperty(value = "再次申请续方按钮是否展示")
    private Integer showReapplyButton;

    @ApiModelProperty("处方类型(PrescriptionTypeEnum):0-父处方,1-西医处方,2-中医,3-健康辅助方")
    private Integer prescriptionType;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;

    @ApiModelProperty("患者ID")
    private Long patientId;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("患者性别:0-女,1-男")
    private Integer patientGender;

    @ApiModelProperty("患者年龄")
    private Integer patientAge;

    @ApiModelProperty("患者头像")
    private String headUrl;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("医生ucId")
    private Long ucDoctorId;

    @ApiModelProperty("科室id")
    private Integer departmentId;

    @ApiModelProperty("科室名称")
    private String departmentName;

    @ApiModelProperty("子处方详情信息(中西处方筏)")
    private List<PrescriptionDetailVO> prescriptionDetailVOList;

    @ApiModelProperty("子处方详情信息(健康辅助方筏)")
    private PrescriptionDetailVO healthPrescriptionDetailVO;

    @ApiModelProperty("西医诊断")
    private Set<DiagnosisVO> westernDiagnoses;

    @ApiModelProperty("中医证型")
    private Set<DiagnosisVO> chineseDiagnoses;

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

    @ApiModelProperty("是否已作废:0-未作废,1-已作废,2-部分作废")
    @Builder.Default
    private Integer invalid = 0;

    @ApiModelProperty("购买状态 0:未购 1:全部购买 2:已下单未支付")
    private Integer status;

    @ApiModelProperty("购物车ID")
    private List<Long> cartItemIdList;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("购买时间")
    private LocalDateTime buyTime;

    @ApiModelProperty("过期时间")
    private Date expireAt;

    @ApiModelProperty(value = "过期状态，0：未过期，1：已过期，2-部分过期")
    private Integer expireStatus;

    @ApiModelProperty(value = "是否申请购药 0-否 1-是")
    private Integer require;

    @ApiModelProperty(value = "求药按钮文案")
    private String requireButton;

    @ApiModelProperty(value = "续方失败原因")
    private String failReason;

    @ApiModelProperty(value = "求药按钮是否展示 0-不展示 1-展示")
    private Integer showRequireButton = 0;

    @ApiModelProperty(value = "续方申请状态：0：默认，1 :已续方，2：暂停用药， 3：失效")
    private Integer applyStatus;

    @ApiModelProperty("处方复诊信息")
    private RevisitInfoVO revisitInfoVO;

    @JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty("开方时间")
    private LocalDateTime createTime;

    @ApiModelProperty("审核状态，0:待审核,1:通过,2:不通过")
    private Integer auditStatus;

    @ApiModelProperty("【联合处方】备注，取任一子处方的")
    private String remark;

    @ApiModelProperty("【联合处方】主诉,取任一子处方的")
    private String mainComplaint;

    @ApiModelProperty("【联合处方】权益明细")
    private List<PackageServiceEquityInfoVO> equityInfoList;

    @ApiModelProperty("治疗方案总价(分)")
    @Builder.Default
    private BigDecimal treatmentPlanFee = BigDecimal.ZERO;

    @ApiModelProperty("有效率/治愈率")
    private EffectiveRateVO effectiveRateVO;

    @ApiModelProperty(value = "联合处方内部类型，1，治疗方案，2用药建议")
    private Integer unionPrescriptionInnerType;

    @ApiModelProperty("用药建议ID")
    private Long advanceMedicalRecordId;

    @ApiModelProperty("关联父编号")
    private String parentSn;

    @ApiModelProperty("用药建议是否被认领")
    private Integer abnormalClaim;

    @ApiModelProperty("按钮展示")
    private List<Integer> showButtons;

    @ApiModelProperty("续方申请时间")
    private Date requireApplyTime;

    @ApiModelProperty("续方流程状态 -1未提交申请 0提交申请 1医生开方 2购买处方 RequireApplyProcessEnum")
    private Integer requireApplyProcessStatus = -1;

    @ApiModelProperty("续方状态")
    private Integer applySubStatus;

    @ApiModelProperty("支付过期时间")
    private Date payExpireTime;

    @ApiModelProperty("09开头的虚拟父订单编号，用于支付")
    private String combineOrderSn;

    @ApiModelProperty("是否存在未支付处方")
    private Boolean hasUnPay = Boolean.FALSE;

    @ApiModelProperty("续方异常")
    private Boolean requireExceptionFlag = Boolean.FALSE;

    @ApiModelProperty("续方详情页loading展示")
    private Integer requireLoading = 0;

    @ApiModelProperty("续方时原联合处方sn")
    private String originInstanceSn;

    @ApiModelProperty("是否通过短信发送用药建议，0不是，1是")
    private Integer sendMessageFlag = 0;

    @ApiModelProperty("BD端用药建议展示文案")
    private String smartPrescriptionMsg;

    @ApiModelProperty("分享按钮 null不展示 0未分享 1已分享")
    private Integer showShareButton;

    @ApiModelProperty(value = "发起私聊按钮 null不展示 true可点击 false置灰")
    private Boolean showPrivateChatButton;

    @ApiModelProperty(value = "拨打电话按钮 null不展示 true可点击 false置灰")
    private Boolean showCallButton;

    @ApiModelProperty("用药建议分享号码")
    private String sharePhone;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("处方复诊详情")
    public static class RevisitInfoVO implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty("预约单id")
        private Long reserveId;

        @ApiModelProperty("复诊时间")
        private String revisitTime;

        @ApiModelProperty("复诊方式类型: 1-线上问诊 2-线下就诊")
        private Integer revisitType;

        @ApiModelProperty("预约单状态")
        private Integer reserveState;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("处方详情")
    public static class PrescriptionDetailVO implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty("处方ID")
        private Long recommendId;

        @ApiModelProperty("处方笺编号")
        private String serialNumber;

        @ApiModelProperty("处方类型:1-西医处方,2-中医,3-健康辅助方")
        private Integer prescriptionType;

        @ApiModelProperty("处方业务类型，目前仅有协定方需要区分，其余类型值为空  1-协定方")
        private Integer prescriptionBusinessType;

        @ApiModelProperty("0：未购，1：已全部购买，2：已下单（未回调），3：部分购买, 4:已取消")
        private Integer status;

        @ApiModelProperty("审核状态，0:待审核,1:通过,2:不通过")
        private Integer auditStatus;

        @ApiModelProperty("作废状态：0:正常 1:作废")
        private Integer invalid;

        @ApiModelProperty("作废时间")
        private Date invalidAt;

        @ApiModelProperty("过期时间")
        private Date expireAt;

        @ApiModelProperty(value = "过期状态，0：有效，1：失效")
        private Integer expireStatus;

        @ApiModelProperty(value = "订单创建时间")
        private Date createdAt;

        @ApiModelProperty(value = "医生 id")
        private Long doctorId;

        @ApiModelProperty(value = "患者id")
        private Long patientId;

        @ApiModelProperty(value = "uc 医生 id")
        private Long ucDoctorId;

        @ApiModelProperty(value = "uc 患者 id")
        private Long ucPatientId;

        @ApiModelProperty("处方商品明细")
        private List<MedicineDetailVO> medicineDetailVOList;

        @ApiModelProperty("【中药处方】剂型")
        private Integer dosageType;

        @ApiModelProperty("【中药处方】剂型名称")
        private String dosageTypeStr;

        @ApiModelProperty("【中药处方】备注")
        private String remark;

        @ApiModelProperty("【中药处方】药房备注")
        private String pharmacyRemark;

        @ApiModelProperty("【中药处方】用药周期")
        @Builder.Default
        private String medicalCycle = CharSequenceUtil.EMPTY;

        @ApiModelProperty("【中药处方】医嘱")
        private String advice;

        @ApiModelProperty("【中药处方】服用禁忌")
        private String taboo;

        @ApiModelProperty("用法用量")
        private String usageStr;

        @ApiModelProperty("【中药处方】主诉")
        private String mainComplaint;

        public Integer getExpireStatus() {
            if (Objects.isNull(expireAt)) {
                return 0;
            }
            return expireAt.before(new Date()) ? 1 : 0;
        }
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("处方商品详情")
    public static class MedicineDetailVO implements Serializable {

        private static final long serialVersionUID = 1L;

        @ApiModelProperty("skuId")
        private Long skuId;

        @ApiModelProperty("skuCode")
        private String skuCode;

        @ApiModelProperty("sku名称")
        private String skuName;

        @ApiModelProperty("数量(中药-克)")
        //private Integer quantity;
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

        @ApiModelProperty("是否库存不足")
        private Boolean insufficient;
    }

    @ApiModelProperty("作废状态,联合处方综合判断")
    public Integer getInvalid() {
        Set<Integer> allInvalidSet = Sets.newHashSetWithExpectedSize(4);
        if (Objects.nonNull(healthPrescriptionDetailVO)) {
            allInvalidSet.add(healthPrescriptionDetailVO.getInvalid());
        }
        if (CollectionUtil.isNotEmpty(prescriptionDetailVOList)) {
            prescriptionDetailVOList.forEach(detailVO -> allInvalidSet.add(detailVO.getInvalid()));
        }
        if (CollectionUtil.isEmpty(allInvalidSet)) {
            return null;
        } else {
            return allInvalidSet.size() == 1 ? allInvalidSet.iterator().next() : 2;
        }
    }

    @ApiModelProperty("过期状态,联合处方时综合判断")
    public Integer getExpireStatus() {
        Set<Integer> expireStatusSet = Sets.newHashSetWithExpectedSize(4);
        if (Objects.nonNull(healthPrescriptionDetailVO)) {
            expireStatusSet.add(healthPrescriptionDetailVO.getExpireStatus());
        }
        if (CollectionUtil.isNotEmpty(prescriptionDetailVOList)) {
            prescriptionDetailVOList.forEach(detailVO -> expireStatusSet.add(detailVO.getExpireStatus()));
        }
        if (CollectionUtil.isEmpty(expireStatusSet)) {
            return null;
        } else {
            return expireStatusSet.size() == 1 ? expireStatusSet.iterator().next() : 2;
        }
    }

    @ApiModelProperty("购买状态 0:未购 1:全部购买 2:已下单未支付，联合处方时综合判断")
    public Integer getStatus() {
        Set<Integer> statusSet = Sets.newHashSetWithExpectedSize(4);
        if (Objects.nonNull(healthPrescriptionDetailVO)) {
            statusSet.add(healthPrescriptionDetailVO.getStatus());
        }
        if (CollectionUtil.isNotEmpty(prescriptionDetailVOList)) {
            prescriptionDetailVOList.forEach(detailVO -> statusSet.add(detailVO.getStatus()));
        }
        if (CollectionUtil.isEmpty(statusSet)) {
            return null;
        }
        if (statusSet.contains(0)) {
            return 0;
        } else if (statusSet.contains(1)) {
            return 1;
        } else if (statusSet.contains(2)) {
            return 2;
        } else {
            return 0;
        }
    }

    @ApiModelProperty("处方的创建时间,无论是否联合处方,都取处方实例的创建时间")
    public LocalDateTime getCreateTime() {
        if (CollectionUtil.isNotEmpty(prescriptionDetailVOList)) {
            return DateUtils.dateToLocalDateTime(prescriptionDetailVOList.get(0).getCreatedAt());
        }
        if (Objects.nonNull(healthPrescriptionDetailVO)) {
            return DateUtils.dateToLocalDateTime(healthPrescriptionDetailVO.getCreatedAt());
        }
        return null;
    }

    @ApiModelProperty("获取医患id,无论是否联合处方,都取处方实例的医患id")
    @JsonIgnore
    public Pair<Long, Long> getDoctorIdAndPatientId() {
        if (CollectionUtil.isNotEmpty(prescriptionDetailVOList)) {
            PrescriptionDetailVO prescriptionDetailVO = prescriptionDetailVOList.get(0);
            return Pair.of(prescriptionDetailVO.getDoctorId(), prescriptionDetailVO.getPatientId());
        }
        if (Objects.nonNull(healthPrescriptionDetailVO)) {
            return Pair.of(healthPrescriptionDetailVO.getDoctorId(), healthPrescriptionDetailVO.getPatientId());
        }
        return null;
    }

    @ApiModelProperty("获取联合处方的审核状态，健康辅助方不进行任何判断")
    public Integer getAuditStatus() {
        // 如果联合处方中仅有一个健康辅助方，默认审核通过
        if (CollectionUtil.isEmpty(prescriptionDetailVOList) && Objects.nonNull(healthPrescriptionDetailVO)) {
            return 1;
        }
        if (CollectionUtil.isEmpty(prescriptionDetailVOList)) {
            return null;
        }
        boolean auditStatusFlag = prescriptionDetailVOList.stream().allMatch(prescriptionDetailVO -> Objects.equals(prescriptionDetailVO.getAuditStatus(), 1));
        return auditStatusFlag ? 1 : 0;
    }
}
