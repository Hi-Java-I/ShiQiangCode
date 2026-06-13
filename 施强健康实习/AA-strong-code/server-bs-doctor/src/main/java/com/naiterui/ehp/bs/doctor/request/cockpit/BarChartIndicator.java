package com.naiterui.ehp.bs.doctor.request.cockpit;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.experimental.Accessors;
/**
 * 柱状图指标
 * @author Gao Linhua
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Accessors(chain = true)
public class BarChartIndicator {
    /**
     * 新增患者数
     */
    private Integer addPatient=0;
    /**
     *医助服务次数
     */
    private Integer doctorAssistantService=0;
    /**
     * 复诊预约数（0730字段属性名修改）
     */
    private Integer followUpAppointmentsNumber=0;
    /**
     * 订单发货数
     */
    private Integer orderDelivery=0;

    /**
     * 服务患者人次（0730新增字段服务患者人次，并删除在线医生数，在线患者数，在线医助数三个字段）
     */
    private Integer patientsServeNumber=0;
    /**
     * 医生接诊人次（0730新增字段医生接诊人次）
     */
    private Integer doctorVisitNumber=0;

    /**
     * 好评数
     */
    private Integer praise=0;
}
