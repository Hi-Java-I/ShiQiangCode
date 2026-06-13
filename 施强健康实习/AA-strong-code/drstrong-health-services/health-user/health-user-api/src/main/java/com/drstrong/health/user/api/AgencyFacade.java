package com.drstrong.health.user.api;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.vo.AgencyVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * @ClassName: AgencyFacade
 * @Author:fant
 * @Description: agency相关的数据查询
 * @Date:Create in 15:09 2022/9/20
 * @version: v1.0临税
 */
@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/user/agency")
@Api(tags = "机构相关的API")
public interface AgencyFacade {

    @ApiOperation(value = "查询当前未失效的所有的机构信息", notes = "查询当前未失效的所有的机构信息", httpMethod = "GET")
    @GetMapping("/select-all")
    Result<List<AgencyVO>> getAllAgency();

}
