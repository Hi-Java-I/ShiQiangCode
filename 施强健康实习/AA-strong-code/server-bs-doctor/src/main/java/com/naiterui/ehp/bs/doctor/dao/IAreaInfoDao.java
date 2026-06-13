package com.naiterui.ehp.bs.doctor.dao;

import java.util.Map;

import com.naiterui.ehp.bp.domain.AreaInfo;
import com.naiterui.common.repository.hibernate.IEntityDao;

public interface IAreaInfoDao extends IEntityDao<AreaInfo, Long> {

    Map<Number, String> getAreaMap();

}