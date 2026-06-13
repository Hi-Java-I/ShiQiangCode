package com.drstrong.health.user.api;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.constants.ServiceConstant;
import com.drstrong.health.user.vo.treaturer.TreasurerVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * huangpeng
 * 2023/7/27 17:08
 */
@FeignClient(name = ServiceConstant.SERVICE_NAME, path = "/user/treasurer")
@Api(tags = "财务人员账号相关的API")
public interface TreasurerFacade {

    @ApiOperation(value = "添加财务人员账号", httpMethod = "GET")
    @GetMapping("/add")
    Result<Void> add(@RequestParam("erpId") String erpId, @RequestParam(value = "accountStatus", defaultValue = "1") Integer accountStatus);

    @PostMapping("/select-by-erp-id")
    @ApiOperation(value = "根据erpId获取财务人员")
    Result<TreasurerVO> selectByErpId(@RequestParam("erpId") String erpId);

    @GetMapping("/select-treasurer-user-info")
    @ApiOperation(value = "根据token获取财务人员")
    Result<TreasurerVO> selectTreasurerUserInfo();

    @GetMapping("/select-treasurer-user-info/ucUserId")
    @ApiOperation(value = "根据token获取财务人员 根据ucUserId")
    Result<TreasurerVO> selectTreasurerUserInfoByUcUserId(@RequestParam("ucUserId") Long ucUserId);

}
