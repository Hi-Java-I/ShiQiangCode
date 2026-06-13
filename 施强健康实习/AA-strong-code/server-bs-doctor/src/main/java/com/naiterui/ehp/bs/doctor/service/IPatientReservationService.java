package com.naiterui.ehp.bs.doctor.service;

public interface IPatientReservationService {


    /**
     * 到点提醒医生发送短信
     * IPatientReservationService.remind()
     *
     * @param reservationId
     * @Author wangzehao
     * @Date 2016年8月8日
     * @since 1.0.0
     */
    void remind(Long reservationId);
}

