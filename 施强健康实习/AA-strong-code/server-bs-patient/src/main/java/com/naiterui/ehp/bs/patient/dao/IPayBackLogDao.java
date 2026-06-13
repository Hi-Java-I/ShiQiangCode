package com.naiterui.ehp.bs.patient.dao;

import com.naiterui.ehp.bp.domain.PayBackLog;
import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.common.repository.page.Page;

public interface IPayBackLogDao extends IEntityDao<PayBackLog,Long> {

    PayBackLog findByPayId(long payId);

    Page<PayBackLog> findBackFail(int page, int num);

}
