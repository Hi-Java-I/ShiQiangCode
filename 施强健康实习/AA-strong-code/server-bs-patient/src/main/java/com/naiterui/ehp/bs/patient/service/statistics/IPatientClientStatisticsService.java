package com.naiterui.ehp.bs.patient.service.statistics;

import com.drstrong.health.common.model.Result;

/**
 * @author lx
 * @date 2022/11/5 10:23
 */
public interface IPatientClientStatisticsService {
    /**
     * 统计患者用户行为【患者未登录】
     *
     * @param wxJsCode  微信jsCode，患者未登录小程序时，根据wxJsCode查询患者信息
     * @param eventType 事件类型：100收到离线模板消息，1001点击模板消息，1002点击IM消息，1003发送IM消息，
     *                  200收到处方模板消息，2001点击查看处方详情，2002点击购买，2003点击结算，2004点击支付
     * @return {@link Result}<{@link Void}>
     */
    Result<Void> recordPatientClientBehaviourWhenPatientNotLogin(String wxJsCode, String eventType);

    /**
     * 统计患者用户行为【患者已登录】
     *
     * @param eventType 事件类型：100收到离线模板消息，1001点击模板消息，1002点击IM消息，1003发送IM消息，
     *                  200收到处方模板消息，2001点击查看处方详情，2002点击购买，2003点击结算，2004点击支付
     * @return {@link Result}<{@link Void}>
     */
    Result<Void> recordPatientClientBehaviour(String eventType);

    /**
     * 服务端, 记录患者收到微信公众号离线消息的场景
     * 也就是eventType为100或200的场景，根据具体msgType去判断是100还是200
     *
     * @param patientId 患者id
     * @param msgType   msg类型
     * @see com.drstrong.health.common.enums.MsgTypeEnum
     */
    void recordPatientReceiveWeChatOfflineTemplateMsg(Long patientId, Integer msgType);

    /**
     * 记录患者用户行为
     *
     * @param ucPatientId
     */
    void recordByUcPatientIdAndEventType(Long ucPatientId, String eventType);
}
