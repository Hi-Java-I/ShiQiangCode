package com.naiterui.ehp.bs.cms.modules.maintain.vo;

import lombok.Data;

/**
 * 经纬度位置
 * @author zxr
 */
@Data
public class Coordinate {

    private String lat;

    private String lng;

    @Override
    public String toString() {
        return "{'lat'=" + lat + ", 'lng'=" + lng+"}";
    }
}
