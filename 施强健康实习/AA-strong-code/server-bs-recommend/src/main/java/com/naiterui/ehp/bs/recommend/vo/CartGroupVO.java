package com.naiterui.ehp.bs.recommend.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Auther: zkp
 * @Date: 2021/6/1
 */
@Data
@ApiModel(value = "购物车分组")
public class CartGroupVO {

    @ApiModelProperty(value = "类别(0:自选非处方, 1:处方单)")
    private Integer type;

    @ApiModelProperty(value = "勾选状态(0:未选中, 1:选中, 2:部分选中)")
    private Integer selected;

    @ApiModelProperty(value = "处方信息")
    private CartRecomVO recom;

    @ApiModelProperty(value = "商品列表")
    private List<CartItemVO> items;


    @ApiModelProperty(value = "处方详细信息")
    private MedicationRecomVO medicationRecomVO;
}
