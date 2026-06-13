package com.naiterui.ehp.bs.patient.bo.workorder;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateFillHealthInfoWorkOrderRequest extends WorkOrderBaseRequest{

    /**
     * ERP员工号
     */
    private String belongUserErpSn;

    /**
     * 建档工单扩展字段
     */
    private WorkOrderExtraInfo extraInfo;
}
