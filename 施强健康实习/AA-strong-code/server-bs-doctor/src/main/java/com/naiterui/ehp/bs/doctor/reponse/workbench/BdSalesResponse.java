package com.naiterui.ehp.bs.doctor.reponse.workbench;

import lombok.Data;
import java.io.Serializable;

/**
 * @author chengliangliang
 * 查询BD端对应的销售额以及同资源3/12个月的销售额
 */
@Data
public class BdSalesResponse implements Serializable {

    /**
     * 销售额(精确到小数位)
     */
    private String salesVolume;

    /**
     * 同资源前3月的销售额
     */
    private String threeMonthSalesVolume;

    /***
     * 同资源前3月的销售额百分比
     */
    private String threeMonthSalesVolumePercent;

    /**
     * 同资源前12月的销售额
     */
    private String lastYearSalesVolume;

    /**
     * 同资源前12月的销售额百分比
     */
    private String lastYearSalesVolumePercent;


}
