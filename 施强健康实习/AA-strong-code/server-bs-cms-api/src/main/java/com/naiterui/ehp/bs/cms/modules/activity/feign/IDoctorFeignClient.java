package com.naiterui.ehp.bs.cms.modules.activity.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.naiterui.ehp.bp.domain.activity.request.BatchExitGroupRequest;
import com.naiterui.ehp.bp.domain.activity.request.HandleExpiredExitGroupRequest;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author zws
 * 医生服务
 */
@FeignClient(name = ServiceNameConstants.DOCTOR)
public interface IDoctorFeignClient {

    @ApiOperation(value = "批量退出群组", httpMethod = "POST")
    @PostMapping(value = "/inner/activity/group/batchExitGroupByGroupId")
    ResponseVO<Void> batchExitGroupByGroupId(@RequestBody BatchExitGroupRequest request);

    @PostMapping(value = "/inner/activity/group/handleExpiredExitGroup")
    ResponseVO<Void> handleExpiredExitGroup(@RequestBody HandleExpiredExitGroupRequest handleExpiredExitGroupRequest);
}
