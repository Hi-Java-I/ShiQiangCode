package com.drstrong.health.user.api;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;


/**
 * @author zhangzhenwu@cnstrong.cn
 * @data 2024/03/18
 */
@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/user/letao")
@Api(tags = "乐桃用户相关API")
public interface LeTaoUserFacade {

    @ApiOperation("批量获取乐桃用户ID")
    @PostMapping("/mapUserIdsByStaffList")
    Result<Map<String, Long>> mapUserIdsByStaffList(@RequestBody List<String> erpIdList);
}
