package com.naiterui.ehp.bs.recommend.vo.prescription;

import java.util.List;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 推药处方VO(列表用)

 * @since 2.14
 */
@ApiModel(value = "PrescriptionLiteVO", description = "推药处方VO(列表用)")
public class PrescriptionLiteVO {

    /** 患者姓名 */
    @ApiModelProperty(value = "患者姓名")
    private String patientName;


    /** 患者性别：0.女 1.男 */
    @ApiModelProperty(value = "患者性别：0.女 1.男")
    private Integer patientGender;
    /** 诊断信息，多个诊断拼接 */
    @ApiModelProperty(value = "诊断信息")
    private String diagnosis;

    /** 推荐ID */
    @ApiModelProperty(value = "推荐ID")
    private Long recommendId;

    /** 推荐时间 */
    @ApiModelProperty(value = "推荐时间")
    private Long recomTime;

    /**
     * 推荐药品信息：<code>products</code>
     */
    @ApiModelProperty(value = "推荐药品信息")
    private List<PrescriptionLiteItemVO> items;

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public Long getRecomTime() {
        return recomTime;
    }

    public void setRecomTime(Long recomTime) {
        this.recomTime = recomTime;
    }

    public Integer getPatientGender() {
        return patientGender;
    }

    public void setPatientGender(Integer patientGender) {
        this.patientGender = patientGender;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public Long getRecommendId() {
        return recommendId;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public void setRecommendId(Long recommendId) {
        this.recommendId = recommendId;
    }

    public List<PrescriptionLiteItemVO> getItems() {
        return items;
    }

    public void setItems(List<PrescriptionLiteItemVO> items) {
        this.items = items;
    }
}
