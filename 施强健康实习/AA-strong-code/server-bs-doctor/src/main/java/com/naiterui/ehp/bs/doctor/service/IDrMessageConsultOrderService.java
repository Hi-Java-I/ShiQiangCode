package com.naiterui.ehp.bs.doctor.service;

public interface IDrMessageConsultOrderService {

    /**
     * 根据回话id更改会话状态
     * IDrMessageConsultOrderDao.updateMessageConsultOrderSessionStatusBySessionId()
     * @Author xuchong
     * @Date 2017年4月5日
     * @since 1.0.0
     * @param sessionId
     * @param sessionStatus
     * @return
     */
    void updateMessageConsultOrderSessionStatusBySessionId(String sessionId, Integer sessionStatus);

}
