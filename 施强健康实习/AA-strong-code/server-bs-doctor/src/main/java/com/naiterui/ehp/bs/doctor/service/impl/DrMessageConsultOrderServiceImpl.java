/**
 *
 */
package com.naiterui.ehp.bs.doctor.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.naiterui.ehp.bs.doctor.dao.IDrMessageConsultOrderDao;
import com.naiterui.ehp.bs.doctor.service.IDrMessageConsultOrderService;


/**
 * 图文咨询订单业务层
 * @author xuchong
 * @since 2.7.0
 */
@Service
public class DrMessageConsultOrderServiceImpl implements IDrMessageConsultOrderService {

    @Autowired
    private IDrMessageConsultOrderDao drMessageConsultOrderDao;

    @Override
    public void updateMessageConsultOrderSessionStatusBySessionId(String sessionId, Integer sessionStatus) {
        drMessageConsultOrderDao.updateMessageConsultOrderSessionStatusBySessionId(sessionId, sessionStatus);
    }


}
