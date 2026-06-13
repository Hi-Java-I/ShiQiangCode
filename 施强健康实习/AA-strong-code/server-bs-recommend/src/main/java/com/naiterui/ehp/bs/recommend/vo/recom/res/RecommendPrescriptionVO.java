package com.naiterui.ehp.bs.recommend.vo.recom.res;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.vo.prescription.PrescriptionSimpleVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bp.domain.activity.ActivityRecordBaseInfoVO;
import com.naiterui.ehp.bs.recommend.util.RecommendPrescriptionUtils;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import com.naiterui.ehp.bs.recommend.vo.chinese.res.ChineseDiagnosisVO;
import com.naiterui.ehp.bs.recommend.vo.recom.Sku;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * 推荐处方VO
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class RecommendPrescriptionVO implements Serializable {
    private static final long serialVersionUID = 2603268716496479877L;
    @ApiModelProperty(value = "推荐处方ID")
    private Long id;

    @ApiModelProperty(value = "推荐处方名称")
    private String name;

    @ApiModelProperty(value = "处方编码")
    private String prescriptionSn;

    @ApiModelProperty(value = "诊断")
    private List<Diagnosis> diagnoses;

    @ApiModelProperty(value = "中医证型")
    private List<ChineseDiagnosisVO> chineseDiagnoses;

    @ApiModelProperty(value = "诊断字符串")
    private String diagnosesStr;

    @ApiModelProperty(value = "推荐处方总金额")
    private String totalAmount;

    @ApiModelProperty(value = "推荐处方总金额，分")
    private Integer totalAmt;

    @ApiModelProperty(value = "药品列表")
    private List<Sku> skus;

    @ApiModelProperty(value = "来源 1：平台 ， 2：医生 3:合作")
    private String prescriptionSource;

    @ApiModelProperty(value = "来源人ucId")
    private Long sourceUcId;

    @ApiModelProperty(value = "医生名称")
    private String doctorName;

    @ApiModelProperty(value = "患者名称")
    private String patientName;

    @ApiModelProperty(value = "医院名称")
    private String hospitalName;

    @ApiModelProperty(value = "职级 0医师，1副主任医师，2主任医师，3主治医师，4主院医师")
    private String title;

    @ApiModelProperty(value = "使用次数")
    private Integer frequency;

    @ApiModelProperty(value = "来源备注")
    private String sourceRemark;

    @ApiModelProperty(value = "活动标签 0:无活动,1:临观活动")
    private Integer activityLabel = 0;

    @ApiModelProperty(value = "有效率：已处理好格式  直接展示即可")
    private String effectiveRate;

    @ApiModelProperty(value = "有效率是否展示：true为展示")
    private boolean effectiveRateFlag;

    @ApiModelProperty(value = "活动详情")
    private ActivityRecordBaseInfoVO activityRecordBaseInfoVo;

    @ApiModelProperty(value = "推荐排序权重")
    private Integer suggestWeight;

    @ApiModelProperty(value = "医生使用次数")
    private Integer doctorUseNum;

    @ApiModelProperty(value = "建议周期开始")
    private Integer suggestionCycleBegin;

    @ApiModelProperty(value = "建议周期结束")
    private Integer suggestionCycleEnd;

    @ApiModelProperty(value = "建议周期文案")
    private Integer suggestionCycleStr;

    @ApiModelProperty(value = "疗程")
    private String treatmentCourse;

    @ApiModelProperty(value = "已服用疗程")
    private Integer completedCourse;

    @ApiModelProperty(value = "推荐理由")
    private String recomReason;

    @ApiModelProperty(value = "开方时间")
    private Date recomDate;

    @ApiModelProperty(value = "疗程标题")
    private String treatmentTitle;

    @ApiModelProperty(value = "处方类型 1:西医处方 2:中医处方 3:健康辅助方 4:推荐处方")
    private Integer prescriptionType;

    @ApiModelProperty(value = "处方业务类型 1:协定方 2:常用方 3:健康辅助方 4:推荐处方 5:推荐套餐")
    private Integer prescriptionBusinessType;

    @ApiModelProperty("是否关联医生(0-未关联,1-关联):协定方-科室合作协定方,推荐处方-关联了自荐医生")
    private Integer relationDoctor = 0;

    @ApiModelProperty(value = "关联处方")
    private List<PrescriptionSimpleVO> relationPrescriptionList;


    @ApiModelProperty(value = "西药处方实例id(处方实例表(dr_medication_recom)id)",hidden = true)
    private Long westernInstanceId;
    @ApiModelProperty(value = "西药处方实例Sn(处方实例表(dr_medication_recom)id)",hidden = true)
    private String westernInstanceSn;


    @ApiModelProperty(value = "功效")
    private String efficacy;

    @ApiModelProperty(value = "处方来源")
    private Integer sourceType;

    @ApiModelProperty(value = "药品类型")
    private List<Integer> medicineTypeInfo;

    @ApiModelProperty(value = "药品类型",hidden = true)
    private String medicineTypeInfoStr;

    @ApiModelProperty("是为自研 0不是 1:是")
    private Integer owner = 0;

    private Long price;

    @ApiModelProperty("用法用量")
    private String usageDosage;

    @ApiModelProperty("用药周期")
    private String medicalCycle;

    @ApiModelProperty("协定方发货提示信息")
    private String deliveryPromptMessage;

    @ApiModelProperty("协定方本批单数信息")
    private Integer thisBatchOrderCountInfo;

    @ApiModelProperty("协定方起做数量")
    private Integer agreementStartMakingQuantity;

    @ApiModelProperty(value = "单疗程天数")
    private Integer singleTreatmentDays;

    @ApiModelProperty("最新上架使用时间")
    private Date lastUseTime;

    @ApiModelProperty("推荐处方类型: 2 自荐协定方 或者 自荐推荐处方 3 自荐关联协定方 4 平台推荐处方 5 平台推荐协定方  用于排序的字段")
    private Integer sortType;

    @ApiModelProperty("推荐处方类型标签")
    private String recomLabel;

    @ApiModelProperty("匹配的诊断")
    private String diagnosisIds;

    @ApiModelProperty("匹配的诊断")
    private Integer diagnosisSort = 999;

    @ApiModelProperty("有效状态：0 无效 1 有效")
    private Integer effective;

    @ApiModelProperty("作废状态：0 正常 1 作废")
    private Integer invalid;

    @ApiModelProperty("是否使用过：1:使用过 0：未使用")
    private Integer used;

    @ApiModelProperty(value = "互联网医院id  1-海南 2-桐庐")
    private Integer agencyId;

    @ApiModelProperty(value = "匹配推荐方倍数")
    private Integer matchMultiple;

    @ApiModelProperty(value = "自荐医生ID")
    private Long doctorId;


    public void initDiagnosisSort(List<Long> inputDiagnosisIds) {
        if (CollectionUtil.isEmpty(inputDiagnosisIds)) {
            return;
        }
        if (StrUtil.isEmpty(diagnosisIds)) {
            return;
        }
        String[] split = diagnosisIds.split(",");
        Set<Long> set = new HashSet<>();
        for (String s : split) {
            set.add(Long.valueOf(s.trim()));
        }
        for (int i = 0; i < inputDiagnosisIds.size(); i++) {
            if (set.contains(inputDiagnosisIds.get(i))) {
                diagnosisSort = i;
                return;
            }
        }

    }

    public String getMedicalCycle() {
        if (StringUtils.isNotEmpty(usageDosage)) {
            JSONObject jsonObject = JSON.parseObject(usageDosage);
            return String.format("%s%s", NumberUtil.decimalFormat("#", new BigDecimal(jsonObject.getString("cycle")), RoundingMode.DOWN), jsonObject.getString("cycleUnit"));
        } else {
            return StringUtils.EMPTY;
        }
    }

    @ApiModelProperty("首次上架时间")
    private Date firstUseTime;

    @ApiModelProperty("自荐医生")
    private String selfRecommendDoctorInfo;

    @ApiModelProperty(value = "自荐医生id")
    private List<Integer> selfRecommendDoctorUcId;

    public List<Integer> getSelfRecommendDoctorUcId() {
        if (CollectionUtil.isNotEmpty(selfRecommendDoctorUcId)) {
            return selfRecommendDoctorUcId;
        }
        if (StrUtil.isEmpty(selfRecommendDoctorInfo)) {
            return new ArrayList<>();
        }
        return JSONUtil.toList(selfRecommendDoctorInfo, Integer.class);
    }

    public void setSelfRecommendDoctorUcId(List<Integer> selfRecommendDoctorUcId) {
        this.selfRecommendDoctorUcId = selfRecommendDoctorUcId;
    }

    public String getSuggestionCycleStr() {
        return RecommendPrescriptionUtils.getSuggestionCycleStr(suggestionCycleBegin, suggestionCycleEnd);
    }
}

