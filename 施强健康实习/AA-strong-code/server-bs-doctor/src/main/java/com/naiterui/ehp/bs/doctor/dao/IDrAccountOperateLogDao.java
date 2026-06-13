package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bp.domain.DrAccountOperateLog;

/**
 * @author 王泽浩
 * @since 1.0.0
 */
public interface IDrAccountOperateLogDao extends IEntityDao<DrAccountOperateLog, Long> {

    /**
     * 获取医生最后一次审核失败的记录
     * @param doctorId 医生id
     * @return
     */
    DrAccountOperateLog getLastRejected(long doctorId);

}
