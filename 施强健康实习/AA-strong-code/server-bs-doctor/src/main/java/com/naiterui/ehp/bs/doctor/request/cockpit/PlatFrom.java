package com.naiterui.ehp.bs.doctor.request.cockpit;

import lombok.Data;
/**
 * 医生、患者来源
 * @author Gao Linhua
 */
@Data
public class PlatFrom {
    /**
     * 省份ID
     */
    private Integer provinceId;
    /**
     * 省份名
     */
    private String provinceName;
    /**
     * 数量
     */
    private Integer count=0;
}
