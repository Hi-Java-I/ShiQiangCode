package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrVisitRecord;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.common.repository.page.Page;
import com.naiterui.ehp.bs.doctor.dao.IDrVisitRecordDao;

@Repository
public class DrVisitRecordDaoImpl extends DefaultBaseDaoImpl<DrVisitRecord, Long> implements IDrVisitRecordDao {

    @Override
    public Page<DrVisitRecord> getVisitList(Long doctorId, int pageNo, int pageSize) {
        String hql = " from DrVisitRecord where doctorId = ? order by createdAt DESC ";
        Page<DrVisitRecord> pagedList = super.pagedQuery(hql, pageNo, pageSize, doctorId);
        return pagedList;
    }

    @Override
    public DrVisitRecord getVisitDetailsById(Long visitId) {
        return super.get(visitId);
    }

    @Override
    public Long saveVisitRecord(DrVisitRecord record) {
        return super.save(record);
    }

    @Override
    public Long getVisitRecordCount(Long doctorId, Long orderId) {
        String hql = " from DrVisitRecord where doctorId = ? and orderId = ? ";
        return super.getCount(hql, doctorId, orderId);
    }

    /*
     * 根据医生id、订单id获取随访记录 
     * IDrVisitRecordDao.getByDoctorPointId()
     */
    @Override
    public DrVisitRecord getByDoctorPointId(Long doctorId, Long orderId) {

        String queryHql = " from DrVisitRecord where doctorId = ? and orderId = ? ";
        List<DrVisitRecord> recordList = super.find(queryHql, doctorId, orderId);
        if (null == recordList || recordList.isEmpty()) {
            return null;
        }
        return recordList.get(0);
    }

}
