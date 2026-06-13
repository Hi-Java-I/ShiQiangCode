package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.PayBackLog;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.common.repository.page.Page;
import com.naiterui.ehp.bs.patient.dao.IPayBackLogDao;

@Repository
public class PayBackLogDaoImpl extends DefaultBaseDaoImpl<PayBackLog,Long> implements IPayBackLogDao {

    @Override
    public PayBackLog findByPayId(long payId) {
        String hql = "from PayBackLog where payId = ? ";
        List<PayBackLog> list = super.find(hql, new Object[] { payId });
        if (list.isEmpty()) {
            return null;
        }
        return list.get(0);
    }

    @Override
    public Page<PayBackLog> findBackFail(int page, int num) {
        String hql = "from PayBackLog where  backStatus = ? ";
        return super.pagedQuery(hql, page, num, PayBackLog.PAY_BACK_STATUS_FAIL);
    }
}
