package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DoctorCharge;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IDoctorChargeDao;

/**
 * 医生诊费设置持久化实现
 * @author Amber
 * @since 1.0.0
 */
@Repository
public class DoctorChargeDaoImpl extends DefaultBaseDaoImpl<DoctorCharge,Long> implements IDoctorChargeDao {

    @Override
    public DoctorCharge getCharge(Long doctorId, int type) {
        String hql = "FROM DoctorCharge where doctorId = ? and chargeType = ?";
        List<DoctorCharge> charges = find(hql, doctorId, type);
        return charges.size() > 0 ? charges.get(0) : null;
    }

    @Override
    public List<DoctorCharge> getChargeList(Set<Long> drids, int type) {
        if (drids != null && drids.size() > 0) {
            String idsStr = drids.toString();
            String hql = "FROM DoctorCharge where doctorId in (" + idsStr.substring(1, idsStr.length() - 1) + ") AND chargeType =" + type;
            List<DoctorCharge> charges = super.find(hql);
            return charges;
        }
        return null;
    }

    @Override
    public Map<Long, DoctorCharge> getChargeMap(List<Long> doctorIdList, int type) {
        Map<Long, DoctorCharge> chargeMap = new HashMap<>();
        String drIds = StringUtil.convertListToStr(doctorIdList);
        if (StringUtils.isNotEmpty(drIds)) {
            String hql = " FROM DoctorCharge WHERE doctorId IN (" + drIds + ") and chargeType = ?";
            List<DoctorCharge> charges = super.find(hql, new Object[] { type });
            for (DoctorCharge charge : charges) {
                chargeMap.put(charge.getDoctorId(), charge);
            }
        }
        return chargeMap;
    }
}
