package com.drstrong.health.im.remote;

import com.drstrong.health.common.request.cooperation.DoctorCooperationInfoRequest;
import com.drstrong.health.common.response.cooperation.DoctorCooperationInfoResponse;
import com.drstrong.health.im.feign.DoctorFeignClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/6/28 16:43
 */
@Component
@Slf4j
public class DoctorFeignRemotePlus {
    @Autowired
    private DoctorFeignClient doctorFeignClient;

    public Map<Long, List<DoctorCooperationInfoResponse>> getCooperationInfoByDoctorIds(DoctorCooperationInfoRequest doctorCooperationInfoRequest) {
        Map<Long, List<DoctorCooperationInfoResponse>> result = new HashMap<>();
        try {
            result = doctorFeignClient.getCooperationInfoByDoctorIds(doctorCooperationInfoRequest);
        } catch (Exception e) {
            log.error("获取医生合作信息异常", e);
        }
        return result;
    }

}
