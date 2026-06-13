package com.naiterui.ehp.bs.patient.dao.scale.impl;

import java.util.HashMap;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.scale.ScaleRecord;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.scale.IScaleRecordDao;

/**
 * @author mudou
 * @since 2.8.0
 */
@Repository
public class ScaleRecordDaoImpl extends DefaultBaseDaoImpl<ScaleRecord,Long> implements IScaleRecordDao {

    @Override
    public ScaleRecord getScaleByLock(Long scaleId) {
        String hql = "FROM ScaleRecord WHERE id = ?";
        List<ScaleRecord> resultList = super.findByLock(hql, new Object[] { scaleId });
        if (CollectionUtils.isNotEmpty(resultList)) {
            return resultList.get(0);
        }
        return null;
    }

    /**
     * 根据id集合，获取量表详情
     */
    @Override
    public Map<Long, ScaleRecord> getScaleMapByIds(Set<Long> scaleIdSet) {

        Map<Long, ScaleRecord> resultMap = new HashMap<>();
        String scaleIdStr = StringUtil.convertCollection(scaleIdSet);
        if (StringUtils.isBlank(scaleIdStr)) {
            return resultMap;
        }
        String hql = "FROM ScaleRecord WHERE id IN (" + scaleIdStr + ")";
        List<ScaleRecord> scaleRecordList = super.find(hql, new Object[] {});
        if (CollectionUtils.isNotEmpty(scaleRecordList)) {
            for (ScaleRecord scaleRecord : scaleRecordList) {
                resultMap.put(scaleRecord.getId(), scaleRecord);
            }
        }
        return resultMap;
    }
}
