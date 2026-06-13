package com.naiterui.ehp.bs.patient.dao.scale;

import java.util.Map;
import java.util.Set;

import com.naiterui.ehp.bp.domain.scale.ScaleRemindRecord;
import com.naiterui.common.repository.hibernate.IEntityDao;


/**
 * 量表提醒Dao
 * @author mudou
 * @since 2.8.0
 */
public interface IScaleRemindRecordDao extends IEntityDao<ScaleRemindRecord,Long> {

    /**
     * 根据id集合，获取量表提醒详情
     * @param remindIdSet 量表提醒id集合
     * @return
     */
    Map<Long, ScaleRemindRecord> getRemindMapByIds(Set<Long> remindIdSet);
}
