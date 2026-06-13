package com.naiterui.ehp.bs.doctor.vo.patient;

import com.naiterui.ehp.bs.doctor.vo.PatientRemarkInfoVO;
import lombok.Data;

import java.util.List;

/**
 * @author lx
 * @date 2022/8/10 14:27
 */
@Data
public class NewPatientStatisticsVO {

    /**
     * 日期，格式yyyy月MM月
     */
    private String date;

    /**
     * 新患者个数
     */
    private Integer count;

    /**
     * 新患者列表
     */
    private List<PatientRemarkInfoVO> patientList;
}
