package com.drstrong.health.third.party.bigdata.service.impl;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.third.party.bigdata.response.BigDataResult;
import com.drstrong.health.third.party.bigdata.service.IBigDataService;
import com.drstrong.health.third.party.bigdata.utils.BigDataRequestUtil;
import com.drstrong.health.third.party.model.bigdata.request.ServiceDoctorRequest;
import com.drstrong.health.third.party.model.bigdata.response.DaServiceDoctorResponse;
import com.drstrong.health.third.party.model.bigdata.response.DoctorServicePatientResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;


/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2023/11/01
 */
@Service
@Slf4j
public class BigDataServiceImpl implements IBigDataService {

    @Resource
    private BigDataRequestUtil requestUtil;

    @Override
    public CommonResponse<List<DaServiceDoctorResponse>> queryServiceDoctorAssistant(ServiceDoctorRequest request) {
        BigDataResult<List<DaServiceDoctorResponse>> result = requestUtil.queryServiceDoctorAssistant(request);
        return CommonResponse.success(result.getData());
    }

    @Override
    public CommonResponse<List<DoctorServicePatientResponse>> queryServicePatientDetail(ServiceDoctorRequest request) {
        BigDataResult<List<DoctorServicePatientResponse>> result = requestUtil.queryServicePatientDetail(request);
        return CommonResponse.success(result.getData());
    }
}
