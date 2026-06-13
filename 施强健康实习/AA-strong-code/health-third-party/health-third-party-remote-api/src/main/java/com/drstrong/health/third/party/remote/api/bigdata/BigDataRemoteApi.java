package com.drstrong.health.third.party.remote.api.bigdata;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.third.party.model.bigdata.request.ServiceDoctorRequest;
import com.drstrong.health.third.party.model.bigdata.response.DaServiceDoctorResponse;
import com.drstrong.health.third.party.model.bigdata.response.DoctorServicePatientResponse;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @author zhangzhenwu@cnstrong.cn
 * @since 2023/10/31
 */
@Api(tags = "调用大数据API")
@FeignClient(name = ServiceNameConstants.HEALTH_THIRD_PARTY, path = "/inner/bigdata")
public interface BigDataRemoteApi {


    @ApiOperation(value = "查询健管服务医生", notes = "查询健管服务医生", httpMethod = "POST")
    @PostMapping("/queryServiceDoctorAssistant")
    CommonResponse<List<DaServiceDoctorResponse>> queryServiceDoctorAssistant(@RequestBody ServiceDoctorRequest request);


    @ApiOperation(value = "查询医生服务患者", notes = "查询医生服务患者", httpMethod = "POST")
    @PostMapping("/queryServicePatientDetail")
    CommonResponse<List<DoctorServicePatientResponse>> queryServicePatientDetail(@RequestBody ServiceDoctorRequest request);
}
