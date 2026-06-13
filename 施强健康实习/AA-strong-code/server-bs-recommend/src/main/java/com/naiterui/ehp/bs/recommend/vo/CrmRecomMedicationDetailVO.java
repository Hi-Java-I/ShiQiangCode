package com.naiterui.ehp.bs.recommend.vo;

import java.util.ArrayList;
import java.util.List;

import io.swagger.annotations.ApiModelProperty;

public class CrmRecomMedicationDetailVO {

    // 药品ID
    @ApiModelProperty(value = "药品ID")
    private Long productId;
    // 商品SKU
    @ApiModelProperty(value = "商品SKU")
    private Long skuId;
    // 商品名
    @ApiModelProperty(value = "商品名")
    private String productName;
    // 通用名
    @ApiModelProperty(value = "通用名")
    private String commonName;
    // 规格
    @ApiModelProperty(value = "规格")
    private String spec;
    // 推荐数量
    @ApiModelProperty(value = "推荐数量")
    private int quantity;
    // 用法用量
    @ApiModelProperty(value = "用法用量")
    private String usage;
    // 安全用量提醒文案
    @ApiModelProperty(value = "安全用量提醒文案——【CRM3.3.0- by gongbaoqiang 2018-11-01】")
    private List<SafeRemindVO> safeRemindList;

    class SafeRemindVO {
        /**
         * 安全提醒文本
         */
        @ApiModelProperty(value = "安全提醒文本——【CRM3.3.0- by gongbaoqiang 2018-11-01】")
        private String safeText;
        /**
         * 详细安全配置组合文本
         */
        @ApiModelProperty(value = "详细安全配置组合文本——【CRM3.3.0- by gongbaoqiang 2018-11-01】")
        private String configText;

        SafeRemindVO(String safeText, String configText) {
            this.safeText = safeText;
            this.configText = configText;
        }

        public String getSafeText() {
            return safeText;
        }

        public void setSafeText(String safeText) {
            this.safeText = safeText;
        }

        public String getConfigText() {
            return configText;
        }

        public void setConfigText(String configText) {
            this.configText = configText;
        }
    }

    public String getSpec() {
        return spec;
    }

    public void setSpec(String spec) {
        this.spec = spec;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Long getSkuId() {
        return skuId;
    }

    public void setSkuId(Long skuId) {
        this.skuId = skuId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getCommonName() {
        return commonName;
    }

    public void setCommonName(String commonName) {
        this.commonName = commonName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getUsage() {
        return usage;
    }

    public void setUsage(String usage) {
        this.usage = usage;
    }

    public List<SafeRemindVO> getSafeRemindList() {
        return safeRemindList;
    }

    public void setSafeRemindList(List<SafeRemindVO> safeRemindList) {
        this.safeRemindList = safeRemindList;
    }

    public void addSafeRemind(String safeText, String configText, Object... values) {
        SafeRemindVO safeRemindVO = new SafeRemindVO(safeText, String.format(configText, values));
        if (this.safeRemindList == null) {
            this.safeRemindList = new ArrayList<>();
        }
        this.safeRemindList.add(safeRemindVO);
    }
}
