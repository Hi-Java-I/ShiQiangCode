package com.drstrong.health.common.vo.recom;

import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.enums.RequireReminderEnum;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Set;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MergeRecomListResultVO {

    @ApiModelProperty(value = "联合处方标识，parentSn不为空时为true")
    private Boolean hasParentInstanceSn;

    @ApiModelProperty(value = "申请记录按钮是否展示")
    private Boolean whetherShow;

    @ApiModelProperty(value = "联合处方编号")
    private String parentSn;

    @ApiModelProperty(value = "联合时才有该值,所有的子处方编码")
    private Set<String> instanceSnList;

    @ApiModelProperty(value = "联合处方内部类型，1，治疗方案，2用药建议")
    private Integer unionPrescriptionInnerType;

    @ApiModelProperty("审核状态，0:待审核,1:通过,2:不通过")
    private Integer auditStatus;

    @ApiModelProperty(value = "处方id")
    private Long id;

    @ApiModelProperty("患者ucId")
    private Long ucPatientId;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;
    /**
     *  就诊人详情
     */
    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;

    @ApiModelProperty(value = "处方编号 ")
    private String serialNumber;

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @ApiModelProperty(value = "医生姓名 ")
    private String doctorName;

    @ApiModelProperty(value = "患者id")
    private Long patientId;

    @ApiModelProperty(value = "患者姓名 ")
    private String patientName;

    @ApiModelProperty(value = "患者年龄")
    private Integer patientAge;

    @ApiModelProperty(value = "患者性别")
    private Integer patientGender;

    @ApiModelProperty(value = "患者头像")
    private String patientHeadUrl;

    @ApiModelProperty(value = "是否购药，0：未购，1：已全部购买，2：待支付，3：部分购买, 4:已取消 ")
    private Integer status;

    @ApiModelProperty(value = "创建时间")
    private Date createdAt;

    @ApiModelProperty(value = "过期时间")
    private Date expireAt;

    @ApiModelProperty(value = "诊断 ")
    private String diagnosis;

    @ApiModelProperty(value = "用法用量")
    private String usageDosage;

    @ApiModelProperty(value = "处方类型：1 西药处方 2 中药处方 ")
    private Integer recomType;
    @ApiModelProperty(value = "贴数 ")
    private Integer postsNum;

    @ApiModelProperty(value = "西药 名称")
    private String drug;

    @ApiModelProperty(value = "中药 数量")
    private Integer medicinalNum;

    @ApiModelProperty(value = "中药开方总金额 单位：分")
    private Integer prescriptionAmount;

    @ApiModelProperty(value = "中药小计")
    private String summation;

    @ApiModelProperty(value = "中药 价格")
    private BigDecimal prices;

    @ApiModelProperty(value = "中药开方总金额 F2Y")
    private BigDecimal prescriptionAmountF2Y;

    @ApiModelProperty(value = "是否过期(0，否；1，是)")
    private Integer expire;

    @ApiModelProperty(value = "处方名称")
    private String recomName;

    @ApiModelProperty(value = "处方来源：1推荐方 2常用方 3历史处方 4新建处方 5续方处方")
    private Integer recomSource;

    @ApiModelProperty(value = "是否已申请求药(0，否；1，是)")
    private Integer require;

    @ApiModelProperty(value = "续方申请时间")
    private Date medicationRequireCreateAt;

    @ApiModelProperty(value = "求药按钮文案")
    private String requireButton;

    @ApiModelProperty(value = "续方失败原因")
    private String failReason;

    @ApiModelProperty(value = "求药申请状态状态：0-已申请， 1-已续方 2-已暂停用药")
    private Integer applyStatus;

    @ApiModelProperty("求药按钮是否展示 0-不展示 1-展示")
    private Integer showRequireButton = 0;

    @ApiModelProperty(value = "作废状态：0正常， 1已作废")
    private Integer invalid;

    @ApiModelProperty(value = "1-海南 2-桐庐")
    private Long agencyId;

    @ApiModelProperty(value = "所属互联网医院名称")
    private String agencyName;

    @ApiModelProperty(value = "临观活动名称")
    private String activityTemplateName;

    @ApiModelProperty(value = "随访计划id")
    private Long daPlanId;

    @ApiModelProperty(value = "随访计划ids")
    private List<Long> followupPlanIds;

    @ApiModelProperty(value = "判定状态：-1 不展示 0-未判定 2-治愈 3-失访 4-无效 5-有效")
    private Integer effectivenessResult;

    @ApiModelProperty(value = "判定时间：取判定时间，如果有修改取修改时间")
    private Date determineTime;

    @ApiModelProperty(value = "判定人-健管姓名")
    private String determineName;

    private Integer instanceBusinessType;

    private String prescriptionSn;

    @ApiModelProperty(value = "处方名")
    private String prescriptionName;

    @ApiModelProperty(value = "中医证型")
    private List<String> chineseDiagnosis;

    @ApiModelProperty(value = "西医诊断")
    private List<String> westernDiagnosis;

    @ApiModelProperty(value = "用药计划id，与新疗效跟踪关联")
    private Long medicationScheduleId;

    @ApiModelProperty(value = "是否新疗效跟踪")
    private Boolean ifNew;

    @ApiModelProperty(value = "处方的药品名称，西药取sku名称，中药不在里面，协定方取协定方名称")
    private Set<String> skuNameList;

    @ApiModelProperty(value = "关联业务类型:1-协定方,4-推荐处方,5-健康用品,6-套餐,7-单药品")
    private Set<Integer> policyBusinessCodeList;

    @ApiModelProperty(value = "再次申请续方按钮是否展示")
    private Integer showReapplyButton;
    public Boolean getHasParentInstanceSn() {
        return StrUtil.isNotBlank(parentSn);
    }

    @ApiModelProperty("按钮展示")
    private List<Integer> showButtons;

    @ApiModelProperty("提醒文案code RequireReminderEnum")
    private Integer reminderCode;

    @ApiModelProperty("提醒文案 RequireReminderEnum")
    private String reminderMsg;

    @ApiModelProperty("是否是治疗方案(部分历史数据可能为单处方),true表示当前续方的是治疗方案,反之单个中西处方;")
    private Boolean parentInstanceFlag;

    @ApiModelProperty("是否是原治疗方案")
    private Boolean originalPrescriptionFlag = true;

    @ApiModelProperty("治疗方案是否仅健康辅助方")
    private Boolean singleHealthPrescriptionFlag;

    @ApiModelProperty("续方状态")
    private Integer applySubStatus;

    @ApiModelProperty("支付过期时间")
    private Date payExpireTime;

    @ApiModelProperty("用药周期结束时间")
    private Date medicationEndTime;

    @ApiModelProperty("09开头的虚拟父订单编号，用于支付")
    private String combineOrderSn;

    @ApiModelProperty("续方时原联合处方sn")
    private String originInstanceSn;

    @ApiModelProperty("续方id")
    private Long requireId;

    @ApiModelProperty("是否存在未支付处方")
    private Boolean hasUnPay = Boolean.FALSE;

    @ApiModelProperty("续方提醒列表数据标识")
    private Integer requireReminderListFlag;

    @ApiModelProperty("处方发送状态")
    private Integer sendState;

    public void setReminderCode(Integer reminderCode) {
        this.reminderCode = reminderCode;
        this.reminderMsg = RequireReminderEnum.getMessageByCode(reminderCode);
    }
}
