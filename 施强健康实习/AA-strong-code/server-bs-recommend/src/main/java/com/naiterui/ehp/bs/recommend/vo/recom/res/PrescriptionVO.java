package com.naiterui.ehp.bs.recommend.vo.recom.res;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.NumberUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.utils.JsonUtils;
import com.drstrong.health.common.vo.prescription.PrescriptionSimpleVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.naiterui.ehp.bp.domain.activity.ActivityRecordBaseInfoVO;
import com.naiterui.ehp.bs.recommend.util.BigDecimalUtil;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import com.naiterui.ehp.bs.recommend.vo.chinese.res.ChineseDiagnosisVO;
import com.naiterui.ehp.bs.recommend.vo.recom.MedicineDetail;
import com.naiterui.ehp.bs.recommend.vo.recom.Sku;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

/**
 * 西药推荐处方、历史处方、常用处方VO
 */
@Data
public class PrescriptionVO implements Serializable {
    private static final long serialVersionUID = 1762916030073922189L;
    @ApiModelProperty(value = "处方ID")
    private Long id;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty(value = "主诉")
    private String mainComplaint;

    @ApiModelProperty(value = "处方名称")
    private String name;
    @ApiModelProperty(value = "诊断")
    private List<Diagnosis> diagnoses;
    /**
     * 推荐处方可以关联中医证型，协定方合规化项目新增
     */
    @ApiModelProperty(value = "中医证型")
    private List<ChineseDiagnosisVO> chineseDiagnosis;
    @ApiModelProperty(value = "处方总金额")
    private String totalAmount;
    @ApiModelProperty(value = "推荐处方总金额，分")
    private Integer totalAmt;
    @ApiModelProperty(value = "药品列表")
    private List<Sku> skus;
    @ApiModelProperty(value = "处方时间（格式yyyy/MM/dd HH:mm）")
    private String timeDate;
    @ApiModelProperty(value = "来源 1：平台 ， 2：医生")
    private String prescriptionSource;
    @ApiModelProperty(value = "医生名称")
    private String doctorName;
    @ApiModelProperty(value = "医院名称")
    private String hospitalName;
    @ApiModelProperty(value = "职级 0医师，1副主任医师，2主任医师，3主治医师，4主院医师")
    private String title;
    @ApiModelProperty(value = "使用次数")
    private Integer frequency;
    @ApiModelProperty(value = "来源备注")
    private String sourceRemark;
    @ApiModelProperty(value = "推荐来源Id")
    private Long originRecom;
    @ApiModelProperty(value = "活动标签 0:无活动,1:临观活动")
    private Integer activityLabel = 0;

    @ApiModelProperty(value = "有效率：已处理好格式  直接展示即可")
    private String effectiveRate;

    @ApiModelProperty(value = "有效率是否展示：true为展示")
    private boolean effectiveRateFlag;

    @ApiModelProperty(value = "实例数量")
    private Integer instanceNum;

    private Integer suggestWeight;

    @ApiModelProperty(value = "活动详情")
    private ActivityRecordBaseInfoVO activityRecordBaseInfoVo;

    /**
     * 推荐处方可关联协定方
     */
    @ApiModelProperty(value = "关联处方")
    private List<PrescriptionSimpleVO> relationPrescriptionList;

    @ApiModelProperty(value = "药品列表")
    private List<MedicineDetail> medicineDetails;

    @ApiModelProperty(value = "处方编码")
    private String prescriptionSn;

    @ApiModelProperty(value = "处方来源")
    private Integer sourceType;

    @ApiModelProperty(value = "所属互联网医院")
    private String agencyName;
    @ApiModelProperty(value = "后台配置的基础使用次数")
    private Integer baseFrequencyNum;

    @ApiModelProperty(value = "数量",hidden = true)
    private Integer quantity;

    @ApiModelProperty("创建时间")
    @JsonDeserialize(
            using = JsonUtils.LocalDateTimeDeserializer.class
    )
    @JsonFormat(
            pattern = "yyyy-MM-dd HH:mm:ss",
            timezone = "GMT+8"
    )
    private LocalDateTime createdAt;

    /**
     * @see com.drstrong.health.product.model.enums.ProductTypeEnum
     */
    private List<Integer> medicineTypeInfo;

    @ApiModelProperty(value = "西药处方实例id(处方实例表(dr_medication_recom)id)",hidden = true)
    private Long westernInstanceId;
    @ApiModelProperty(value = "西药处方实例Sn(处方实例表(dr_medication_recom)id)",hidden = true)
    private String westernInstanceSn;
    @ApiModelProperty(value = "处方实例编号(处方实例表(dr_medication_recom)serial_number)",hidden = true)
    private String instanceSn;
    @ApiModelProperty(value = "处方实例id(处方实例表(dr_medication_recom)id)",hidden = true)
    private Long instanceId;
    @ApiModelProperty(value = "处方实例类型 1:西医处方 2:中医处方 3:健康辅助方(暂不使用) 4:推荐处方",hidden = true)
    private Integer instanceType;
    @ApiModelProperty(value = "处方实例业务类型 0:普通方 1:协定方 2:常用方 3:健康辅助方(暂不使用) 4:推荐处方",hidden = true)
    private Integer instanceBusinessType;

    @ApiModelProperty(value = "处方实列父SN",hidden = true)
    private String parentSn;


    @ApiModelProperty(value = "顶层类型（仅用于医生端展示）:0:普通方 1:协定方 2:常用方 3:健康辅助方(暂不使用) 4:推荐处方")
    private Integer rootBusinessType;

    @ApiModelProperty(value = "子类型（仅用于医生端展示）:1:西医处方 2:中医处方 12:中西结合 ")
    private Integer sonBusinessType;

    private Integer owner;

    @ApiModelProperty(value = "首次上架时间")
    private Date firstUseTime;

    @ApiModelProperty(value = "用药周期")
    private String usageDosageStr;

    @ApiModelProperty("协定方发货提示信息")
    private String deliveryPromptMessage;

    @ApiModelProperty("协定方本批单数信息")
    private Integer thisBatchOrderCountInfo;

    @ApiModelProperty("协定方起做数量")
    private Integer agreementStartMakingQuantity;

    @ApiModelProperty("用药周期")
    private String medicalCycle;

    @ApiModelProperty(value = "单疗程天数")
    private Integer singleTreatmentDays;

    @ApiModelProperty(value = "自荐医生id【对应协定方和推荐处方的self_recommend_doctor_info字段】")
    private List<Integer> selfRecommendDoctorUcId;

    @ApiModelProperty("是否关联医生(0-未关联,1-关联):协定方-科室合作协定方,推荐处方-关联了自荐医生")
    private Integer relationDoctor = 0;

    public String getMedicalCycle() {
        if (StringUtils.isNotEmpty(usageDosageStr)) {
            JSONObject jsonObject = JSON.parseObject(usageDosageStr);
            return String.format("%s%s", NumberUtil.decimalFormat("#", new BigDecimal(jsonObject.getString("cycle")), RoundingMode.DOWN), jsonObject.getString("cycleUnit"));
        } else {
            return StringUtils.EMPTY;
        }
    }


    public String getTotalAmount() {
        if (CharSequenceUtil.isEmpty(totalAmount) || "0".equalsIgnoreCase(totalAmount)) {
            if (null != totalAmount) {
                return String.valueOf(BigDecimalUtil.F2Y(Long.valueOf(totalAmt)));
            }
        }
        return totalAmount;
    }
}
