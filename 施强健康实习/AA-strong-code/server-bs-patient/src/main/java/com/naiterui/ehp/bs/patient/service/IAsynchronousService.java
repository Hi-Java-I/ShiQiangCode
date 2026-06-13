package com.naiterui.ehp.bs.patient.service;

import com.naiterui.ehp.bs.patient.utils.exception.PatientBusinessException;

/**
 * <异步调用接口>
 *
 * @version 2015年7月15日 下午6:07:40 by Amber
 * @Description <处理需要异步操作的业务逻辑>
 */
public interface IAsynchronousService {

    /**
     * 给患者公众号推送消息
     * IAsynchronousService.sendMessageToPatient()
     *
     * @param type
     * @param openId TODO
     *
     * @Author Amber
     * @Date 2016年3月4日
     * @since 1.0.0
     */
    void sendMessageToPatient(String type, String openId);
}
