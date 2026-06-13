package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.AreaInfo;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IAreaInfoDao;

@Repository
public class AreaInfoDaoImpl extends DefaultBaseDaoImpl<AreaInfo, Long> implements IAreaInfoDao {

    @Override
    public Map<Number, String> getAreaMap() {
        List<AreaInfo> areaList = super.loadAll();
        Map<Number, String> areaMap = new HashMap<>();
        if (null != areaList && !areaList.isEmpty()) {
            for (AreaInfo areaInfo : areaList) {
                Long key = areaInfo.getId();
                String value = areaInfo.getAreaName();
                areaMap.put(key, value);
            }
        }
        return areaMap;
    }

}
