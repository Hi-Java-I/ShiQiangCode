package com.naiterui.ehp.bs.recommend.service.impl;

import com.naiterui.ehp.bp.constants.AgencyEnum;
import com.naiterui.ehp.bp.domain.record.DrRecordRelation;
import com.naiterui.ehp.bs.recommend.mapper.ICmsRecordAgencyDao;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Slf4j
@Service
public class CmsRecordAgencyImpl {

    @Autowired
    private ICmsRecordAgencyDao iCmsRecordAgencyDao;


    public Integer getDoctorAgencyId(Long doctorId){
        //查询医生备案医院
        DrRecordRelation drRecordRelation = iCmsRecordAgencyDao.selectRecordAgencyByDoctorId(doctorId);
        return Optional.ofNullable(drRecordRelation).map(DrRecordRelation::getAgencyId).orElse(AgencyEnum.TONGLU.getCode());
    }
}
