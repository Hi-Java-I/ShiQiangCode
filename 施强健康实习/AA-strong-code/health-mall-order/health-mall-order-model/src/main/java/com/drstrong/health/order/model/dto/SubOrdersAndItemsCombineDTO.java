package com.drstrong.health.order.model.dto;


import com.drstrong.health.order.model.entity.OmsOrderIncomeSnapshotDO;
import com.drstrong.health.order.model.entity.OrderDO;
import com.drstrong.health.order.model.entity.OrderItemDO;
import com.drstrong.health.order.model.entity.OrderItemPrescriptionDO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;
import java.util.Set;

/**
 * @ClassName: SubOrdersAndItemsCombineDTO
 * @Author:fant
 * @Description: 子订单列表，子订单关联的item列表的组合对象
 * @Date:Create in 16:12 2021/12/19
 * @version: v1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SubOrdersAndItemsCombineDTO implements Serializable {
    private static final long serialVersionUID = 3508808138084631072L;
    private List<OrderDO> subOrderDOList;
    private List<OrderItemDO> orderItemDOList;
    private Set<Long> prescriptionIds;
    private List<OrderItemPrescriptionDO> orderItemPrescriptionList;
    private Set<Long> healthIds;
    @Deprecated
    private List<OmsOrderIncomeSnapshotDO> orderIncomeSnapshotDOList;

    public SubOrdersAndItemsCombineDTO(List<OrderDO> subOrderDOList, List<OrderItemDO> orderItemDOList, Set<Long> prescriptionIds, List<OrderItemPrescriptionDO> orderItemPrescriptionList, Set<Long> healthIds) {
        this.subOrderDOList = subOrderDOList;
        this.orderItemDOList = orderItemDOList;
        this.prescriptionIds = prescriptionIds;
        this.orderItemPrescriptionList = orderItemPrescriptionList;
        this.healthIds = healthIds;
    }
}
