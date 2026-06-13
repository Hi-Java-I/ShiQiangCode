package com.naiterui.ehp.bs.patient.service;

import com.naiterui.ehp.bp.support.exception.BusinessException;

/**
 * 微信操作日志业务接口层

 * @since 2.24
 */
public interface IPatientWeixinLogService {
    /**
     * 添加微信取消关注公众号日志
     * IPatientWeixinLogService.addCancelLog()

     * @Date 2018年9月20日
     * @since 2.24
     * @param patientId
     * @throws BusinessException
     */
    void addCancelLog(Long patientId) throws BusinessException;
}
