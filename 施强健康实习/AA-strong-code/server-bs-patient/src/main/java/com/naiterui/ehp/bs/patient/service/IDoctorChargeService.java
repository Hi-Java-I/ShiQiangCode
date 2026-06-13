package com.naiterui.ehp.bs.patient.service;

import java.util.List;

import com.naiterui.ehp.bp.domain.DoctorCharge;
import com.naiterui.ehp.bs.patient.vo.doctor.ServiceVo;

/**
 * 医生诊费设置业务接口
 * @author Amber
 * @since 1.0.0
 */
public interface IDoctorChargeService {

    /**
     * 获取医生图文咨询设置信息
     * IDoctorChargeService.getDoctorChargeInfo()
     * @Author Amber
     * @Date 2016年1月14日
     * @since 1.0.0
     * @param doctorId
     * @param type
     * @return
     */
    DoctorCharge getDoctorChargeInfo(Long doctorId, int type);

    /**
     * 查询所有服务
     * IDoctorChargeService.getAllDoctorCharge()
     * @Author YongYang
     * @Date 2016年8月2日
     * @since 1.0.0
     * @return
     */
    List<ServiceVo> getAllDoctorCharge();

}
