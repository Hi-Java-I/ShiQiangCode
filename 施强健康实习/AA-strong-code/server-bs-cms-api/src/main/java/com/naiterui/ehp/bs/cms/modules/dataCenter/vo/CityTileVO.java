package com.naiterui.ehp.bs.cms.modules.dataCenter.vo;

import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2020/5/28
 * @Description:
 */
@Data
public class CityTileVO {
    //省
    private Long provinceId;
    private String provinceName;
    //市
    private Long cityId;
    private String cityName;
    //区
    private Long areaId;
    private String areaName;
}