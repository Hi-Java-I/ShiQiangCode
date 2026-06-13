/**
 * 
 */
package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.Date;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrMessageConsultOrder;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IDrMessageConsultOrderDao;

/**
 * 医生图文咨询订单持久层
 * @author xuchong
 * @since 2.7.0
 */
@Repository
public class DrMessageConsultOrderDaoImpl extends DefaultBaseDaoImpl<DrMessageConsultOrder, Long> implements IDrMessageConsultOrderDao {

    @Override
    public void updateMessageConsultOrderSessionStatusBySessionId(String sessionId, Integer sessionStatus) {
        String sql = "update dr_message_consult_order set consult_session_status=?,changed_at=? where session_id=?";
        super.executeSQL(sql, sessionStatus, new Date(), sessionId);
    }

}
