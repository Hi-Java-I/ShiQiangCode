package com.drstrong.health.cure.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.request.cure.*;
import com.drstrong.health.common.response.cure.HospitalBranchInfoResponse;
import com.drstrong.health.common.response.cure.HospitalClinicScheduleResponse;
import com.drstrong.health.common.response.cure.HospitalMedicalRecordResponse;
import com.drstrong.health.common.response.cure.HospitalPatientInfoResult;
import com.drstrong.health.cure.feign.HospitalAppointmentFeign;
import com.drstrong.health.cure.service.HospitalAppointmentService;
import com.drstrong.health.cure.service.ICureReserveDetailOrderService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @Author: zsy
 * @Date: 2024/12/7 16:51
 */
@Slf4j
@Service
public class HospitalAppointmentServiceImpl implements HospitalAppointmentService {
    @Resource
    private HospitalAppointmentFeign hospitalAppointmentFeign;
    @Resource
    private ICureReserveDetailOrderService cureReserveDetailOrderService;
    @Override
    public List<HospitalClinicScheduleResponse> getClinicSchedule(HospitalClinicScheduleRequest req) {
        return hospitalAppointmentFeign.getClinicSchedule(req).getDate();
    }

    @Override
    public List<HospitalMedicalRecordResponse> getOfficeMedicalRecord(HospitalMedicalRecordRequest req,Long hospitalId) {
        List<HospitalBranchInfoResponse> list = cureReserveDetailOrderService.getHospitalSubBrachInfo(hospitalId);
        if (CollectionUtil.isEmpty(list) || Objects.isNull(list.get(0).getSubBranchId()) || StringUtils.isEmpty(list.get(0).getStrategyTypeCode())) {
            return Lists.newArrayList();
        }
        req.setHead(cureReserveDetailOrderService.getHeadByHospitalBranchId(list.get(0).getSubBranchId()));
        return hospitalAppointmentFeign.getOfficeMedicalRecord(req).getMedicalRecords();
    }

}
