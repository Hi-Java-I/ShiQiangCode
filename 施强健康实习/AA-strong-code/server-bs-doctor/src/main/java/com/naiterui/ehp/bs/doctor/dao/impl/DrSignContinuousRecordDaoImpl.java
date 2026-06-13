/**
 * 
 */
package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrSignContinuousRecord;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IDrSignContinuousRecordDao;

/**
 * @author guoyongxiang
 * @since 2.8.0
 */
@Repository
public class DrSignContinuousRecordDaoImpl extends DefaultBaseDaoImpl<DrSignContinuousRecord, Long> implements IDrSignContinuousRecordDao {

    /**
     * @Author guoyongxiang
     * @Date 2017年6月15日
     * @since 2.8.0
     * @param doctorId
     * @return
     * @see IDrSignContinuousRecordDao#getRecordByDoctorId(java.lang.Long)
     */
    @Override
    public DrSignContinuousRecord getRecordByDoctorId(Long doctorId) {
        List<DrSignContinuousRecord> list = super.find("from DrSignContinuousRecord where doctorId=?", doctorId);
        if (list != null && list.size() > 0) {
            return list.get(0);
        }
        return null;
    }

    /**
     * @Author guoyongxiang
     * @Date 2017年6月15日
     * @since 2.8.0
     * @param record
     * @see IDrSignContinuousRecordDao#updateLastContinuousRecord(DrSignContinuousRecord)
     */
    @Override
    public void updateLastContinuousRecord(DrSignContinuousRecord record) {
        super.saveOrUpdate(record);
    }

}
