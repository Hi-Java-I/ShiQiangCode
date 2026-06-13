/**
 * 
 */
package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.ehp.bp.domain.DrSignContinuousRecord;
import com.naiterui.common.repository.hibernate.IEntityDao;

/**
 * 医生最后连续签到日期记录持久层接口
 * @author guoyongxiang
 * @since 2.8.0
 */
public interface IDrSignContinuousRecordDao extends IEntityDao<DrSignContinuousRecord, Long> {

    /**
     * 获取医生最后签到记录
     * IDrSignContinuousRecordDao.getRecordByDoctorId()
     * @Author guoyongxiang
     * @Date 2017年6月15日
     * @since 2.8.0
     * @param doctorId
     * @return
     */
    DrSignContinuousRecord getRecordByDoctorId(Long doctorId);

    
    /**
     * 更新最后连续签到日期
     * IDrSignContinuousRecordDao.updateLastContinuousRecord()
     * @Author guoyongxiang
     * @Date 2017年6月15日
     * @since 2.8.0
     * @param record
     */
    void updateLastContinuousRecord(DrSignContinuousRecord record);

}
