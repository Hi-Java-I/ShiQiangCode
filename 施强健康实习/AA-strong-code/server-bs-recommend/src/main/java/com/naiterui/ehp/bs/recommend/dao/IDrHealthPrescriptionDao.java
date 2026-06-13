package com.naiterui.ehp.bs.recommend.dao;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.recommend.bean.DrHealthPrescription;

import java.util.List;

public interface IDrHealthPrescriptionDao extends IEntityDao<DrHealthPrescription, Long> {
    DrHealthPrescription getHealthRecomById(Long id);

    DrHealthPrescription getHealthRecomBysessionId(String id);

    DrHealthPrescription getHealthRecomBySerialNumber(String serialNumber);

    List<DrHealthPrescription> getHealthRecomByIds(List<Long> ids);
}
