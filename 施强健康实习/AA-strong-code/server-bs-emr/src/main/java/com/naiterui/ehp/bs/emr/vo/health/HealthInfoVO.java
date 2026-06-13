package com.naiterui.ehp.bs.emr.vo.health;

import com.naiterui.ehp.bs.emr.enums.AllergyEnum;
import com.naiterui.ehp.bs.emr.enums.DiseaseEnum;
import com.naiterui.ehp.bs.emr.enums.SurgicalOperationEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @author lx
 * @date 2022/4/20 14:38
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel
public class HealthInfoVO {
    @ApiModelProperty("健康档案id")
    private Long id;

    @ApiModelProperty("患者id")
    private Long patientId;

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("年龄")
    private Integer age;

    @ApiModelProperty("性别：0女，1男，2未知")
    private Integer gender;

    @ApiModelProperty("身高，单位cm")
    private Integer height;

    @ApiModelProperty("体重，单位kg")
    private BigDecimal weight;

    @ApiModelProperty("婚姻情况：0未婚，1已婚")
    private Integer marriage;

    @ApiModelProperty("孕育情况：1未怀孕，2备孕中，3怀孕中，4哺乳中")
    private Integer pregnant;

    @ApiModelProperty("城市id")
    private Long cityId;

    @ApiModelProperty("地区")
    private String region;

    @ApiModelProperty("疾病史，多个英文逗号分割")
    private String medicalHistory;

    @ApiModelProperty("过敏史，多个英文逗号分割")
    private String allergyHistory;

    @ApiModelProperty("家族病史，多个英文逗号分割")
    private String familyMedicalHistory;

    @ApiModelProperty("手术和外伤史，多个英文逗号分割")
    private String surgicalOperationHistory;

    @ApiModelProperty("自定义疾病史")
    private String medicalHistoryCustom;

    @ApiModelProperty("自定义家族病史")
    private String familyMedicalHistoryCustom;

    @ApiModelProperty("自定义手术和外伤史")
    private String surgicalOperationHistoryCustom;

    @ApiModelProperty("自定义过敏史")
    private String allergyHistoryCustom;

    @ApiModelProperty("是否饮酒 0:从不 2:偶尔 2:经常 3:已戒")
    private Integer drink;

    @ApiModelProperty("睡眠时长 0:<3小时 1:3~6小时 2:6~8小时 3:>8小时")
    private Integer sleep;

    @ApiModelProperty("是否吸烟 0:从不 1:偶尔 2:经常 3:已戒")
    private Integer smoke;

    @ApiModelProperty("运动习惯 0:不运动 1:1~3次 2:4~7次 3：>7次")
    private Integer sport;

    @ApiModelProperty("全部疾病史，多个英文逗号分割")
    private String medicalHistoryAll;

    @ApiModelProperty("全部过敏史，多个英文逗号分割")
    private String allergyHistoryAll;

    @ApiModelProperty("全部家族病史，多个英文逗号分割")
    private String familyMedicalHistoryAll;

    @ApiModelProperty("全部手术和外伤史，多个英文逗号分割")
    private String surgicalOperationHistoryAll;

    public String getMedicalHistoryAll() {
        return DiseaseEnum.getAllMedicalDescString();
    }

    public String getAllergyHistoryAll() {
        return AllergyEnum.getAllAllergyDescString();
    }

    public String getFamilyMedicalHistoryAll() {
        return DiseaseEnum.getAllFamilyMedicalDescString();
    }

    public String getSurgicalOperationHistoryAll() {
        return SurgicalOperationEnum.getAllSurgicalOperationDescString();
    }
}
