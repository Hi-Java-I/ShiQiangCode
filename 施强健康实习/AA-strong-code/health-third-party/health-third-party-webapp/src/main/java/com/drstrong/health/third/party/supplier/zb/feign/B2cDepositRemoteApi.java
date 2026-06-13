package com.drstrong.health.third.party.supplier.zb.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.third.party.model.supplier.zb.dto.SaveZbRequestDTO;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2023/6/25 10:20
 */
@FeignClient(name = ServiceNameConstants.B2C)
public interface B2cDepositRemoteApi {
    @ApiOperation(value = "保存中宝请求信息")
    @PostMapping("/inner/cms/pharmacy/saveDepositReqInfo")
    Result<Void> saveDepositReqInfo(@RequestBody SaveZbRequestDTO saveZbRequestDTO);
}
