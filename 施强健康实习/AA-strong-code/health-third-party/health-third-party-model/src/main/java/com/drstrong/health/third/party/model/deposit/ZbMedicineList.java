package com.drstrong.health.third.party.model.deposit;

import lombok.Data;

import java.io.Serializable;

@Data
public class ZbMedicineList implements Serializable {
    private static final long serialVersionUID = 3836415494859231858L;

    /** 药品编号 */
    private String medicine_id;

    /** 库存 */
    private Integer stock_number;

    /**
     * 药品类型(11=西药，12=中成药，13=中药)
     */
    private String medicine_type;

    /**
     * 商品名称
     */
    private String name;

    /**
     * 通用名称
     */
    private String common_name;

    private String drugName;

    private String productionEnterprise;

    private String packingSpec;

    /**
     * 拼音
     */
    private String pinyin;

    /**
     * 单位
     */
    private String unit;

}
