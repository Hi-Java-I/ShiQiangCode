package com.naiterui.ehp.bs.doctor.request.cockpit;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.experimental.Accessors;
/**
 * 汇总指标
 * @author Gao Linhua
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Accessors(chain = true)
public class SummaryIndicator extends BarChartIndicator{
    /**
     * 问诊患者数（0730属性名修改）
     */
    private Integer patientsConsultNumber=0;
    /**
     * 接诊医生数（0730属性名修改）
     */
    private Integer doctorsTreatedNumber=0;
}
