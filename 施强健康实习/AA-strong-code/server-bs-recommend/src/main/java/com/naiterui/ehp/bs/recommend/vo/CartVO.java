package com.naiterui.ehp.bs.recommend.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @Auther: zkp
 * @Date: 2021/6/1
 */
@Data
@Builder
@ApiModel(value = "购物车")
public class CartVO {

    @ApiModelProperty(value = "总价")
    private String totalPrice;

    @ApiModelProperty(value = "分组列表")
    private List<CartGroupVO> groups;

}

