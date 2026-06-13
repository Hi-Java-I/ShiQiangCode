/**
 * 
 */
package com.naiterui.ehp.bs.doctor.vo.medication;

import com.drstrong.health.common.enums.YesNoEnum;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 药品库存销售信息

 * @since 2.16
 */
@ApiModel(value = "MedicatioInventorySaleVO", description = "药品列表预售及库存VO")
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
public class MedicatioInventorySaleVO implements Serializable {
    
    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -2329326583459238914L;
    /** 是否限购：是 */
    public static final int IS_LIMIT = 1;
    /** 是否限购：否 */
    public static final int NOT_LIMIT = 0;

    /** SKUID */
    private Long skuId;

    @ApiModelProperty(value = "是否缺货1 是 0 否")
    private Integer isShort;
    @ApiModelProperty(value = "库存数")
    private Long stockNum;
    @ApiModelProperty(value = "是否预售1 是 0 否")
    private Integer isPresell;
    @ApiModelProperty(value = "预售文本")
    private String presellInfo;
    /**
     * 商务限购 1 是 0 否 change by linhf 2017-06-09
     */
    @ApiModelProperty(value = "是否限购1 是 0 否")
    public Integer islimit;
    /**
     * 商务限购提示文案
     */
    @ApiModelProperty(value = "药品商务限购提示文案")
    public String skuLimitInfo;
    /**
     * 患者可购买数量商务限购文案
     */
    @ApiModelProperty(value = "患者商务限购提示文案")
    public String patientLimitInfo;

    @ApiModelProperty(value = "是否销售中(false,true)")
    private boolean sale;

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

    /**
     * 药品属性，1常用药，2特效药
     */
    @ApiModelProperty(value = "药品属性")
    private Integer medicineAttributeId;

    @ApiModelProperty(value = "sku状态 0： 未下架  1：已下架  2： 已屏蔽  3：失效")
    private Integer skuStatus;

    @ApiModelProperty("患者药品黑名单标识")
    private Integer drugBlacklistSign;

    public void setDrugBlacklistSign(Integer drugBlacklistSign) {
        this.drugBlacklistSign = drugBlacklistSign;
        if (YesNoEnum.isYes(drugBlacklistSign)) {
            this.drugBlacklistRemind = "患者存在该药品服用后无效退款情况";
        }
    }

    @ApiModelProperty("患者药品黑名单提醒")
    private String drugBlacklistRemind;


}
