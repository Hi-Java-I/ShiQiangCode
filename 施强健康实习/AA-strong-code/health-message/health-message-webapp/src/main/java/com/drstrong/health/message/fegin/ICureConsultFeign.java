package com.drstrong.health.message.fegin;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.dto.cure.PhoneConsultCallBackDTO;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.response.cure.ConsultReservationInfoResponse;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 问诊feign
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 17:19 2025/11/17
 * @description ：问诊feign
 */
@FeignClient(name = ServiceNameConstants.CURE)
public interface ICureConsultFeign {

    @PostMapping("/cure/consult/phone/consult/callback")
    Result<Boolean> phoneConsultCallback(@RequestBody PhoneConsultCallBackDTO phoneConsultCallbackDTO);

    @GetMapping("/cure/inner/consult/getConsultReservationInfoByConsultId")
    @ApiOperation("查询电话咨询详情")
    Result<ConsultReservationInfoResponse> getConsultReservationInfoByConsultId(@RequestParam("consultId") Long consultId);

}
