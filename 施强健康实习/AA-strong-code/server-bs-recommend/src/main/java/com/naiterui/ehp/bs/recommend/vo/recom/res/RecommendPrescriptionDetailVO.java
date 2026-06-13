package com.naiterui.ehp.bs.recommend.vo.recom.res;

import com.drstrong.health.common.vo.prescription.PrescriptionSimpleVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.naiterui.ehp.bs.recommend.json.DecimalConvert;
import com.naiterui.ehp.bs.recommend.util.RecommendPrescriptionUtils;
import com.naiterui.ehp.bs.recommend.vo.DrCommonPrescriptionDetailVO;
import com.naiterui.ehp.bs.recommend.vo.chinese.req.sub.Diagnosis;
import com.naiterui.ehp.bs.recommend.vo.chinese.res.ChineseDiagnosisVO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 西药推荐处方详情VO
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class RecommendPrescriptionDetailVO implements Serializable {

    private static final long serialVersionUID = -3136311955795300933L;
    private Long id;
    @ApiModelProperty("名称")
    private String name;
    @ApiModelProperty("处方编码")
    private String prescriptionSn;
    @ApiModelProperty(value = "诊断")
    private List<Diagnosis> diagnoses;
    @ApiModelProperty(value = "中医证型")
    private List<ChineseDiagnosisVO> chineseDiagnoses;
    @ApiModelProperty("药品列表")
    private List<DrCommonPrescriptionDetailVO> skus;
    @ApiModelProperty("处方禁忌")
    private String prescriptionTaboo;
    @ApiModelProperty("推荐理由")
    private String recomReason;
    @ApiModelProperty(value = "处方总金额")
    @DecimalConvert
    private BigDecimal totalAmount;
    @ApiModelProperty(value = "处方描述")
    private String remark;
    @ApiModelProperty(value = "推荐来源Id")
    private Long originRecom;
    @ApiModelProperty(value = "用药推荐父来源ID")
    private Long prescriptionId;

    @ApiModelProperty(value = "推荐处方图片")
    private List<String> imageUrl;

    @ApiModelProperty(value = "来源 1：平台 ， 2：医生")
    private Integer prescriptionSource;

    @ApiModelProperty(value = "来源备注")
    private String sourceRemark;

    @ApiModelProperty(value = "医院名称")
    private String hospitalName;

    @ApiModelProperty(value = "职级 0医师，1副主任医师，2主任医师，3主治医师，4主院医师")
    private String title;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "推荐排序权重")
    private Integer suggestWeight;

    @ApiModelProperty(value = "医生使用次数")
    private Integer doctorUseNum;

    @ApiModelProperty(value = "建议周期开始")
    private Integer suggestionCycleBegin;

    @ApiModelProperty(value = "建议周期结束")
    private Integer suggestionCycleEnd;

    @ApiModelProperty(value = "建议周期文案")
    private String suggestionCycleStr;

    @ApiModelProperty(value = "疗程")
    private String treatmentCourse;

    @ApiModelProperty(value = "已服用疗程")
    private String completedCourse;

    @ApiModelProperty("实例数量")
    private Integer instanceNum;

    @ApiModelProperty(value = "参考文献")
    private List<RecommendPrescriptionReferenceVO> recommendReference;

    @ApiModelProperty(value = "关联处方")
    private List<PrescriptionSimpleVO> relationPrescriptionList;

    @ApiModelProperty(value = "有效率：已处理好格式  直接展示即可")
    private String effectiveRate;

//    @ApiModelProperty(value = "医生使用次数")
//    private Integer doctorUseNum;

    @ApiModelProperty(value = "使用次数 处方开具数")
    private Integer frequency;

    @ApiModelProperty(value = "单疗程天数")
    private Integer singleTreatmentDays;

    @ApiModelProperty(value = "作废状态：0 正常 1 作废")
    private Integer invalid;

    public String getSuggestionCycleStr() {
        return RecommendPrescriptionUtils.getSuggestionCycleStr(suggestionCycleBegin, suggestionCycleEnd);
    }

}
