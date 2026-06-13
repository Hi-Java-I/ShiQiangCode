package com.drstrong.health.order.facade;

import com.drstrong.health.order.model.request.cart.AddChineseMedicationCartRequest;
import com.drstrong.health.order.model.response.cart.CalPriceResponse;
import com.drstrong.health.order.model.response.cart.UserShopCartResponse;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 购物车 facade
 *
 * @author liuqiuyi
 * @date 2021/12/29 10:16
 */
public interface IShopCartFacade {

    /**
     * 商城二期，根据处方id+类型 清空购物车、更新处方状态（待付款，已支付，取消回滚）
     *
     * @param prescriptionInfo key:类型（西药、中药、辅助方）  value 处方、辅助方id
     * @param operateType
     * @see com.drstrong.health.order.constants.constant.PrescriptionOperateConstant
     */
    void clearCartAndUpdatePrescription(Map<Integer, Set<Long>> prescriptionInfo, Integer operateType);

    /**
     * 添加处方至购物车
     *
     * @param request
     */
    void addChineseMedicationCart(AddChineseMedicationCartRequest request);

    void updateCartAndPrescription(Map<Integer, Set<Long>> prescriptionInfo, Integer operateType);

    List<UserShopCartResponse> queryByUserIdV3(Long userId, Set<Long> cartIds, Long ucDoctorId);

    /**
     * 购物车治疗方案价格计算
     *
     * @author liuqiuyi
     * @date 2025/1/10 15:31
     */
    CalPriceResponse calPriceV3(Set<Long> cartIds, Long userId);
}
