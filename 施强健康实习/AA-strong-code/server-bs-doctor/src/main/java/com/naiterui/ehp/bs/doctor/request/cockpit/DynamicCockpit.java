package com.naiterui.ehp.bs.doctor.request.cockpit;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 动态驾驶舱类
 * @author Gao Linhua
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Accessors(chain = true)
public class DynamicCockpit {

    /**
     * 汇总指标
     */
    private SummaryIndicator summaryIndicator;
    /**
     * 柱状图指标
     */
    private BarChartIndicator barChartIndicator;
    /**
     * 地图指标
     */
    private MapIndicator mapIndicator;
    /**
     * 患者来源数
     */
    private Integer patientOriginNum;
    /**
     * 医生来源数
     */
    private Integer doctorOriginNum;
}
