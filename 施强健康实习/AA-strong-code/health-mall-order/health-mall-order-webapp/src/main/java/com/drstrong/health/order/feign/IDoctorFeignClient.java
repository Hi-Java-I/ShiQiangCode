package com.drstrong.health.order.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.naiterui.ehp.bp.bo.doctor.DoctorCityInfo;
import com.naiterui.ehp.bp.bo.recommend.OrderRecommendBO;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;


@FeignClient(name = ServiceNameConstants.DOCTOR)
public interface IDoctorFeignClient {


    @PostMapping("/inner/survey/order/receive/send")
    void orderReceiveSend(@RequestBody OrderRecommendBO orderRecommend);

    @GetMapping("/inner/doctor/isBindMedicalCode")
    Result<Boolean> isBindMedicalCode(@RequestParam("doctorId") Long doctorId);

    /**
     * 根据医生id 获取所属医院的id和城市信息
     */
    @GetMapping("/inner/doctor/city/query")
    ResponseVO<DoctorCityInfo> queryDoctorCityInfoById(@RequestParam("doctorId") Long doctorId, @RequestParam("ucDoctorId") Long ucDoctorId);
}
