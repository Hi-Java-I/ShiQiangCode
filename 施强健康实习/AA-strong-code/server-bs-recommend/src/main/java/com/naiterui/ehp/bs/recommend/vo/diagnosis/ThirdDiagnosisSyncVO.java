package com.naiterui.ehp.bs.recommend.vo.diagnosis;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * ODC药品适应症同步VO
 * @author guoyongxiang
 * @date 2018/11/19 16:01
 * @since 1.0.0
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public class ThirdDiagnosisSyncVO {

    /**
     * skuId
     */
    private Long skuId;
    /**
     * 适应症关键字
     */
    private String indicationKeywords;
    /**
     * 病症类型
     */
    private String disease;

    public Long getSkuId() {
        return skuId;
    }

    public void setSkuId(Long skuId) {
        this.skuId = skuId;
    }

    public String getIndicationKeywords() {
        return indicationKeywords;
    }

    public void setIndicationKeywords(String indicationKeywords) {
        this.indicationKeywords = indicationKeywords;
    }

    public String getDisease() {
        return disease;
    }

    public void setDisease(String disease) {
        this.disease = disease;
    }
}
