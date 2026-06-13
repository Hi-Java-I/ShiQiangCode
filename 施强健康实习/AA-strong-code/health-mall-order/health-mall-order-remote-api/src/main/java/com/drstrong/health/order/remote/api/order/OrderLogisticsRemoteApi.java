package com.drstrong.health.order.remote.api.order;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.model.vo.OrderLogisticsInfoVO;
import com.drstrong.health.order.model.vo.OrderLogisticsVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * @author lsx
 * @projectName health-mall-order
 * @createTime 2022/08/24 17:25
 */
@Api(tags = "订单物流")
@FeignClient(value = "health-mall-order", path = "/inner/order/logistics")
public interface OrderLogisticsRemoteApi {

    @ApiOperation("物流信息查询")
    @GetMapping("/detail")
    Result<OrderLogisticsVO> logisticsDetail(@RequestParam("orderSn") String orderSn);

    @ApiOperation("物流信息查询")
    @GetMapping("/detailList")
    Result<List<OrderLogisticsInfoVO>> getOrderlogisticsDetailInfoList(@RequestParam("orderIdList")List<Long> orderIdList);

    @ApiOperation("获取最新物流状态")
    @GetMapping("/getOrderTraceInfo")
    Result<Map<Long, String>> getOrderTraceInfo(@RequestParam("orderIdList") List<Long> orderIdList);
}
