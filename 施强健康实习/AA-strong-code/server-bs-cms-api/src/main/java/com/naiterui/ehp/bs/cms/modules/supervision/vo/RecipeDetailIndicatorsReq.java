package com.naiterui.ehp.bs.cms.modules.supervision.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * @Auther: lw
 * @Date: 2020/6/17
 * @Description:
 */
@Data
public class RecipeDetailIndicatorsReq implements Serializable {
    private static final long serialVersionUID = -8881037418266874561L;
    private Long recommendId;
    private String drcode;
    private String drname;
    private String drmodel;
    private Integer pack;
    private String packUnit;
    private String drugManf;
    private String admission;
    private String frequency;
    private String dosage;
    private String drunit;
    private String dosageTotal;
    private String doseUnit;
    private Integer useDays;
    private String otcFlag;
    private String remark;
}