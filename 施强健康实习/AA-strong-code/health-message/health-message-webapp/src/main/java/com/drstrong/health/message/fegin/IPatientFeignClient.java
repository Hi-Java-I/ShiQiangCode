package com.drstrong.health.message.fegin;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.response.patient.PrePatientResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * patient服务调用
 *
 * @author gujiadi@cnstrong.cn
 * @date 2021/12/29
 */
@FeignClient(name = ServiceNameConstants.PATIENT)
public interface IPatientFeignClient {

    @GetMapping("inner/access/appRefresh")
    String appRefreshAccessToken(@RequestParam("appId") String appId, @RequestParam("appSecret") String appSecret);


    @GetMapping("accesstoken/getByAppIdAndSecret")
    Result<String> getByAppIdAndSecret(@RequestParam("appId") String appId, @RequestParam("appSecret") String appSecret);


    @GetMapping("/prePatient/get-by-id")
    Result<PrePatientResponse> getPrePatientById(@RequestParam("id") Long id);

    @GetMapping("/prePatient/get-by-phone")
    Result<PrePatientResponse> getPrePatientByPhone(@RequestParam("phone") String phone);
}
