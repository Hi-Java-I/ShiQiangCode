package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.Date;
import java.util.List;

import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bp.domain.ConsultSession;
import com.naiterui.ehp.bs.doctor.dao.IConsultSessionDao;

@Repository
public class ConsultSessionDao extends DefaultBaseDaoImpl<ConsultSession, Long> implements IConsultSessionDao {

    @Override
    public ConsultSession getBySessionId(String sessionId) {
        String queryHql = " FROM ConsultSession WHERE sessionId = ? ";
        List<ConsultSession> resultList = super.findByLock(queryHql, sessionId);
        if (null != resultList && !resultList.isEmpty()) {
            return resultList.get(0);
        }
        return null;
    }

    @Override
    public void updateSessionRecomFlag(Long id) {
        super.executeSQL("update consult_session set recom_drug_flag=? where id=? ", ConsultSession.HAVE_RECOM, id);
    }

    @Override
    public List<ConsultSession> getConsultSession(Long doctorId, List<Long> patientIds, Date date) {
        DetachedCriteria detachedCriteria = super.createDetachedCriteria();
        detachedCriteria.add(Restrictions.eq("doctorId", doctorId));
        detachedCriteria.add(Restrictions.in("patientId", patientIds));
        detachedCriteria.add(Restrictions.ge("startTime", date));
        return super.findByCriteria(detachedCriteria);
    }

    @Override
    public List<ConsultSession> getConsultSession(Date gtDate, Date ltDate) {
        DetachedCriteria detachedCriteria = super.createDetachedCriteria();
        detachedCriteria.add(Restrictions.between("startTime", gtDate, ltDate));
        return super.findByCriteria(detachedCriteria);
    }

}
