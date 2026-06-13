package com.naiterui.ehp.bs.cms.modules.wms.vo;

import org.apache.commons.lang3.builder.ToStringBuilder;

import com.alibaba.excel.annotation.ExcelProperty;

import lombok.Data;

/**
 * @author guoyongxiang
 * @date 2020/6/23 15:53
 * @since 1.0.0
 */
@Data
public class SkuUsageExcelVO {

    /**
     * skuId
     */
    @ExcelProperty(index = 0)
    private Long skuId;

    /**
     * 商品编号
     */
    private String number;

    /**
     * 安全类别
     */
    private String nmpa;

    /**
     * 商品名称
     */
    private String name;
    /**
     * 商品规格
     */
    private String specification;
    /**
     * 包装规格
     */
    @ExcelProperty(index = 5)
    private String packingSpec;

    /**
     * 用法用量
     */
    @ExcelProperty(index = 6)
    private String usageDosage;


    /**
     * 服用单位
     */
    @ExcelProperty(index = 7)
    private String eachDoseUnit;

    /**
     * 服用单位包装规格
     */
    @ExcelProperty(index = 8)
    private Double packagSpec;

    /**
     * 服用时间
     */
    @ExcelProperty(index = 9)
    private String usageTime;
    /**
     * 服用方法
     */
    @ExcelProperty(index = 10)
    private String usageMethod;

    /**
     * 用药周期（几月、几日 、几小时:有0.5的情况）
     */
    @ExcelProperty(index = 11)
    private Double dosageCycle;

    /**
     * 用药周期单位（单位：日、隔日、小时、周、月等）
     */
    @ExcelProperty(index = 12)
    private String dosageCycleUnit;

    /**
     * 用药频次:有若干次的情况
     */
    @ExcelProperty(index = 13)
    private Integer dosageCount;

    /**
     * 服用剂量：每次几片,几毫克,几粒等等:有适量的情况
     */
    @ExcelProperty(index = 14)
    private String eachDosageCount;


    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this);
    }
}
