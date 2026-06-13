package com.naiterui.ehp.bs.wechat.service;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.wechat.vo.JsSdkVO;

/**
 * @author zhoupeipei
 * @date 2019-07-02 15:51
 * @since 1.0.0
 */
public interface IJsApiService {
    /**
     * 获取jssdk  Ticket
     * @param url
     *
     * @return
     *
     * @throws BusinessException
     */
    JsSdkVO getJsSdkTicket(Long patientId, String url) throws BusinessException;
}
