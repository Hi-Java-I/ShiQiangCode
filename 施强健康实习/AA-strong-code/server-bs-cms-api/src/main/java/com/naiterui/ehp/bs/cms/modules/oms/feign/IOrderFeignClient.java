package com.naiterui.ehp.bs.cms.modules.oms.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.naiterui.ehp.bs.cms.common.config.BusinessFeignClientsConfiguration;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.oms.vo.ChineseMedicineDeliveryErrorVO;
import com.naiterui.ehp.bs.cms.modules.oms.vo.ChineseMedicineDeliveryVO;
import com.naiterui.ehp.bs.cms.modules.oms.vo.UpdateOrderVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Set;

/**
 * 订单远程接口
 *
 * @author wangzehao
 * @date 2019-01-28 11:42
 * @since 1.0.0
 */
@RequestMapping("/inner/cms/orders")
//@FeignClient(name = "order", url = "${ehp.domain.b2c}", configuration = BusinessFeignClientsConfiguration.class)
@FeignClient(name = ServiceNameConstants.B2C, configuration = BusinessFeignClientsConfiguration.class)
public interface IOrderFeignClient {

    @Deprecated
    @PostMapping("/refund/audit/{orderId}/{status}")
    void refundAudit(@PathVariable("orderId") @NotNull(message = "订单id不能为null") Long orderId,
                     @PathVariable("status") @NotNull(message = "订单状态不能为null") Integer status,
                     @RequestParam("remark") String remark) throws BusinessException;

    @PostMapping("/audit")
    void audit(@RequestBody Set<Long> orderIds) throws BusinessException;

    /**
     * 取消订单
     */
    @PutMapping("/cancel")
    void cancel(@RequestBody Set<Long> orderIds) throws BusinessException;

    /**
     * 退货成功
     */
    @PutMapping("/returnSuccess")
    void returnSuccess(@RequestBody Set<Long> orderIds) throws BusinessException;

    /**
     * 修改订单
     */
    @PostMapping
    void update(@RequestBody UpdateOrderVO updateOrder) throws BusinessException;

    /**
     * 根据导入中药物流文件更新中药处方物流信息
     */
    @PostMapping("/updateChineseOrderDelivery")
    List<ChineseMedicineDeliveryErrorVO> updateChineseOrderDelivery(@RequestBody List<ChineseMedicineDeliveryVO> chineseMedicineDeliveryVOS,@RequestParam("pharmacy") Integer pharmacy,@RequestParam("pharmacyName") String pharmacyName) throws BusinessException;

}
