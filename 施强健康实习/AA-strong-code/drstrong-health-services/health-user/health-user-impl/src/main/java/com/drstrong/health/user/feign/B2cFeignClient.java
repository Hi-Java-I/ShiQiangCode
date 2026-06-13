package com.drstrong.health.user.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.bd.BdShippingInfoParamVO;
import com.drstrong.health.user.vo.ShippingInfoVO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.Map;

/**
 * @Author Zan
 * @Create 2025/4/27 16:59
 * @ClassName: B2cFeignClient
 * @Description : b2c服务远程接口
 */
@FeignClient(name = ServiceNameConstants.B2C)
public interface B2cFeignClient {

    @ApiOperation(value = "批量获取患者的所有地址")
    @PostMapping("/inner/address/getPatientAddressMap")
    Result<Map<Long, List<ShippingInfoVO>>> getPatientAddressMap(@RequestBody List<Long> ucPatientIdList);

    @ApiOperation(value = "陪诊保存患者地址")
    @PostMapping("/inner/address/saveShippingInfo")
    Result<Void> saveShippingInfo(BdShippingInfoParamVO newAddress);
}
