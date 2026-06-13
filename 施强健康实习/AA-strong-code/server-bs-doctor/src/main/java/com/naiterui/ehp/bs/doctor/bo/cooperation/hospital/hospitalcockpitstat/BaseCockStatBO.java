package com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.hospitalcockpitstat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

/**
 * Created by IntelliJ IDEA
 * User: Administrator
 * Date: 2024/7/16
 * Time: 16:59
 * @author Administrator
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BaseCockStatBO implements Serializable {

    /**
     * 销售额
     */
    private String sales;

    /**
     * 新增患者数
     */
    private Integer patient_cnt;

    /**
     * 注册医生数
     */
    private Integer doctor_cnt;

    /**
     * 活跃医生数
     */
    private Integer active_cnt;

    /**
     * 全病程服务数
     */
    private Integer service_cnt;

    /**
     * 复诊预约数
     */
    private Integer reserve_cnt;

    /**
     * 复诊咨询数
     */
    private Integer consult_cnt;

    /**
     * 患者满意度
     */
    private String patient_satisficing;
}
