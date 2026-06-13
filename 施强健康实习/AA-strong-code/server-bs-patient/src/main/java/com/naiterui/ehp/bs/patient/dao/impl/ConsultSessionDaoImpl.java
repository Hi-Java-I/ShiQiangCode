package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.ConsultSession;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.common.repository.page.Page;
import com.naiterui.ehp.bs.patient.dao.IConsultSessionDao;

/**
 * 问诊会话持久化接口实现
 * @author Amber
 * @since 1.0.0
 */
@Repository
public class ConsultSessionDaoImpl extends DefaultBaseDaoImpl<ConsultSession,Long> implements IConsultSessionDao {

    @Override
    public ConsultSession getConsultSession(Long sessionId) {
        return get(sessionId);
    }

    @Override
    public void saveOrUpdateConsultSession(ConsultSession session) {
        super.saveOrUpdate(session);
    }

    @Override
    public Page<ConsultSession> getConsultSessionPage(Long patientId, int page, int num) {
        String hql = "FROM ConsultSession where endTime is not null and patientId = ? order by startTime desc";
        return pagedQuery(hql, page, num, patientId);
    }

    @Override
    public int getNotEndConsult(Long patientId) {
        String hql = "FROM ConsultSession where endTime is null and patientId = ?";
        List<ConsultSession> sessions = find(hql, patientId);
        return sessions.size();
    }

    @Override
    public ConsultSession getConsultSessionByBill(Long id) {
        String hql = "FROM ConsultSession where billId = ?";
        List<ConsultSession> sessions = find(hql, id);
        return sessions.size() > 0 ? sessions.get(0) : null;
    }

    @Override
    public ConsultSession getLastConsultByPatientAndDoctor(Long patientId, Long doctorId) {
        String hql = "FROM ConsultSession where patientId=? and doctorId=? order by startTime desc";
        List<ConsultSession> sessions = super.find(hql, new Object[] { patientId, doctorId });
        return sessions.size() > 0 ? sessions.get(0) : null;
    }

    /**
     * @Author Gaoll
     * @Date 2016年8月7日
     * @since HZD-1.0.0
     * @param sessionId
     * @return
     * @see com.naiterui.ehp.bs.patient.dao.IConsultSessionDao#getConsultSessionBySessionId(java.lang.String)
     */
    @Override
    public ConsultSession getConsultSessionBySessionId(String sessionId) {

        String hql = " FROM ConsultSession where sessionId=? ";
        List<ConsultSession> sessions = super.find(hql, new Object[] { sessionId });
        return sessions.size() > 0 ? sessions.get(0) : null;
    }

}
