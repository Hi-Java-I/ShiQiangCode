package com.naiterui.ehp.bs.recommend.vo.draft;

import java.io.Serializable;

import io.swagger.annotations.ApiModelProperty;

/**
 * @author wanglin
 * @date 2018/11/15 14:45
 * @since 1.0.0
 */
public class DraftBoxItemVO implements Serializable {


    private static final long serialVersionUID = -6588480475344948392L;

    @ApiModelProperty(value = "商品ID")
    private Long pid;

    @ApiModelProperty(value = "skuId")
    private Long skuId;

    @ApiModelProperty(value = "商品名")
    private String name;

    @ApiModelProperty(value = "通用名")
    private String commonName;

    /**
     * 推荐使用药品名称
     */
    @ApiModelProperty(value = "推荐使用药品名称")
    private String recomName;

    @ApiModelProperty(value = "销售价")
    private String salePrice;

    public DraftBoxItemVO(){}

    public DraftBoxItemVO(Long pid, Long skuId, String name, String commonName, String recomName, String salePrice) {
        this.pid = pid;
        this.skuId = skuId;
        this.name = name;
        this.commonName = commonName;
        this.recomName = recomName;
        this.salePrice = salePrice;
    }

    public Long getPid() {
        return pid;
    }

    public void setPid(Long pid) {
        this.pid = pid;
    }

    public Long getSkuId() {
        return skuId;
    }

    public void setSkuId(Long skuId) {
        this.skuId = skuId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCommonName() {
        return commonName;
    }

    public void setCommonName(String commonName) {
        this.commonName = commonName;
    }

    public String getRecomName() {
        return recomName;
    }

    public void setRecomName(String recomName) {
        this.recomName = recomName;
    }

    public String getSalePrice() {
        return salePrice;
    }

    public void setSalePrice(String salePrice) {
        this.salePrice = salePrice;
    }
}
