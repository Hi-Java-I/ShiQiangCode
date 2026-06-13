package com.naiterui.ehp.bs.patient.dao.qrcode.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.qrcode.IDoctorCustomQrcodeStrategyDetailDao;
import com.naiterui.ehp.bs.patient.domain.qrcode.DoctorCustomQrcodeStrategyDetail;
import com.naiterui.ehp.bs.patient.utils.constants.PatientConstant;

/**
 * 医生自定义二维码策略明细持久化实现层

 * @date 2018/11/20 15:10
 * @since 2.7.1
 */
@Repository
public class DoctorCustomQrcodeDaoStrategyDetailImpl extends DefaultBaseDaoImpl<DoctorCustomQrcodeStrategyDetail, Long> implements IDoctorCustomQrcodeStrategyDetailDao {
    @Override
    public List<DoctorCustomQrcodeStrategyDetail> getByStrategyId(Long strategyId) {
        String hql = "FROM DoctorCustomQrcodeStrategyDetail WHERE strategyId = ? AND available = ?";
        List<DoctorCustomQrcodeStrategyDetail> list = super.find(hql, strategyId, PatientConstant.AVAILABLE_VALID);
        return list;
    }

    @Override
    public List<DoctorCustomQrcodeStrategyDetail> getByStrategyIdSet(Set strategyIdSet) {
        String hql = "FROM DoctorCustomQrcodeStrategyDetail WHERE strategyId in (:strategyIdSet) AND available = " + PatientConstant.AVAILABLE_VALID;
        Map<String, Set> params = new HashMap<>();
        params.put("strategyIdSet", strategyIdSet);
        List<DoctorCustomQrcodeStrategyDetail> list = super.find(hql, params);
        return list;
    }
}
