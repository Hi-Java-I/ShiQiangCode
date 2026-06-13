package com.drstrong.health.common.vo.prescription;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.vo.recom.ChineseUsageDosageVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author zhangzhenwu
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel(value = "医生端协定方简要信息VO", description = "医生端协定方简要信息VO")
public class PrescriptionSimpleVO implements Serializable {

    private static final long serialVersionUID = 1482661098658798049L;

    public static final Integer DIAGNOSIS = 1;

    public static final Integer CHINESE_DIAGNOSIS = 2;

    @ApiModelProperty("实例ID")
    private Long instanceId;

    @ApiModelProperty("ID")
    private Long id;

    @ApiModelProperty("处方编码")
    private String prescriptionSn;

    @ApiModelProperty("方号")
    private String prescriptionNumber;

    @ApiModelProperty("处方名称")
    private String prescriptionName;

    @ApiModelProperty(value = "互联网医院ID：0 桐庐与海南 1 海南 2桐庐")
    private Integer agencyId;

    @ApiModelProperty(value = "处方类型 1:西医处方 2:中医处方 3:健康辅助方(暂未使用) 4:推荐处方")
    private Integer prescriptionType;

    @ApiModelProperty(value = "方业务类型 1:协定方 2:常用方 4:推荐处方")
    private Integer prescriptionBusinessType;

    @ApiModelProperty("处方来源类型 1:平台 2:医生 3:合作")
    private Integer sourceType;

    @ApiModelProperty(value = "有效状态，0：无效，1：有效")
    private Integer efficientStatus;

    @ApiModelProperty(value = "使用次数")
    private Integer frequency;

    @ApiModelProperty(value = "后台配置的基础使用次数")
    private Integer baseFrequencyNum;

    @ApiModelProperty(value = "医生使用次数")
    private Integer doctorUseNum;

    @ApiModelProperty(value = "剂型")
    private Integer dosageType;

    @ApiModelProperty(value = "剂量类型名称")
    private String dosageTypeStr;

    @ApiModelProperty(value = "功效")
    private String efficacy;

    @ApiModelProperty(value = "价格，单位：元")
    private BigDecimal price;

    @ApiModelProperty(value = "开方数量")
    private Integer instanceNum;

    @ApiModelProperty(value = "推荐处方下关联的数量")
    private Integer num;

    @ApiModelProperty(value = "有效率：已处理好格式  直接展示即可")
    private String effectiveRate;

    @ApiModelProperty(value = "有效率是否展示：true为展示")
    private Boolean effectiveRateFlag;

    @ApiModelProperty(value = "处方用药周期")
    private UsageDosageVO usageDosage;

    @ApiModelProperty(value = "是为自研 0不是 1:是")
    private Integer owner = 0;

    @ApiModelProperty(value = "来源人ucId")
    private Long sourceUcId;

    @ApiModelProperty(value = "使用状态：0 未使用 1 使用")
    private Integer useState;

    @ApiModelProperty(value = "首次使用：0 否 1 是")
    private Integer firstUse;

    @ApiModelProperty(value = "首次上架使用时间")
    private Date firstUseTime;

    @ApiModelProperty(value = "推荐排序权重")
    private Integer suggestWeight;

    @ApiModelProperty("关联业务编码")
    private String relationBusinessCode;

    @ApiModelProperty(value = "处方诊断列表")
    private List<PrescriptionDiagnosisVO> diagnosisList;

    @ApiModelProperty("西医诊断")
    private List<String> westernDiagnosis;

    @ApiModelProperty("中医证型")
    private List<String> chineseDiagnosis;

    @ApiModelProperty("价格变更提醒")
    private Boolean priceChangeRemindBd;

    //兼容中药用药周期处理
    @ApiModelProperty(value = "中药用药周期")
    private ChineseUsageDosageVO chineseUsageDosage;

    @ApiModelProperty(value = "0-未删除，1-已删除")
    private Integer delFlag;

    @ApiModelProperty(value = "用药周期")
    private String usageDosageStr;

    @ApiModelProperty("协定方发货提示信息")
    private String deliveryPromptMessage;

    @Deprecated
    @ApiModelProperty("协定方本批单数信息")
    private Integer thisBatchOrderCountInfo;

    @Deprecated
    @ApiModelProperty("协定方起做数量")
    private Integer agreementStartMakingQuantity;

    @ApiModelProperty("七日销量(协定方列表使用)")
    private Integer sevenDaySales;

    @ApiModelProperty("医生信息(协定方列表使用)")
    private String doctorInfo;

    @ApiModelProperty("归属BD信息(协定方列表使用)")
    private String belongingToBDInfo;

    @ApiModelProperty(value = "自荐医生id【对应协定方和推荐处方的self_recommend_doctor_info字段】")
    private List<Integer> selfRecommendDoctorUcId;

    @ApiModelProperty("是否关联医生(0-未关联,1-关联):协定方-科室合作协定方,推荐处方-关联了自荐医生")
    private Integer relationDoctor = 0;

    public List<String> getWesternDiagnosis() {
        if (CollUtil.isNotEmpty(this.diagnosisList)) {
            return distinguishingDiagnosis(DIAGNOSIS);
        }
        return Collections.emptyList();
    }

    public List<String> getChineseDiagnosis() {
        if (CollUtil.isNotEmpty(this.diagnosisList)) {
            return distinguishingDiagnosis(CHINESE_DIAGNOSIS);
        }
        return Collections.emptyList();
    }

    private List<String> distinguishingDiagnosis(Integer diagnosisType) {
        return this.diagnosisList.stream().filter(d -> ObjectUtil.equals(d.getDiagnosisType(), diagnosisType))
                .map(PrescriptionDiagnosisVO::getDiagnosisName).collect(Collectors.toList());
    }
}
