package com.naiterui.ehp.bs.patient.service;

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
     * 向医生app推送push--根据目前的业务,推送push的需求需要发送账户动态，因此同时进行数据处理
     * IPersonalMsgService.saveDrSendMessage()
     * @Author chenlin
     * @Date 2016年8月4日
     * @since 1.0.0
     * @param doctorId
     * @param type
     * @param message
     * @param linkValue
     * @throws BusinessException
     */
    void saveDrSendMessage(Long doctorId, Integer type, String message, String linkValue) throws BusinessException;

    /**
     * 仅发送push消息的服务接口
     * IPersonalMsgService.sendPushMsg()
     * @Author chenlin
     * @Date 2016年8月4日
     * @since 1.0.0
     * @param patientId
     * @param message
     * @param userType
     * @param linkUrl
     */
    void sendPushMsg(Long patientId, String message, String userType, String linkUrl);

    /**
     * 推送视频类应用类消息
     * PersonalMsgServiceImpl.sendImNotice()
     * @Author chenlin
     * @Date 2016年8月5日
     * @since 1.0.0
     * @param doctorId
     * @param patientId
     * @param reservationId
     * @param reservationStatus
     */
    void sendImNotice(Long doctorId, Long patientId, Long reservationId, Integer reservationStatus) throws BusinessException;

}
