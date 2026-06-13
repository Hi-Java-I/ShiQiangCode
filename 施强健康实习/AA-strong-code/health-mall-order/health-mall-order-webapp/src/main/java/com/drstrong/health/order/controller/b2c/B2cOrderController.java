package com.drstrong.health.order.controller.b2c;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.order.facade.IB2COrderFacade;
import com.drstrong.health.order.model.dto.OrderCombinePayDTO;
import com.drstrong.health.order.model.order.OrderDeptDTO;
import com.drstrong.health.order.model.request.invoice.InvoiceCallbackRequest;
import com.drstrong.health.order.model.response.invoice.NuonuoResponse;
import com.drstrong.health.order.model.vo.ContainHealthOrderVO;
import com.drstrong.health.order.remote.api.order.Order2B2CRemoteApi;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * @ClassName: B2cOrderController
 * @Author:fant
 * @Description: 订单给b2c提供的远程接口服务
 * @Date:Create in 15:49 2022/1/13
 * @version: V1.0
 */
@RestController
@Slf4j
@Api(tags = {"v1.0", "b2c"}, value = "订单给b2c提供的远程接口服务")
@RequestMapping("/inner/order/b2c")
public class B2cOrderController implements Order2B2CRemoteApi {

    @Resource
    private IB2COrderFacade b2cOrderFacade;

    @Override
    public Result<List<ContainHealthOrderVO>> getByHealthIds(List<Long> healthIds) {
        List<ContainHealthOrderVO> resultList = b2cOrderFacade.getByHealthIds(healthIds);
        return Result.success(resultList);
    }

    @Override
    public Result<String> batchSaveOrderDept(List<OrderDeptDTO> orderDeptList) {
        log.info("保存订单维表数据开始执行,参数为:{}", JSONUtil.toJsonStr(orderDeptList));
        String key = orderDeptList.get(0).getOrderSn()+orderDeptList.get(0).getDoctorType();
        b2cOrderFacade.batchSaveOrderDept(orderDeptList, key);
        log.info("保存订单维表数据执行完成!!!");
        return Result.success();
    }

    @Override
    public Result<OrderCombinePayDTO> getOrderCombinePayDTO(String orderSn) {
        return Result.success(b2cOrderFacade.getOrderCombinePayDTO(orderSn));
    }

    @Override
    public Result<NuonuoResponse> nuonuoInvoiceCallback(InvoiceCallbackRequest request) {
        return Result.success(b2cOrderFacade.nuonuoInvoiceCallback(request));
    }
}
