package com.drstrong.health.order.dao.mybatis;

import cn.strong.mybatis.plus.extend.CustomBaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.order.model.entity.OrderPrescriptionInstanceDO;
import com.drstrong.health.order.model.request.TreatmentPlanDetailRequest;
import com.drstrong.health.order.model.vo.OrderPrescriptionInstanceVO;
import com.drstrong.health.order.model.vo.TreatmentPlanPurchaseDetailVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author huangpeng
 * @description OrderPrescriptionInstanceMapper
 * @since 2025/1/13
 */

public interface OrderPrescriptionInstanceMapper extends CustomBaseMapper<OrderPrescriptionInstanceDO> {

    Page<TreatmentPlanPurchaseDetailVO> pageQueryTreatmentPlan(Page<OrderPrescriptionInstanceDO> entityPage, @Param("queryParam") TreatmentPlanDetailRequest queryParam);

    List<TreatmentPlanPurchaseDetailVO> queryTreatmentPlanList(@Param("queryParam") TreatmentPlanDetailRequest queryParam);
}
