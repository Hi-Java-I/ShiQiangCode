package cn.strong.letao.work.order.model.request.invalid;

import cn.strong.letao.work.order.model.request.base.WorkOrderEventReq;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Set;

/**
 * 超时失效
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class OvertimeInvalidReq extends WorkOrderEventReq {

    /**
     * 失效时间（小时）
     */
    private Integer invalidTime;

    private Set<Integer> states;

    private Set<Integer> businessTypes;

    private Set<Integer> types;

    private Integer type;
}
