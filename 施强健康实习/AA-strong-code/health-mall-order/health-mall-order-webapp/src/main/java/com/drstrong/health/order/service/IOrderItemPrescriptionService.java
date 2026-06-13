package com.drstrong.health.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.order.model.dto.SkuPrescriptionDTO;
import com.drstrong.health.order.model.entity.OrderItemPrescriptionDO;
import com.drstrong.health.order.model.vo.OrderItemPrescriptQueryVO;
import com.drstrong.health.order.model.vo.OrderReceiptedVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

public interface IOrderItemPrescriptionService extends IService<OrderItemPrescriptionDO> {
    List<SkuPrescriptionDTO> getSkuPrescriptionByPrescriptionSnList(List<String> PrescriptionSnList);

    /**
     * 根据orderSn获取所有处方ID
     */
    List<OrderItemPrescriptionDO> getOrderItemPrescriptionListByOrderSn(String orderSn);

    /**
     * 根据订单编号批量获取
     */
    List<OrderItemPrescriptionDO> getOrderItemPrescriptionListByOrderSn(Set<String> orderSns);

    /**
     * 供应链四期后，使用下面的方法 listOrderItemPrescriptionByPrescription
     *
     * @author liuqiuyi
     * @date 2024/4/9 21:21
     */
    @Deprecated
    OrderItemPrescriptionDO getOrderItemPrescriptionByPrescription(Long businessId, Integer businessType);

    /**
     * 根据处方获取订单详情
     * <p/>需要注意，西药和健康用品可能会存在一笔处方对应多个订单
     *
     * @author liuqiuyi
     * @date 2024/4/9 21:17
     */
    List<OrderItemPrescriptionDO> listOrderItemPrescriptionByPrescription(Long businessId, Integer businessType);

    List<OrderItemPrescriptionDO> getOrderItemPrescriptionByPrescriptions(List<Long> businessIds, Integer businessType);

    List<OrderItemPrescriptionDO> listByBusinessSnList(Set<String> businessSnList);

    List<OrderItemPrescriptionDO> queryOrderItmePresByQuery(OrderItemPrescriptQueryVO orderItemPrescriptQueryVO);

    List<OrderReceiptedVO> listReceiptedByInstanceSns(List<String> instanceSns);
}
