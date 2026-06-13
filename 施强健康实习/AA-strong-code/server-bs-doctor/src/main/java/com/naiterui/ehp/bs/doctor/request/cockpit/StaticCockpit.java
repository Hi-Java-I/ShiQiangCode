package com.naiterui.ehp.bs.doctor.request.cockpit;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 静态驾驶舱实体类
 * @author Gao Linhua
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Accessors(chain = true)
public class StaticCockpit {

    /**
     * 累计合作医院
     */
    private Integer cumulativeCooperativeHospital=0;
    /**
     * 累计合作科室
     */
    private Integer cumulativeCooperativeSection=0;
    /**
     * 平台医生数
     */
    private Integer platformDoctor=0;
    /**
     * 平台医助数
     */
    private Integer platformDoctorAssistant=0;
    /**
     * 平台患者数
     */
    private Integer platformPatient=0;
    /**
     * 全治疗服务周期次数(0730新增)
     */
    private Integer fullTreatmentCyclesNumber=0;
    /**
     * 地图指标
     */
    private MapIndicator mapIndicator;
    /**
     * 患者省份覆盖数
     */
    private Integer patientProvinceOverlay=0;
    /**
     * 患者城市覆盖数
     */
    private Integer patientCityOverlay=0;
    /**
     * 医生省份覆盖数
     */
    private Integer doctorProvinceOverlay=0;
    /**
     * 医生城市覆盖数
     */
    private Integer doctorCityOverlay=0;
    /**
     * 患者来源数
     */
    private Integer patientOriginNum;
    /**
     * 医生来源数
     */
    private Integer doctorOriginNum;

}
