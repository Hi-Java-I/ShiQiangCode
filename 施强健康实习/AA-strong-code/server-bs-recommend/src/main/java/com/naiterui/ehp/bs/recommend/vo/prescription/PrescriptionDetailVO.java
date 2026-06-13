package com.naiterui.ehp.bs.recommend.vo.prescription;

import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.postsale.old.domain.vo.OrderInfoVO;
import com.drstrong.health.postsale.old.domain.vo.PostSaleRelatedVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bs.recommend.json.DecimalConvert;
import com.naiterui.ehp.bs.recommend.vo.DiagnosisRecomVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.MedicineDetail;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Summation;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Usage;
import com.naiterui.ehp.bs.recommend.vo.diagnosis.DiagnosisVO;
import com.naiterui.ehp.bs.recommend.vo.prescription.activity.ActivityInfoVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 处方笺详情VO
 *
 * @version 2017年7月21日 by wangchuan
 * @Description
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@ApiModel(value = "PrescriptionDetailVO", description = "处方笺详情VO")
@Accessors(chain = true)
public class PrescriptionDetailVO {
    /**
     * 是否显示医生签章。0.不显示 1.显示
     */
    public static final Integer SHOW_SIGNATURE_FALSE = 0;
    /**
     * 是否显示医生签章。0.不显示 1.显示
     */
    public static final Integer SHOW_SIGNATURE_TRUE = 1;

    /**
     * 0:已取消  1 已作废 2 已失效 3 未购买 4 已购买
     */
    public static final Integer RECOMMEND_CANCELED = 0;
    public static final Integer RECOMMEND_INVALID = 1;
    public static final Integer RECOMMEND_EXPIRED = 2;
    public static final Integer RECOMMEND_UNPAID = 3;
    public static final Integer RECOMMEND_PAID = 4;


    /**
     * 处方笺抬头
     */
    @ApiModelProperty(value = "处方笺抬头")
    private String title;

    /**
     * 处方笺编号
     */
    @ApiModelProperty(value = "处方笺编号")
    private String serialNumber;

    /**
     * 推荐时间
     */
    @ApiModelProperty(value = "推荐时间")
    private Long recomTime;

    /**
     * 患者姓名
     */
    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    /**
     * 患者年龄
     */
    @ApiModelProperty(value = "患者年龄")
    private Integer patientAge;

    /**
     * 患者年龄单位
     */
    @ApiModelProperty(value = "患者年龄单位[周、个月、岁]")
    private String patientAgeUnit;

    /**
     * 患者性别：0.女 1.男
     */
    @ApiModelProperty(value = "患者性别：0.女 1.男")
    private Integer patientGender;

    /**
     * 诊断信息，多个诊断拼接
     */
    @ApiModelProperty(value = "诊断信息")
    private String diagnosis;

    /**
     * 推荐药品信息：<code>products</code>
     */
    @ApiModelProperty(value = "推荐药品信息")
    private List<PrescriptionItemVO> items;

    /**
     * 协定方药品信息
     */
    @ApiModelProperty(value = "协定方药品信息")
    private List<ChinesePrescriptionVO> ChinesePrescriptions;

    /**
     * 医生科室
     */
    @ApiModelProperty(value = "医生科室")
    private String departmentName;

    @ApiModelProperty(value = "医生ID")
    private Long doctorId;

    /**
     * 医生姓名
     */
    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    /**
     * 药师姓名
     */
    @ApiModelProperty(value = "药师姓名")
    private String pharmacistName;

    /**
     * 有效期描述
     */
    @ApiModelProperty(value = "有效期描述")
    private String expireDesc;

    /**
     * 慢性疾病提示
     */
    @ApiModelProperty(value = "慢性疾病提示")
    private String chronicDisease;

    /**
     * 医生审核时间
     */
    @ApiModelProperty(value = "医生审核时间")
    private Long doctorAuditTime;

    /**
     * 药师审核时间
     */
    @ApiModelProperty(value = "药师审核时间")
    private Long pharmacistAuditTime;

    /**
     * 是否显示医生签章。0.不显示 1.显示
     */
    @ApiModelProperty(value = "是否显示医生签章。0.不显示 1.显示")
    private Integer showDoctorSignature;

