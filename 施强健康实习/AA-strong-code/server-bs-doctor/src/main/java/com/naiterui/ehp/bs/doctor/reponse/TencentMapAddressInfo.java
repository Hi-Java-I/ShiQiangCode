package com.naiterui.ehp.bs.doctor.reponse;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @Author: zsy
 * @Date: 2024/12/7 16:01
 */
@Data
public class TencentMapAddressInfo {
    public String adcode;
    public String address;
    public String category;
    public String city;
    public String district;
    public String id;
    public Location location;
    public String province;
    public String title;
    public Integer type;

    @Data
    public static class Location {
        public BigDecimal lat;
        public BigDecimal lng;
    }
}
