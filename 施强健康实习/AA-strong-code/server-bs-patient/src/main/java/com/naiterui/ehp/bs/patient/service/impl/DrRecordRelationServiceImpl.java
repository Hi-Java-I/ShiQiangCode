package com.naiterui.ehp.bs.patient.service.impl;

import com.naiterui.ehp.bs.patient.mapper.DrRecordRelationMapper;
import com.naiterui.ehp.bs.patient.service.IDrRecordRelationService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

@Service
public class DrRecordRelationServiceImpl implements IDrRecordRelationService {
    @Resource
    private DrRecordRelationMapper drRecordRelationMapper;

    @Override
    public Integer selectAgencyIdByDoctorId(Long doctorId) {
        return null != doctorId ? drRecordRelationMapper.selectAgencyIdByDoctorId(doctorId) : null;
    }
}
