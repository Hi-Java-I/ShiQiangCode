package com.naiterui.ehp.bs.emr.vo.healtharchives.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @Author zkp
 * @Date 2022/6/23 19:08
 **/
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ChineseMedicationDTO {

    private Long id;

    /**
     * 物料编号
     */
    private String itemNo;

    /**
     * 编码
     */
    private String code;

    /**
     * 药材名称
     */
    private String name;

    /**
     * 颗粒/饮片转化系数
     */
    private BigDecimal coefficient;

    /**
     * 最大剂量
     */
    private BigDecimal maxDosage;

    /**
     * 每克药价
     */
    private BigDecimal gramPrice;

    /**
     * 创建时间
     */
    private Date createdAt;

}
