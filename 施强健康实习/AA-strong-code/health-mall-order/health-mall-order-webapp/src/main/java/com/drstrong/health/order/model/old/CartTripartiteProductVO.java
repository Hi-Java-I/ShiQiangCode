package com.drstrong.health.order.model.old;

import com.drstrong.health.common.annotation.Fen2Yuan;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@ApiModel(value = "CartTripartiteProductVO", description = "药房、药店下商品列表")
public class CartTripartiteProductVO {
    /**
     * 药品
     */
    private List<CartProductVO> productList;
    /**
     * 药房Id
     */
    @ApiModelProperty(value = "药房Id")
    private Long wpId;
    
    /**
     * 药房/药店
     */
    @ApiModelProperty(value = "内部药房0，三方药店1")
    private Integer wpType;
    
    /**
     * 药房名字
     */
    @ApiModelProperty(value = "药房名字")
    private String wpName;
    
    /**
     * 药房Code
     */
    @ApiModelProperty(value = "药房Code")
    private String wpCode;
    
    /**
     * 邮费
     */
    @ApiModelProperty(value = "邮费")
    @Fen2Yuan
    private Integer freight = 0;
    /**
     * 总药品费用
     */
    @ApiModelProperty(value = "总药品费用")
    @Fen2Yuan
    private Integer totalAmount = 0;
    /**
     * 实付（包括邮费）
     */
    @ApiModelProperty(value = "实付（包括邮费）")
    @Fen2Yuan
    private Integer realPay = 0;


    private Integer recomType;

    private Long recomId;

}