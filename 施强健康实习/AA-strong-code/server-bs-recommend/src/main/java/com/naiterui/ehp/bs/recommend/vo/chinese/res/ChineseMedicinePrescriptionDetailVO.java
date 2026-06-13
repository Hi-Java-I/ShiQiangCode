package com.naiterui.ehp.bs.recommend.vo.chinese.res;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bs.recommend.json.DecimalConvert;
import com.naiterui.ehp.bs.recommend.vo.DiagnosisRecomVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.MedicineDetail;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Summation;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Usage;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@ApiModel(value = "中医处方详情对象")
@Data
@Accessors(chain = true)
public class ChineseMedicinePrescriptionDetailVO implements Serializable {
    private static final long serialVersionUID = 3366443179947148842L;
    /**
     * 0:已取消  1 已作废 2 已失效 3 未购买 4 已购买
     */
    public static final Integer RECOMMEND_CANCELED = 0;
    public static final Integer RECOMMEND_INVALID = 1;
    public static final Integer RECOMMEND_EXPIRED = 2;
    public static final Integer RECOMMEND_UNPAID = 3;
    public static final Integer RECOMMEND_PAID = 4;

    @ApiModelProperty(value = "处方笺抬头")
    private String title;
    @ApiModelProperty(value = "处方笺编号")
    private String serialNumber;
    @ApiModelProperty(value = "开方时间")
    private Long recomTime;
    @ApiModelProperty(value = "患者姓名")
    private String patientName;
    @ApiModelProperty(value = "患者年龄")
    private Integer patientAge;
    @ApiModelProperty(value = "患者年龄单位[周、个月、岁]")
    private String patientAgeUnit;
    @ApiModelProperty(value = "患者性别：0.女 1.男")
    private Integer patientGender;
    @ApiModelProperty(value = "诊断信息")
    private String diagnosis;
    @ApiModelProperty(value = "药品详情")
    private List<MedicineDetail> medicineDetails;
    @ApiModelProperty(value = "小计")
    private Summation summation;
    @ApiModelProperty(value = "贴数")
    private Integer postsNum;
    @ApiModelProperty(value = "总计")
    @DecimalConvert
    private BigDecimal prescriptionAmount;
    @ApiModelProperty(value = "用法用量")
    private Usage usage;
    @ApiModelProperty(value = "服用禁忌")
    private String taboo;
    @ApiModelProperty(value = "医嘱")
    private String advice;
    @ApiModelProperty(value = "医生ID")
    private Long doctorId;
    @ApiModelProperty(value = "医生姓名")
    private String doctorName;
    @ApiModelProperty(value = "药师姓名")
    private String pharmacistName;
    @ApiModelProperty(value = "是否已购买 ：0，否；1，是")
    private Integer buy;
    @ApiModelProperty(value = "是否已过有效期：0，否；1，是")
    private Integer expire;
    @ApiModelProperty(value = "是否可以购买：0，否；1，是")
    private Integer canBuy;
    @ApiModelProperty(value = "是否已作废：0，未作废；1，已作废")
    private Integer invalid;
    @ApiModelProperty(value = "作废时间")
    @JsonFormat(pattern = DateUtil.DATE_TIME)
    private Date invalidTime;
    @ApiModelProperty(value = "核对发药人")
    private String checkMedicationName;
    @ApiModelProperty(value = "是否显示作废按钮：0, 显示； 1， 不显示")
    private Integer showInvalidBtn;
    @ApiModelProperty(value = "有效期描述")
    private String expireDesc;
    @ApiModelProperty(value = "医生审核时间")
    private Long doctorAuditTime;
    @ApiModelProperty(value = "药师审核时间")
    private Long pharmacistAuditTime;
    @ApiModelProperty(value = "是否显示医生签章。0.不显示 1.显示")
    private Integer showDoctorSignature;
    @ApiModelProperty(value = "是否显示药师签章。0.不显示 1.显示")
    private Integer showPharmacistSignature;
    @ApiModelProperty(value = "签章名")
    private String signatureContent;
    @ApiModelProperty(value = "医院公章图片地址")
    private String hospitalSealUrl;
    @ApiModelProperty(value = "处方ID")
    private Long recommendId;
    @ApiModelProperty(value = "医生科室")
    private String departmentName;
    @ApiModelProperty(value = "药房备注")
    private String pharmacyRemark;
    @ApiModelProperty(value = "病状描述")
    private String mainComplaint;
    @ApiModelProperty(value = "患者id")
    private Long patientId;
    @ApiModelProperty(value = "剂量类型")
    private Integer dosageType;
    @ApiModelProperty(value = "剂量类型名称")
    private String dosageTypeStr;
    @ApiModelProperty(value = "推荐用药是否购药，0：未购，1：已全部购买，2：已下单（未回调），3：部分购买, 4:已取消")
    private Integer status;
    private Integer recommendStatus;

    @ApiModelProperty(value = "诊断")
    private List<DiagnosisRecomVO> diagnosisInfoList;

    @ApiModelProperty(value = "西医诊断【协定方】")
    private List<DiagnosisRecomVO> westernDiagnosis;

    @ApiModelProperty(value = "临观显示")
    private Integer activityFlag;

    @ApiModelProperty(value = "治疗状态: 0:待判定/1:治疗中/2:治愈/3:失访/4:无效/5:有效")
    private Integer cureStatus;

    @ApiModelProperty(value = "结算状态: 0:待判定/1:待结算/2:不结算/3:线上结算/4:线下结算")
    private Integer accountStatus;

    @ApiModelProperty(value = "观察量表 0:未上传,1:已上传")
    private Integer observeScale;

    @ApiModelProperty(value = "观察检查单 0:未上传,1:已上传")
    private Integer observeCheckList;

    @ApiModelProperty(value = "0:审核中,1:审核通过,2:审核不通过,3:取消审核")
    private Integer auditStatus;

    @ApiModelProperty(value = "处方名称")
    private String prescriptionName;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty(value = "处方实例业务类型 0:普通方 1:协定方 2:常用方 3:健康辅助方(暂不使用) 4:推荐处方")
    private Integer instanceBusinessType;

    @ApiModelProperty(value = "处方实例数量")
    private Integer instanceNum;

    @ApiModelProperty(value = "父处方实例编号，联合处方时才会有该字段")
    private String parentInstanceSn;

    @ApiModelProperty(value = "施强健康logo地址")
    private String logoPath;

    @ApiModelProperty("患者ID")
    private Long ucPatientId;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;


    public ChineseMedicinePrescriptionDetailVO updateRecommendStatus() {
        if (status.equals(4)) {
            //已支付但被客服取消 展示已取消
            recommendStatus = RECOMMEND_CANCELED;
            return this;
        }
        if (buy.equals(1)) {
            //已购买
            recommendStatus = RECOMMEND_PAID;
            return this;
        } else {
            //未购买
            if (invalid.equals(1)) {
                //已作废
                recommendStatus = RECOMMEND_INVALID;
                return this;
            }
            if (expire.equals(1)) {
                //已过期  展示失效
                recommendStatus = RECOMMEND_EXPIRED;
            } else {
                //未过期  展示未购买
                recommendStatus = RECOMMEND_UNPAID;
            }
        }
        return this;
    }
}
