package com.naiterui.ehp.bs.recommend.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Auther: zkp
 * @Date: 2021/5/27
 */
@ApiModel(value = "DoctorRecomVO", description = "处方列表按医生分类VO")
@Data
public class DoctorRecomVO {

    @ApiModelProperty(value = "医生 id ")
    private Long doctorId;
    @ApiModelProperty(value = "医生名称")
    private String doctorName;
    @ApiModelProperty(value = "处方列表")
    private List<MedicationRecomVO> recomList;

}
