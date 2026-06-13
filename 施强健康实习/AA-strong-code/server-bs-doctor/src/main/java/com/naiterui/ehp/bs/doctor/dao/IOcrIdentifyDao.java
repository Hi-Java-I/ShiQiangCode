package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.doctor.domain.OcrIdentify;

public interface IOcrIdentifyDao extends IEntityDao<OcrIdentify,Long> {

    /**
     * 根据医生id获取ocr识别
     *
     * @param doctorId
     * @return
     */
    OcrIdentify findOcrIdentifyByDoctorId(Long doctorId);
}
