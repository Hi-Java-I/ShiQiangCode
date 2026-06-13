package com.drstrong.health.cure.service;

import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.mq.ServicePackMqMsg;
import com.drstrong.health.cure.bo.old.NotifyBusinessPayBO;
import com.drstrong.health.cure.vo.old.UnifiedOrderResultVO;
import com.drstrong.health.cure.vo.servicepack.CureServiceOrderPayInfoVO;

/**
 * @author xialiang
 * @Description
 * @date Created in 8:06 2021/9/11
 */
public interface ICureServicePackOrderService {
    /**
     * 购买服务包
     * @return
     */
    CommonResponse<UnifiedOrderResultVO> pay(CureServiceOrderPayInfoVO cureServiceOrderPayInfoVO)throws BusinessException;

    String refund(String orderSn);
    /**
     * 回调接口
     * 1. 更新order表
     * 2. 增加已购买服务包数据
     */
    void orderPayCallback(NotifyBusinessPayBO notifyBusinessPayBO);

    void handle24hNoPaidOrder(ServicePackMqMsg msg);
}
