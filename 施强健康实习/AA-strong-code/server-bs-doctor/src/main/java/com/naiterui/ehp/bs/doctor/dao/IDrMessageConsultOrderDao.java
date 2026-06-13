package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.ehp.bp.domain.DrMessageConsultOrder;
import com.naiterui.common.repository.hibernate.IEntityDao;

/**
 * 图文咨询订单DAO接口
 * @author fanjiandong
 * @since 1.0.0
 */
public interface IDrMessageConsultOrderDao extends IEntityDao<DrMessageConsultOrder, Long> {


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
