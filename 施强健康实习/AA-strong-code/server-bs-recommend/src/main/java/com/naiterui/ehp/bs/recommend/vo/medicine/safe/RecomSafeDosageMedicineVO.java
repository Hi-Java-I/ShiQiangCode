package com.naiterui.ehp.bs.recommend.vo.medicine.safe;

import java.io.Serializable;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 安全用量VO
 *
 * @author wanglin
 * @since 1.0.0
 */
@ApiModel(value = "RecomSafeDosageMedicineVO")
public class RecomSafeDosageMedicineVO implements Comparable<RecomSafeDosageMedicineVO>, Serializable {


    /**
     * 字段或域定义：<code>serialVersionUID</code>
     */
    private static final long serialVersionUID = -600297672320523334L;

    public RecomSafeDosageMedicineVO() {
        super();
    }


    public RecomSafeDosageMedicineVO(Long skuId, String drugCommonName) {
        super();
        this.skuId = skuId;
        this.drugCommonName = drugCommonName;
    }


    /**
     * 药品名称
     */
    @ApiModelProperty(value = "药品名称")
    private String drugCommonName;


    /**
     * skuId
     */
    private Long skuId;


    public Long getSkuId() {
        return skuId;
    }

    public void setSkuId(Long skuId) {
        this.skuId = skuId;
    }

    public String getDrugCommonName() {
        return drugCommonName;
    }

    public void setDrugCommonName(String drugCommonName) {
        this.drugCommonName = drugCommonName;
    }


    @Override
    public int compareTo(RecomSafeDosageMedicineVO vo) {
        if (this.skuId > vo.getSkuId()) {
            return 1;
        } else {
            return -1;
        }
    }


    @Override
    public String toString() {
        return String.format("RecomSafeDosageMedicineVO [drugCommonName=%s, skuId=%s]", drugCommonName, skuId);
    }


}
