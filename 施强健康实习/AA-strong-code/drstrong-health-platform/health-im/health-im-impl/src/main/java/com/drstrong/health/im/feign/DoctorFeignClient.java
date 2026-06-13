package com.drstrong.health.im.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.request.cooperation.DoctorCooperationInfoRequest;
import com.drstrong.health.common.response.cooperation.DoctorCooperationInfoResponse;
import com.naiterui.ehp.bp.support.config.FeignConfiguration;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

/**
 * @author gaoliangliang
 * @date 2019-06-24 14:57
 * @since 1.0.0
 */
@FeignClient(name = ServiceNameConstants.DOCTOR, configuration = FeignConfiguration.class)
public interface DoctorFeignClient {

    @PostMapping("inner/cooperation/hospital/getCooperationInfoByDoctorIds")
    Map<Long, List<DoctorCooperationInfoResponse>> getCooperationInfoByDoctorIds(@RequestBody DoctorCooperationInfoRequest doctorCooperationInfoRequest);
}
