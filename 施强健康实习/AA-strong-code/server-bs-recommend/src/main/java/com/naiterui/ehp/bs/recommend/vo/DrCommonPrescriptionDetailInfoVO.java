package com.naiterui.ehp.bs.recommend.vo;

import java.io.Serializable;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * @author wanglin
 * @date 2018/11/22
 * @since 3.5.0
 */
@ApiModel(value = "DrCommonPrescriptionDetailInfoVO", description = "医生常用处方详情")
public class DrCommonPrescriptionDetailInfoVO implements Serializable {

    private static final long serialVersionUID = -72989041502596337L;
    @ApiModelProperty(value = "常用处方详情ID")
    private Long id;

    @ApiModelProperty(value = "商品ID")
    private Long pid;

    @ApiModelProperty(value = "skuId")
    private Long skuId;


    @ApiModelProperty(value = "商品名")
    private String name;


    @ApiModelProperty(value = "通用名")
    private String commonName;

    @ApiModelProperty(value = "商品数量")
    private Integer quantity;
    /**
     * 用药安全剂量-（7天）
     */
    @ApiModelProperty(value = "用药安全剂量-（7天）")
    private Integer dosageWeek;
    /**
     * 用药安全剂量-30天
     */
    @ApiModelProperty(value = "用药安全剂量-30天")
    private Integer dosageMonth;
    /**
     * 用药安全剂量-60天
     */
    @ApiModelProperty(value = "用药安全剂量-60天")
    private Integer sixtyDosage;


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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
        this.name = name == null ? null : name.trim();
    }


    public String getCommonName() {
        return commonName;
    }

    public void setCommonName(String commonName) {
        this.commonName = commonName == null ? null : commonName.trim();
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }


    public Integer getDosageWeek() {
        return dosageWeek;
    }

    public void setDosageWeek(Integer dosageWeek) {
        this.dosageWeek = dosageWeek;
    }

    public Integer getDosageMonth() {
        return dosageMonth;
    }

    public void setDosageMonth(Integer dosageMonth) {
        this.dosageMonth = dosageMonth;
    }

    public Integer getSixtyDosage() {
        return sixtyDosage;
    }

    public void setSixtyDosage(Integer sixtyDosage) {
        this.sixtyDosage = sixtyDosage;
    }


    @Override
    public String toString() {
        return "DrCommonPrescriptionDetailInfoVO{" +
                "id=" + id +
                ", pid=" + pid +
                ", skuId=" + skuId +
                ", name='" + name + '\'' +
                ", commonName='" + commonName + '\'' +
                ", quantity=" + quantity +
                ", dosageWeek=" + dosageWeek +
                ", dosageMonth=" + dosageMonth +
                ", sixtyDosage=" + sixtyDosage +
                '}';
    }
}