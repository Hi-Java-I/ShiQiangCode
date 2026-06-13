package com.drstrong.health.common.mq;


import com.drstrong.health.common.mq.workOrder.base.CommonCreateWorkOrderMqMsg;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 续方待申请工单生成MQ
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RenewalApplicationCreateEventMsg extends CommonCreateWorkOrderMqMsg {

    private static final long serialVersionUID = -468554579447189275L;

    private String bdWorkOrderId;

    private Long medicationRequireId;

    /**
     * 续方待办类型 1-续方库存不足 null或者0-续方待处理
     */
    private Integer backlogType;

    /**
     * 库存不足的sku名称
     */
    private List<String> skuNames;

}
