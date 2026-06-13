package com.drstrong.health.third.party.bigdata.service;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.third.party.model.bigdata.request.ServiceDoctorRequest;
import com.drstrong.health.third.party.model.bigdata.response.DaServiceDoctorResponse;
import com.drstrong.health.third.party.model.bigdata.response.DoctorServicePatientResponse;

import java.util.List;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2023/11/01
 */
public interface IBigDataService {


    /**
     * 查询健管服务医生
     *
     * @param request
     * @return
     */
    CommonResponse<List<DaServiceDoctorResponse>> queryServiceDoctorAssistant(ServiceDoctorRequest request);


    /**
     * 查询医生服务患者明细
     *
     * @param request
     * @return
     */
    CommonResponse<List<DoctorServicePatientResponse>> queryServicePatientDetail(ServiceDoctorRequest request);

}
