package com.drstrong.health.cure.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.EventUser;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.bd.BdAccompanySaveReq;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = ServiceNameConstants.ASSISTANT)
public interface IAdAssistantFeignClient {

    @ApiOperation("根据医生信息查询关联BD的组织架构信息")
    @GetMapping("/inner/assistant/getAllBdAndLeaderInfoByDoctorInfo")
    Result<List<EventUser>> getAllBdAndLeaderInfoByDoctorInfo(@RequestParam(value = "doctorId") Long doctorId);

    @ApiOperation("医生端/患者端IM补充诊疗记录确认线下复诊时加入陪诊列表")
    @PostMapping("/inner/assistant/confirmVisitDateAddBdAccompany")
    Result<Void> confirmVisitDateAddBdAccompany(@RequestBody BdAccompanySaveReq bdAccompanySaveReq);

}