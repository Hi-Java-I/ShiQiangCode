package com.naiterui.ehp.bs.recommend.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Auther: zkp
 * @Date: 2021/6/1
 */
@Data
public class DoctorCartRecomVO {
    @ApiModelProperty(value = "总价")
    private String totalPrice;

    @ApiModelProperty(value = "按医生分类处方列表")
    private List<DoctorRecomVO> doctorRecomVOS;
}
