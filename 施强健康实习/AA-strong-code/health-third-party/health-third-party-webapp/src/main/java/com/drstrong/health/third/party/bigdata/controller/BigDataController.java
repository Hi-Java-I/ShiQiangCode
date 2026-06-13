package com.drstrong.health.third.party.bigdata.controller;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.third.party.bigdata.service.IBigDataService;
import com.drstrong.health.third.party.model.bigdata.request.ServiceDoctorRequest;
import com.drstrong.health.third.party.model.bigdata.response.DaServiceDoctorResponse;
import com.drstrong.health.third.party.model.bigdata.response.DoctorServicePatientResponse;
import com.drstrong.health.third.party.remote.api.bigdata.BigDataRemoteApi;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;


/**
 * @author zhagnzhenwu@cnstrong.cn
 * @data 2023/11/01 11:28
 */
@RestController
@RequestMapping("/inner/bigdata")
@Slf4j
public class BigDataController implements BigDataRemoteApi {

    @Resource
    private IBigDataService bigDataService;

    @Override
    @PostMapping("/queryServiceDoctorAssistant")
    public CommonResponse<List<DaServiceDoctorResponse>> queryServiceDoctorAssistant(ServiceDoctorRequest request) {
        return bigDataService.queryServiceDoctorAssistant(request);
    }

    @Override
    @PostMapping("/queryServicePatientDetail")
    public CommonResponse<List<DoctorServicePatientResponse>> queryServicePatientDetail(ServiceDoctorRequest request) {
        return bigDataService.queryServicePatientDetail(request);
    }
}
