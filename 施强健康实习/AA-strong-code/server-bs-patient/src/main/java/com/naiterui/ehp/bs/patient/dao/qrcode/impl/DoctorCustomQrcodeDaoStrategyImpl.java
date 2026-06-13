package com.naiterui.ehp.bs.patient.dao.qrcode.impl;

import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.qrcode.IDoctorCustomQrcodeStrategyDao;
import com.naiterui.ehp.bs.patient.domain.qrcode.DoctorCustomQrcodeStrategy;
import com.naiterui.ehp.bs.patient.utils.constants.PatientConstant;

/**
 * 医生自定义二维码策略持久化实现层

 * @date 2018/11/21 14:23
 * @since 2.7.1
 */
@Repository
public class DoctorCustomQrcodeDaoStrategyImpl extends DefaultBaseDaoImpl<DoctorCustomQrcodeStrategy, Long> implements IDoctorCustomQrcodeStrategyDao {
    @Override
    public DoctorCustomQrcodeStrategy getValidById(Long id) {
        String hql = "FROM DoctorCustomQrcodeStrategy WHERE id = ? AND available = ?";
        DoctorCustomQrcodeStrategy strategy = super.findOne(hql, id, PatientConstant.AVAILABLE_VALID);
        return strategy;
    }
}
