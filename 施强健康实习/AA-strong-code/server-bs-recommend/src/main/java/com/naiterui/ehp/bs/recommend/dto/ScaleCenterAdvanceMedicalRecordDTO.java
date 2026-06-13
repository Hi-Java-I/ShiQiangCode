package com.naiterui.ehp.bs.recommend.dto;

import com.drstrong.health.user.vo.scale.ScaleCenterPushDrugVO;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/10/17 10:47
 * @ClassName: ScaleCenterAdvanceMedicalRecordDTO
 * @Description : 保存量表测评预病历DTO
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("保存量表测评预病历DTO")
public class ScaleCenterAdvanceMedicalRecordDTO {

    @ApiModelProperty("量表中心ID")
    private Long scaleCenterId;

    @ApiModelProperty("量表中心结果ID")
    private Long scaleResultId;

    @ApiModelProperty("量表中心推荐药品VO类")
    private ScaleCenterPushDrugVO scaleCenterPushDrugVO;

    @ApiModelProperty("医生ID，没有医生传0或null")
    private Long doctorId;

    @ApiModelProperty("患者ID")
    private Long patientId;

    @ApiModelProperty("患者年龄")
    private Integer patientAge;

    @ApiModelProperty("患者年龄单位，默认：岁")
    @Builder.Default
    private String patientAgeUnit = "岁";

    @ApiModelProperty("患者名称")
    private String patientName;

    @ApiModelProperty("患者性别, 0女，1男，2未知")
    private Integer patientGender;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;
}
