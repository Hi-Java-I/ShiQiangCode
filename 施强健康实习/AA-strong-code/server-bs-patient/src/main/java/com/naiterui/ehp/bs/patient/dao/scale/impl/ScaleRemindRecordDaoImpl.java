package com.naiterui.ehp.bs.patient.dao.scale.impl;

import java.util.HashMap;

import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.scale.ScaleRemindRecord;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.scale.IScaleRemindRecordDao;

/**
 * @author mudou
 * @since 2.8.0
 */
@Repository
public class ScaleRemindRecordDaoImpl extends DefaultBaseDaoImpl<ScaleRemindRecord,Long> implements IScaleRemindRecordDao {

    /**
     * 根据id集合，获取量表提醒详情
     */
    @Override
    public Map<Long, ScaleRemindRecord> getRemindMapByIds(Set<Long> remindIdSet) {

        Map<Long, ScaleRemindRecord> resultMap = new HashMap<>();
        String remindIdStr = StringUtil.convertCollection(remindIdSet);
        if (StringUtils.isBlank(remindIdStr)) {
            return resultMap;
        }
        String hql = "FROM ScaleRemindRecord WHERE id IN (" + remindIdStr + ")";
        List<ScaleRemindRecord> scaleRecordList = super.find(hql, new Object[] {});
        if (CollectionUtils.isNotEmpty(scaleRecordList)) {
            for (ScaleRemindRecord remindRecord : scaleRecordList) {
                resultMap.put(remindRecord.getId(), remindRecord);
            }
        }
        return resultMap;
    }
}