    /**
     * 是否显示药师签章。0.不显示 1.显示
     */
    @ApiModelProperty(value = "是否显示药师签章。0.不显示 1.显示")
    private Integer showPharmacistSignature;

    /**
     * 签章名
     */
    @ApiModelProperty(value = "签章名")
    private String signatureContent;

    /**
     * 是否已购买 ：0，否；1，是
     */
    // @JsonIgnore(true)
    @ApiModelProperty(value = "是否已购买 ：0，否；1，是[PT-2.14.0新增]")
    private Integer buy;
    /**
     * 是否已过有效期：0，否；1，是
     */
    // @JsonIgnore(true)
    @ApiModelProperty(value = "是否已过有效期：0，否；1，是[PT-2.14.0新增]")
    private Integer expire;

    /**
     * 是否可以购买：0，否；1，是
     */
    // @JsonIgnore(true)
    @ApiModelProperty(value = "是否可以购买：0，否；1，是[PT-2.14.0新增]")
    private Integer canBuy;

    /**
     * 推荐是否已作废
     */
    @ApiModelProperty(value = "是否已作废：0，未作废；1，已作废；【医生端-V3.4.0新增- by gongbaoqiang】")
    private Integer invalid;
    /**
     * 作废时间
     */
    @ApiModelProperty(value = "作废时间【医生端-V3.4.0新增- by gongbaoqiang】")
    @JsonFormat(pattern = DateUtil.DATE_TIME)
    private Date invalidTime;
    /**
     * 核对发药人
     */
    @ApiModelProperty(value = "核对发药人【医生端-V3.4.0新增- by gongbaoqiang】")
    private String checkMedicationName;
    /**
     * 是否显示作废按钮
     */
    @ApiModelProperty(value = "是否显示作废按钮：0, 显示； 1， 不显示；【医生端-V3.4.0新增- by gongbaoqiang】")
    private Integer showInvalidBtn;

    @ApiModelProperty(value = "1:海南 2：桐庐")
    private String agencyId;
    /**
     * 医院公章图片地址
     */
    @ApiModelProperty(value = "医院公章图片地址【医生端-V3.4.0新增- by gongbaoqiang】")
    private String hospitalSealUrl;

    @ApiModelProperty(value = "订单信息")
    private List<OrderInfoVO> orderInfoVOS;

    @ApiModelProperty(value = "售后信息")
    private List<PostSaleRelatedVO> postSaleVOS;
    /**
     * 处方价格
     */
    @ApiModelProperty(value = "处方价格")
    private String totalPrice;

    /**
     * 推荐ID
     */
    @ApiModelProperty(value = "推荐ID")
    private Long recommendId;

    @ApiModelProperty(value = "处方类型 1-西药 2-中药")
    private Integer recomType;

    @ApiModelProperty(value = "创建时间")
    private Date createdAt;

    @ApiModelProperty(value = "是否已申请求药(0，否；1，是)")
    private Integer require;

    @ApiModelProperty(value = "药品详情")
    private List<MedicineDetail> medicineDetails;
    @ApiModelProperty(value = "小计")
    private Summation summation;
    @ApiModelProperty(value = "贴数")
    private Integer postsNum;
    @ApiModelProperty(value = "总计")
    @DecimalConvert
    private BigDecimal prescriptionAmount;
    @ApiModelProperty(value = "剂量类型：1 配方颗粒 2 丸剂 ")
    private String  dosageType;
    @ApiModelProperty(value = "用法用量")
    private Usage usage;
    @ApiModelProperty(value = "服用禁忌")
    private String taboo;
    @ApiModelProperty(value = "医嘱")
    private String advice;

    @ApiModelProperty(value = "推荐用药是否购药，0：未购，1：已全部购买，2：已下单（未回调），3：部分购买, 4:已取消")
    private Integer status;

    @ApiModelProperty(value = "求药按钮文案")
    private String requireButton;

    @ApiModelProperty(value = "续方失败原因")
    private String failReason;

    @ApiModelProperty("续方申请状态：0：默认，1 :已续方，2：暂停用药， 3：失效")
    private Integer applyStatus;

    @ApiModelProperty("求药按钮是否展示 0-不展示 1-展示")
    private Integer showRequireButton = 0;

    @ApiModelProperty(value = "0:已取消  1 已作废 2 已失效 3 未购买 4 已购买")
    private Integer recommendStatus;

