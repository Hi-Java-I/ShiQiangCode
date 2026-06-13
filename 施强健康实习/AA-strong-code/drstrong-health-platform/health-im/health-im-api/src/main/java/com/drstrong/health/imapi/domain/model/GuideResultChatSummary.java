package com.drstrong.health.imapi.domain.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author huangpeng
 * @description GuideResultCharSummary
 * @since 2024/11/28
 */
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class GuideResultChatSummary implements Serializable {

    @ApiModelProperty("现居住地")
    private String addressInfo;

    @ApiModelProperty("现居住地ID(p_city)")
    private Long addressId;

    @ApiModelProperty("现病史")
    private String currentMedicalHistory;

    @ApiModelProperty("既往史")
    private String antecedentHistory;

    @ApiModelProperty("过敏史")
    private String allergyHistory;

    @ApiModelProperty("就诊情况")
    private String medicalHistory;

    @ApiModelProperty("意向就诊医院")
    private String intentionMedicalHospital;

    @ApiModelProperty("意向就诊科室")
    private String intentionMedicalDepartment;

    @ApiModelProperty("意向就诊医生")
    private String intentionMedicalDoctor;

    @ApiModelProperty("所需药品")
    private String requiredDrugs;

    @ApiModelProperty("睡眠质量")
    private String sleepQuality;

    @ApiModelProperty("大便情况")
    private String stoolCondition;

    @ApiModelProperty("推荐就诊科室")
    private String recommendDepartment;

    @ApiModelProperty("推荐就诊科室ID(dr_department)")
    private Long departmentId;

    @ApiModelProperty("患者导诊图片信息")
    private List<String> imageList;
}
