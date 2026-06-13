package com.drstrong.health.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.order.model.entity.OrderPrescriptionDO;

import java.util.List;
import java.util.Set;

/**
 * <p>
 * 订单扩展表：订单包含的西药/中药/健康辅助方信息主表 服务类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2021-12-09
 */
public interface IOrderPrescriptionService extends IService<OrderPrescriptionDO> {

    List<OrderPrescriptionDO> findByBusinessIds(List<Long> businessIds);

    /**
     * 根据父订单id查询对应的健康辅助方相关信息
     *
     * @param
     * @return
     */
    List<OrderPrescriptionDO> findByOrderParentSn(String orderParentSn);

    /**
     * 根据父订单id查询对应的健康辅助方相关信息
     *
     * @author liuqiuyi
     * @date 2022/9/26 17:22
     */
    List<OrderPrescriptionDO> findByOrderParentSnList(Set<String> orderParentSn);

    /**
     * 根据父订单编号查询未作废订单
     *
     * @param orderParentSn
     * @return
     */
    List<OrderPrescriptionDO> findByOrderParentSnAndInvalid(String orderParentSn);


    /**
     * 根据父订单id查询对应的健康辅助方相关信息
     *
     * @param
     * @return
     */
    List<OrderPrescriptionDO> findByBusinessIdAndUserIdAndTypes(Long businessId, Long userId, List<Integer> businessTypes);


    OrderPrescriptionDO findByOrderParentSnAndBusinessType(String orderParentSn, Integer businessType);

    List<OrderPrescriptionDO> findByBusinessIdsAndType(Set<Long> businessIds, Integer type);

    OrderPrescriptionDO findByBusinessSnAndType(String businessSn, Integer businessType);

    List<OrderPrescriptionDO> findByBusinessSnListAndType(Set<String> businessSnList, Integer businessType);

    List<OrderPrescriptionDO> findByOrderParentSnAndBusinessIdListAndType(String orderParentSn, Set<Long> businessIds, Integer businessType);
}
