package com.naiterui.ehp.bs.patient.dao.qrcode.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.qrcode.IDoctorCustomQrcodeDao;
import com.naiterui.ehp.bs.patient.domain.qrcode.DoctorCustomQrcode;
import com.naiterui.ehp.bs.patient.utils.constants.PatientConstant;

/**
 * 医生自定义二维码持久化实现层

 * @date 2018/11/20 14:15
 * @since 2.7.1
 */
@Repository
public class DoctorCustomQrcodeDaoImpl extends DefaultBaseDaoImpl<DoctorCustomQrcode, Long> implements IDoctorCustomQrcodeDao {

    @Override
    public DoctorCustomQrcode getValidById(Long id) {
        String hql = "FROM DoctorCustomQrcode WHERE id = ? AND available = ?";
        DoctorCustomQrcode qrcode = super.findOne(hql, id, PatientConstant.AVAILABLE_VALID);
        return qrcode;
    }

    @Override
    public DoctorCustomQrcode getPrivateQrcodeByDoctorId(Long doctorId) {
        String hql = "FROM DoctorCustomQrcode WHERE doctorId = ? AND qrcodeType = ? AND available = ?";
        DoctorCustomQrcode qrcode = super.findOne(hql, doctorId, PatientConstant.QRCODE_SOURCE_INVITE, PatientConstant.AVAILABLE_VALID);
        return qrcode;
    }

    @Override
    public List<DoctorCustomQrcode> getAllPrivateQrcodeWithUnfixedStrategy() {
        String hql = "SELECT qrcode FROM DoctorCustomQrcode qrcode,DoctorCustomQrcodeStrategy strategy WHERE qrcode.strageId = strategy.id AND  " +
                "qrcode.qrcodeType = ? AND qrcode.available = ? AND strategy.frequency = ?";
        List<DoctorCustomQrcode> qrcodeList = super.find(hql, PatientConstant.QRCODE_SOURCE_INVITE, PatientConstant.AVAILABLE_VALID,
                PatientConstant.QRCODE_FREQUENCY_UNFIXED_CYCLE);
        return qrcodeList;
    }
}
