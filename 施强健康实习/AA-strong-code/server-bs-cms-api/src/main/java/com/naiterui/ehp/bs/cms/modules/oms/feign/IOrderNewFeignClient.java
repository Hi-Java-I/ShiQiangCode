package com.naiterui.ehp.bs.cms.modules.oms.feign;

import com.drstrong.health.common.constant.ServiceNameConstants;
import com.drstrong.health.order.model.vo.LogisticOperateLogResponse;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.naiterui.ehp.bs.cms.common.config.BusinessFeignClientsConfiguration;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.modules.oms.vo.ChineseMedicineDeliveryErrorVO;
import com.naiterui.ehp.bs.cms.modules.oms.vo.ChineseMedicineDeliveryVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 订单远程接口
 *
 * @author lsx
 * @date 2019-01-28 11:42
 * @since 1.0.0
 */
@RequestMapping("/inner/cms/orders")
@FeignClient(name = ServiceNameConstants.ORDER, configuration = BusinessFeignClientsConfiguration.class)
public interface IOrderNewFeignClient {

    /**
     * 根据导入中药物流文件更新中药处方物流信息
     */
    @PostMapping("/updateNewChineseOrderDelivery")
    ResultVO<List<ChineseMedicineDeliveryErrorVO>> updateNewChineseOrderDelivery(@RequestBody List<ChineseMedicineDeliveryVO> chineseMedicineDeliveryVOS, @RequestParam("supplier") Integer supplier) throws BusinessException;

    /**
     * 更新订单物流信息
     */
    @GetMapping("/updateLogistics")
    ResultVO<Void> updateLogistics(@RequestParam("orderSn") String orderSn, @RequestParam("userId") Long userId, @RequestParam("userName") String userName) throws BusinessException;

    /**
     * 获取物流操作日志
     */
    @GetMapping("/updateLogisticsLog/get")
    ResultVO<List<LogisticOperateLogResponse>> getLogs(@RequestParam("orderSn") String orderSn) throws BusinessException;

}
