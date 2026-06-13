package com.naiterui.ehp.bs.patient.service;

import com.naiterui.ehp.bs.patient.prodocl.crm.SynBaseInfo;

/**
 * 推订单信息给CRM
 * @author YongYang
 * @since 1.0.0
 */
public interface IPushOrderInfoService {

    /**
     * 推送订单信息
     * AsyPushOrderInfoService.pushOrderInfo()
     * @Author YongYang
     * @Date 2016年7月27日
     * @since 1.0.0
     */
    void pushOrderInfo(SynBaseInfo synBaseInfo);

}
