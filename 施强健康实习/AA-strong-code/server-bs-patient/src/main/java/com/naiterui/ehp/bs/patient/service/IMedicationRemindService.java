package com.naiterui.ehp.bs.patient.service;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.patient.vo.MedicationRemindVO;

public interface IMedicationRemindService {
    /**
     * 查询患者用药提醒记录
     * @Author fanjd
     * @Date 2018年1月2日
     * @since 2.14
     * @param patientId
     * @return
     */
    MedicationRemindVO detail(Long patientId) throws BusinessException;

    /**
     * 更新患者用药提醒
     * @Author fanjd
     * @Date 2018年1月2日
     * @since 1.0.0
     * @param patientId：患者id
     * @param remindTimes：提醒次数
     * @param remindDays：提醒天数
     * @param remindContent：提醒文案
     * @param type：开启类型
     */
    void update(Long patientId, Integer remindTimes, Integer remindDays, String remindContent, Integer type) throws BusinessException;

    /**
     * 用药提醒定时任务
     * @Author fanjd
     * @Date 2018年1月26日
     * @since 1.0.0
     * @param retryTimes 重试次数
     */
    void findRemindTask(Integer retryTimes);

    /**
     * 关闭用药提醒
     * @Author fanjd
     * @Date 2018年1月15日
     * @since 2.14
     * @param patientId
     * @return
     */
    void removeMedicationRemind(Long patientId) throws BusinessException;

}