    @ApiModelProperty(value = "主诉")
    private String mainComplaint;

    @ApiModelProperty(value = "推荐方Id")
    private Long prescriptionId;


    /**
     * 适应症
     */
    @ApiModelProperty("适应症含有id的map")
    private List<DiagnosisVO>diagnosisVOList;

    @ApiModelProperty(value = "0:审核中,1:审核通过,2:审核不通过,3:取消审核")
    private Integer auditStatus;

    @ApiModelProperty(value = "随访计划id")
    private Long daPlanId;

    @ApiModelProperty(value = "随访计划ids")
    private List<Long> followupPlanIds;

    @ApiModelProperty(value = "活动记录信息")
    private ActivityInfoVO activityInfoVO;

    @ApiModelProperty(value = "诊断")
    private List<DiagnosisRecomVO> diagnosisInfoList;


    @ApiModelProperty(value = "中药诊断")
    private List<DiagnosisRecomVO> chieseDiagnosisInfoList;


    @ApiModelProperty(value = "西药诊断")
    private List<DiagnosisRecomVO> westernDiagnosisInfoList;

    @ApiModelProperty(value = "临观显示")
    private Integer activityFlag;

    /**
     * 有效率判定已弃用该字段
     * @since 2023-9-11
     */
    @ApiModelProperty(value = "治疗状态: 0:待判定/1:治疗中/2:治愈/3:失访/4:无效/5:有效")
    private Integer cureStatus;

    /**
     * 有效率判定已弃用该字段
     * @since 2023-9-11
     */
    @ApiModelProperty(value = "判定人姓名")
    private String assertCureName;

    /**
     * 有效率判定已弃用该字段
     * @since 2023-9-11
     */
    @ApiModelProperty(value = "判定时间")
    private Date assertCureTime;

    @ApiModelProperty(value = "判定状态：-1 不展示 0-待判定 2-治愈 3-失访 4-无效 5-有效")
    private Integer effectivenessResult;

    @ApiModelProperty(value = "判定时间：取判定时间，如果有修改取修改时间")
    private Date determineTime;

    @ApiModelProperty(value = "判定人-健管姓名")
    private String determineName;

    @ApiModelProperty(value = "0-系统判定 1-人工判定 判定状态为-1不展示时为空")
    private Integer determineType;

    public List<DiagnosisRecomVO> getDiagnosisInfoList() {
        return diagnosisInfoList;
    }

    @ApiModelProperty(value = "结算状态: 0:待判定/1:待结算/2:不结算/3:线上结算/4:线下结算")
    private Integer accountStatus;

    @ApiModelProperty(value = "观察量表 0:未上传,1:已上传")
    private Integer observeScale;

    @ApiModelProperty(value = "观察检查单 0:未上传,1:已上传")
    private Integer observeCheckList;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "药房备注")
    private String pharmacyRemark;

    private Integer instanceBusinessType;

    private String prescriptionName;

    private List<String> chineseDiagnosis;

    private List<String> westernDiagnosis;

    @ApiModelProperty(value = "父处方实例编号，联合处方时才会有该字段")
    private String parentInstanceSn;

    @ApiModelProperty(value = "是否存在父处方实例编号，联合处方时才会有该字段")
    private Boolean hasParentInstanceSn;

    @ApiModelProperty(value = "施强健康logo地址")
    private String logoPath;

    @ApiModelProperty("患者ID")
    private Long ucPatientId;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;

    public Boolean getHasParentInstanceSn() {
        return StrUtil.isNotBlank(parentInstanceSn);
    }

    public PrescriptionDetailVO updateRecommendStatus(){
        if (status.equals(4)){
            //已支付但被客服取消 展示已取消
            recommendStatus = RECOMMEND_CANCELED;
            return this;
        }
        if (buy.equals(1)){
        //已购买
          recommendStatus = RECOMMEND_PAID;
          return this;
        }else {
            //未购买
            if (invalid.equals(1)){
                //已作废
                recommendStatus = RECOMMEND_INVALID;
                return this;
            }
            if (expire.equals(1)){
                //已过期  展示失效
                recommendStatus = RECOMMEND_EXPIRED;
            }else {
                //未过期  展示未购买
                recommendStatus = RECOMMEND_UNPAID;
            }
        }
        return this;
    }
}
