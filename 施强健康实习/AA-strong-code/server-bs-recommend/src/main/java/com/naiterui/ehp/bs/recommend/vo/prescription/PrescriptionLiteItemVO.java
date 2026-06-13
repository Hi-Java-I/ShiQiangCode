package com.naiterui.ehp.bs.recommend.vo.prescription;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 处方单用药详情VO(列表用)
 *
 * @since 2.14
 */
@ApiModel(value = "PrescriptionLiteItemVO", description = "处方单用药详情VO(列表用)")
public class PrescriptionLiteItemVO {
    /**
     * 商品ID
     */
    @ApiModelProperty(value = "商品ID")
    private Long pid;
    /**
     * 规格id：<code>skuId</code>
     */
    @ApiModelProperty(value = "sku id")
    private Long skuId;

    /**
     * 商品名
     */
    @ApiModelProperty(value = "商品名")
    private String name;

    /**
     * 通用名
     */
    @ApiModelProperty(value = "通用名")
    private String commonName;

    /**
     * 用法用量：<code>usage</code>
     */
    @JsonInclude(Include.NON_NULL)
    @ApiModelProperty(value = "用法用量")
    private String usages;
    /**
     * 备注：<code>backup</code>
     */
    @JsonInclude(Include.NON_NULL)
    @ApiModelProperty(value = "备注")
    private String backup;

    /**
     * 推荐数量：<code>quantity</code>
     */
    @ApiModelProperty(value = "推荐数量")
    private Integer quantity;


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

    public String getUsages() {
        return usages;
    }

    public void setUsages(String usages) {
        this.usages = usages;
    }

    public String getBackup() {
        return backup;
    }

    public void setBackup(String backup) {
        this.backup = backup;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}
