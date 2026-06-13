package com.drstrong.health.order.facade.order;

import com.drstrong.health.common.vo.prescription.TreatmentPlanInfoVO;
import com.drstrong.health.order.model.old.prescription.CartPrescriptionDTO;
import com.drstrong.health.order.model.order.SubmitOrderDTO;
import com.drstrong.health.order.model.request.order.OrderConfirmReq;
import com.drstrong.health.order.model.vo.OrderConfirmResultVO;
import com.drstrong.health.product.model.response.product.OrderSkuInfoVO;

import java.util.List;

/**
 * 订单核心业务的详细步骤
 *
 * @author liuqiuyi
 * @date 2023/10/31 11:16
 */
public interface IOrderCoreBusinessDetail {

    /**
     * 支付方式校验
     */
    void checkAllowPayMethod(OrderConfirmResultVO orderConfirmResultVO, OrderConfirmReq orderConfirmReq, Long userId, Boolean checkSplitOrder);

    /**
     * 将购物车信息转成处方sku详细信息
     */
    void convertCartItemToDetailDTO(OrderConfirmResultVO orderConfirmResultVO, CartPrescriptionDTO cartPrescriptionDTO, OrderSkuInfoVO orderSkuInfoVO);

    /**
     * 处方拆单
     */
    void executeSplitOrder(OrderConfirmResultVO orderConfirmResultVO, OrderSkuInfoVO orderSkuInfoVO);

    /**
     * 邮费计算
     */
    void calcOrderPostage(OrderConfirmResultVO orderConfirmResultVO, OrderSkuInfoVO orderSkuInfoVO, List<TreatmentPlanInfoVO> treatmentPlanInfoVOList);

    /**
     * 保存订单详情
     */
    void saveOrderInfo(SubmitOrderDTO submitOrderDTO);

    /**
     * 订单后置处理
     */
    void orderPostProcess(SubmitOrderDTO submitOrderDTO);
}
