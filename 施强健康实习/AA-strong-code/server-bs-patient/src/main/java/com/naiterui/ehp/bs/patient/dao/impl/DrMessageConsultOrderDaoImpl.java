package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.Date;
import java.util.List;

import org.hibernate.NonUniqueResultException;
import org.hibernate.criterion.DetachedCriteria;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrMessageConsultOrder;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IDrMessageConsultOrderDao;

@Repository
public class DrMessageConsultOrderDaoImpl extends DefaultBaseDaoImpl<DrMessageConsultOrder,Long> implements IDrMessageConsultOrderDao {
    @Override
    public void saveOrUpdate(DrMessageConsultOrder consultOrder) {
        if (consultOrder.getId() == null) {
            consultOrder.setCreatedAt(new Date());
            consultOrder.setCreatedBy("system");
            consultOrder.setChangedAt(new Date());
            consultOrder.setChangedBy("system");
        } else {
            consultOrder.setChangedAt(new Date());
            consultOrder.setChangedBy("system");
        }
        super.saveOrUpdate(consultOrder);
    }

    @Override
    public DrMessageConsultOrder findByPatientAndDoctorAndPayStatus(Long patientId, Long doctorId, Integer payStatus) {
        String hql = "from DrMessageConsultOrder where patientId=? and doctorId=? and payStatus=?";
        List<DrMessageConsultOrder> list = super.find(hql, new Object[] { patientId, doctorId, payStatus });
        int size = list.size();
        if (size == 1) {
            return list.get(0);
        } else if (size > 1) {
            throw new NonUniqueResultException(size);
        } else {
            return null;
        }
    }


    @Override
    public DrMessageConsultOrder findByPatientAndDoctorAndPayStatusAndStatus(Long patientId, Long doctorId, Integer payStatus, Integer status) {
        String hql = "from DrMessageConsultOrder where patientId=? and doctorId=? and payStatus=? and status=?";
        List<DrMessageConsultOrder> list = super.find(hql, new Object[] { patientId, doctorId, payStatus, status });
        int size = list.size();
        if (size == 1) {
            return list.get(0);
        } else if (size > 1) {
            throw new NonUniqueResultException(size);
        } else {
            return null;
        }
    }

    @Override
    public DrMessageConsultOrder findByPatientAndDoctorAndStatus(Long patientId, Long doctorId, Integer status){
        String hql = "from DrMessageConsultOrder where patientId=? and doctorId=? and status=?";
        List<DrMessageConsultOrder> list = super.find(hql, new Object[] { patientId, doctorId, status });
        int size = list.size();
        if (size == 1) {
            return list.get(0);
        } else if (size > 1) {
            throw new NonUniqueResultException(size);
        } else {
            return null;
        }
    }


    @Override
    public DrMessageConsultOrder findOrderByPatientAndDoctorAndConsultSessionStatus(Long patientId, Long doctorId, Integer consultSessionStatus) {
        String hql = "from DrMessageConsultOrder where patientId=? and doctorId=? and consultSessionStatus=?";
        List<DrMessageConsultOrder> list = super.find(hql, new Object[] { patientId, doctorId, consultSessionStatus });
        return list != null && list.size() > 0 ? list.get(0) : null;
    }

    @Override
    public DrMessageConsultOrder findMessageConsultOrderByOrderSn(String orderSn) {
        String hql = "from DrMessageConsultOrder where orderSn = ?";
        List<DrMessageConsultOrder> list = super.find(hql, new Object[] { orderSn });
        return list != null && list.size() > 0 ? list.get(0) : null;
    }

    @Override
    public DrMessageConsultOrder getBySessionId(Long patientId, Long doctorId, String sessionId) {
        DetachedCriteria detachedCriteria = super.createDetachedCriteria();

        // 患者ID
        detachedCriteria.add(Restrictions.eq("patientId", patientId));

        // 医生ID
        detachedCriteria.add(Restrictions.eq("doctorId", doctorId));
        detachedCriteria.add(Restrictions.eq("sessionId", sessionId));

        return super.findByCriteriaUnique(detachedCriteria);
    }

}
