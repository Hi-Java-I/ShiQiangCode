package com.naiterui.ehp.bs.doctor.service;

import com.naiterui.ehp.bp.support.exception.BusinessException;

public interface IPersonalMsgService {

    /**
     * 向患者app推送push--根据目前的业务,推送push的需求需要在我的消息中可以查看到，因此同时进行数据保存
     * IPersonalMsgService.savePtSendMessage()
     * @Author chenlin
     * @Date 2016年8月4日
     * @since 1.0.0
     * @param patientId
     * @param type
     * @param message
     * @param linkValue
     * @throws BusinessException
     */
    void savePtSendMessage(Long patientId, Integer type, String message, String linkValue) throws BusinessException;

    /**
     * 向患者app推送push--根据目前的业务,推送push的需求需要在我的消息中可以查看到，因此同时进行数据保存
     * IPersonalMsgService.savePtSendMessage()
     * @Author chenlin
     * @Date 2016年8月4日
     * @since 1.0.0
     * @param patientId
     * @param type
     * @param message
     * @param linkValue
     * @throws BusinessException
     */
    void savePtMessage(Long patientId, Integer type, String message, String linkValue);

    /**
     * 向医生发送push[视频类]--只推送push,且push跳转到视频列表
     * IPersonalMsgService.sendVideoPushMessage()
     * @Author chenlin
     * @Date 2016年8月9日
     * @since 1.0.0
     * @param doctorId 医生id
     * @param message 推送消息
     * @throws BusinessException
     */
    void sendVideoPushMessage(Long doctorId, String message);
}
