package com.drstrong.health.order.feign;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.response.TreatmentServiceFeeSettingLogResponse;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "health-cure")
public interface ICureFeignClient {

    /**
     * 物流订单签收时，为处方创建定时任务发送复诊提醒
     *
     * @param orderId 订单id
     * @param recomId 处方id
     * @param recomType 处方类型
     * @return {@link CommonResponse <Void>}
     * @author lx
     * @date 2021/12/10 16:14
     */
    @PostMapping("cure/re-consult-remind/logistics/receive")
    CommonResponse<Void> createTaskForSignedOrder(@RequestParam(value = "orderId") Long orderId,
                                                  @RequestParam(value = "recomId") Long recomId,
                                                  @RequestParam(value = "recomType", required = false) Integer recomType);

    @PostMapping("/treatment-service-fee-setting-log/inner/getByParentSnList")
    @ApiOperation(value = "根据联合处方编号查询", httpMethod = "POST")
     Result<List<TreatmentServiceFeeSettingLogResponse>> getByParentSnList(@RequestBody List<String> parentSnList);

}
