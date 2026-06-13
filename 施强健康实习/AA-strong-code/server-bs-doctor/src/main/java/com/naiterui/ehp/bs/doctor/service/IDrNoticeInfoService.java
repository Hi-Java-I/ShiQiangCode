package com.naiterui.ehp.bs.doctor.service;


import com.naiterui.ehp.bp.support.exception.BusinessException;

public interface IDrNoticeInfoService {

    /**
     * 推送新手教程公告（以医生学院的公告类型）
     * IDrNoticeInfoService.updateNewDoctorMsg()
     *
     * @param doctorId
     *
     * @throws BusinessException
     * @Author lichaopi
     * @Date 2018年4月23日
     * @since 1.0.0
     */
    void saveNewDoctorMsg(Long doctorId) throws BusinessException;
}
