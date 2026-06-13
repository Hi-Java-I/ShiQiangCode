package com.naiterui.ehp.bs.recommend.dao.impl;

import com.google.common.collect.Lists;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.recommend.bean.DrHealthPrescription;
import com.naiterui.ehp.bs.recommend.dao.IDrHealthPrescriptionDao;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class DrHealthPrescriptionDaoImpl extends DefaultBaseDaoImpl<DrHealthPrescription, Long> implements IDrHealthPrescriptionDao {

    @Override
    public DrHealthPrescription getHealthRecomById(Long id) {
        List<DrHealthPrescription> medicationRecoms = super.find("from DrHealthPrescription where id=?", id);
        if (null != medicationRecoms && medicationRecoms.size() > 0) {
            return medicationRecoms.get(0);
        }
        return null;
    }

    @Override
    public DrHealthPrescription getHealthRecomBysessionId(String id) {
        List<DrHealthPrescription> medicationRecoms = super.find("from DrHealthPrescription where session_id =?", id);
        if (null != medicationRecoms && medicationRecoms.size() > 0) {
            return medicationRecoms.get(0);
        }
        return null;
    }

    @Override
    public DrHealthPrescription getHealthRecomBySerialNumber(String serialNumber) {
        List<DrHealthPrescription> medicationRecoms = super.find("from DrHealthPrescription where serial_number =?", serialNumber);
        if (null != medicationRecoms && medicationRecoms.size() > 0) {
            return medicationRecoms.get(0);
        }
        return null;
    }

    @Override
    public List<DrHealthPrescription> getHealthRecomByIds(List<Long> ids) {
        if (null != ids && !ids.isEmpty()) {
            String idsStr = StringUtil.convertCollection(ids);
            return super.find("from DrHealthPrescription where id in (" + idsStr + ")");
        }
        return Lists.newArrayList();
    }
}
