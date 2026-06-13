package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.List;


import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.education.EduAnalysis;
import com.naiterui.ehp.bp.domain.education.EduInfo;
import com.naiterui.common.repository.hibernate.CompatibleBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IEduDao;

@Repository
public class EduDaoImpl extends CompatibleBaseDaoImpl<EduAnalysis,Long> implements IEduDao {

    @Override
    public EduAnalysis getEduAnalysis(Long eduId, Long doctorId, String messageId) {
        String hql = " from EduAnalysis where eduId=? and doctorId=? and messageId=? ";
        List<EduAnalysis> list = super.findForAny(hql, new Object[] { eduId, doctorId, messageId });
        if (list != null && list.size() > 0) {
            return list.get(0);
        }
        return null;
    }

    @Override
    public EduInfo getEduById(Long eduId) {
        String hql = " from EduInfo where id=? ";
        List<EduInfo> list = super.findForAny(hql, new Object[] { eduId });
        if (list != null && list.size() > 0) {
            return list.get(0);
        }
        return null;
    }

}
