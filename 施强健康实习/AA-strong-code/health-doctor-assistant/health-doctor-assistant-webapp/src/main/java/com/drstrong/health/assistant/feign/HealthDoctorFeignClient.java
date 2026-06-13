package com.drstrong.health.assistant.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.naiterui.ehp.bp.domain.Doctor;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@FeignClient(name = ServiceNameConstants.DOCTOR)
public interface HealthDoctorFeignClient {

    @GetMapping("/user/bindingCount")
    @ApiOperation("查询医生绑定销售数量")
    @ResponseBody
    Long bindingCount(@RequestParam("doctorId") Long doctorId);

    /**
     * 通过医生id列表查询医生对应的销售用户中心id map<doctorId,usUserId>
     */
    @GetMapping("/user/queryUcUserInfoId")
    @ApiOperation("查询医生绑定的销售")
    @ResponseBody
    Map<Long,Long> queryUcUserInfoId(@RequestParam("doctorIdList") List<Long> doctorIdList);

}
