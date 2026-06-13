package com.naiterui.ehp.bs.emr.vo.health;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ApiModel
public class PartPatientVO {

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

}
