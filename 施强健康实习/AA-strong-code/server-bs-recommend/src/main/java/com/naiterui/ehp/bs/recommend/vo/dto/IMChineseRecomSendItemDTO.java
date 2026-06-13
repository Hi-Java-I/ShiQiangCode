package com.naiterui.ehp.bs.recommend.vo.dto;

import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.math.BigDecimal;


public class IMChineseRecomSendItemDTO implements Serializable {

    private static final long serialVersionUID = -3189488748806703952L;

    @ApiModelProperty(value = "药品ID")
    private Long id;
    @ApiModelProperty(value = "药材名称")
    private String name;
    @ApiModelProperty(value = "克数")
    private BigDecimal gram;
    @ApiModelProperty(value = "价格")
    private BigDecimal price;

    public IMChineseRecomSendItemDTO() {
        super();
    }

    public IMChineseRecomSendItemDTO(Long id, String name, BigDecimal gram, BigDecimal price) {
        super();
        this.id = id;
        this.name = name;
        this.gram = gram;
        this.price = price;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getGram() {
        return gram;
    }

    public void setGram(BigDecimal gram) {
        this.gram = gram;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }
}
