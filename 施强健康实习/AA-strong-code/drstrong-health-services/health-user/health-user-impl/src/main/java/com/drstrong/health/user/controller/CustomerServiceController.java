package com.drstrong.health.user.controller;

import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.properties.customerservice.CustomerServiceProperties;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/11/10 15:15
 */
@Api(tags = "客服相关")
@Slf4j
@Validated
@RestController
@RequestMapping("/customer/service")
public class CustomerServiceController {

    @Resource
    private CustomerServiceProperties customerServiceProperties;

    @GetMapping({"/getMobile"})
    @ApiOperation("获取客服电话号码")
    Result<String> getMobile() {
        return Result.success(customerServiceProperties.getCustomerServiceMobile(), ResultStatus.SUCCESS.getMessage());
    }
}
