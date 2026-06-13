package com.naiterui.ehp.bs.doctor.service;

import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.support.exception.BusinessException;


/**
 * 医生收费标准业务接口
 *
 * @author Amber
 * @since 1.0.0
 */
public interface IDoctorChargeService {


    /**
     * IDoctorrChargeService.setCharge()
     *
     * @param doctor
     * @param type
     * @param charge
     *
     * @Author Amber
     * @Date 2016年1月13日
     * @since 1.0.0
     */
    void saveCharge(Doctor doctor, int type, Integer charge) throws BusinessException;


}
