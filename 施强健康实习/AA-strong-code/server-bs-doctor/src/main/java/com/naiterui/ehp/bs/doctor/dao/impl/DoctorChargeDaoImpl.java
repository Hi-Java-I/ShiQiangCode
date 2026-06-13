package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.naiterui.ehp.bp.utils.lang.StringUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DoctorCharge;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IDoctorChargeDao;

/**
 * 医生收费信息持久层接口实现
 * @author Amber
 * @since 1.0.0
 */
@Repository
public class DoctorChargeDaoImpl extends DefaultBaseDaoImpl<DoctorCharge, Long> implements IDoctorChargeDao {

    @Override
    public Map<Integer, DoctorCharge> getDoctorCharges(Long doctorId) {
        Map<Integer, DoctorCharge> chargeMap = new HashMap<>();
        String hql = "FROM DoctorCharge where doctorId = ?";
        List<DoctorCharge> charges = this.find(hql, doctorId);
        // TODO: 确定find不会返回null？
        for (DoctorCharge doctorCharge : charges) {
            // 转map
            chargeMap.put(doctorCharge.getChargeType(), doctorCharge);
        }
        return chargeMap;
    }

    @Override
    public DoctorCharge getDoctorChargeByType(Long doctorId, int type) {
        String hql = "FROM DoctorCharge where doctorId = ? and chargeType = ?";
        List<DoctorCharge> charges = this.find(hql, doctorId, type);
        return charges.size() == 0 ? null : charges.get(0);
    }

    /**
     * 获取指定医生开通服务信息集合
     *
     * @param doctorIdList 医生id列表
     * @param type         收费服务类型（1：图文；2：电话；4：视频）
     * @return
     */
    @Override
    public Map<Long, DoctorCharge> getChargeMap(List<Long> doctorIdList, int type) {
        Map<Long, DoctorCharge> chargeMap = new HashMap<>();
        String drIds = StringUtil.convertListToStr(doctorIdList);
        if (StringUtils.isNotEmpty(drIds)) {
            String hql = " FROM DoctorCharge WHERE doctorId IN (" + drIds + ") and chargeType = ?";
            List<DoctorCharge> charges = super.find(hql, type);
            for (DoctorCharge charge : charges) {
                chargeMap.put(charge.getDoctorId(), charge);
            }
        }
        return chargeMap;
    }

}
