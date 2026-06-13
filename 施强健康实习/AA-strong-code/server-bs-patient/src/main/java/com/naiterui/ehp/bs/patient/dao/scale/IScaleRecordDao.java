package com.naiterui.ehp.bs.patient.dao.scale;

import java.util.Map;
import java.util.Set;

import com.naiterui.ehp.bp.domain.scale.ScaleRecord;
import com.naiterui.common.repository.hibernate.IEntityDao;

/**
 * 量表记录Dao
 * @author mudou
 * @since 2.8.0
 */
public interface IScaleRecordDao extends IEntityDao<ScaleRecord,Long> {

    /**
     * 根据id加锁获取量表记录
     * @param scaleId
     * @return
     */
    ScaleRecord getScaleByLock(Long scaleId);

    /**
     * 根据id集合，获取量表详情
     * @param scaleIdSet 量表id集合
     * @return
     */
    Map<Long, ScaleRecord> getScaleMapByIds(Set<Long> scaleIdSet);
}
