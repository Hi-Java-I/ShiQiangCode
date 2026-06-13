package com.naiterui.ehp.bs.doctor.dao.impl;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.domain.OcrIdentify;
import com.naiterui.ehp.bs.doctor.dao.IOcrIdentifyDao;

import org.springframework.stereotype.Repository;

@Repository
public class OcrIdentifyDaoImpl extends DefaultBaseDaoImpl<OcrIdentify,Long> implements IOcrIdentifyDao {

    @Override
    public OcrIdentify findOcrIdentifyByDoctorId(Long doctorId) {
        return super.findOne("FROM OcrIdentify WHERE doctorId=? ", doctorId);
    }
}
