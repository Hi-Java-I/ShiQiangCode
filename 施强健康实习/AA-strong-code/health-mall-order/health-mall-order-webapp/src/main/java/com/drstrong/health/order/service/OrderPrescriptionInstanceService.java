package com.drstrong.health.order.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.order.model.entity.OrderPrescriptionInstanceDO;
import com.drstrong.health.order.model.request.TreatmentPlanDetailRequest;
import com.drstrong.health.order.model.vo.OrderPrescriptionInstanceVO;
import com.drstrong.health.order.model.vo.TreatmentPlanPurchaseDetailVO;

import java.util.List;
import java.util.Map;
import java.util.Set;


/**
 * @author huangpeng
 * @description OrderPrescriptionInstanceService
 * @since 2025/1/13
 */

public interface OrderPrescriptionInstanceService extends IService<OrderPrescriptionInstanceDO> {

    Page<TreatmentPlanPurchaseDetailVO> pageQueryTreatmentPlan(TreatmentPlanDetailRequest queryParam);

    List<TreatmentPlanPurchaseDetailVO> queryTreatmentPlanList(TreatmentPlanDetailRequest queryParam);

    List<OrderPrescriptionInstanceVO> queryByInstanceSns(List<String> instanceSn);

    /**
     * 查询已签收订单关联的父处方SN
     *
     * @param parentInstanceSnList
     * @return
     */
    Map<String, String> queryParentInstanceSnByCompleteOrder(List<String> parentInstanceSnList);
}
