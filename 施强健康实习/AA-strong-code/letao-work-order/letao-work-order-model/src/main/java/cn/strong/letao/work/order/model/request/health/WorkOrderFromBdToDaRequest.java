package cn.strong.letao.work.order.model.request.health;

import lombok.Data;

import java.io.Serializable;

@Data
public class WorkOrderFromBdToDaRequest implements Serializable {
    private static final long serialVersionUID = 202407021530523523L;

    private Long bdWorkOrderId;

    private Long daWorkOrderId;
}