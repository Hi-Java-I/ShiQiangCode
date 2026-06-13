package com.naiterui.ehp.bs.cms.modules.freight.po;

import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2021/1/12
 * @Description:
 */
@Data
public class AreaProvinceRelationPO {
    private String areaName;
    private Long provinceId;
    private String provinceName;
    private Integer delFlag;
}