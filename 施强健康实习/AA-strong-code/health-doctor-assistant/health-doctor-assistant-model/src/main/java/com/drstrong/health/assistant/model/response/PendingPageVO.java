package com.drstrong.health.assistant.model.response;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.List;

/**
 * @author liping
 * @version 1.0
 * @title PendingPageVO
 * @description
 * @create 2023/11/2
 */
@Data
@ApiModel("待处理页面待处理工单+等候分配的工单")
public class PendingPageVO {

    private ListWorkOrderVO pendingWorkOrder;

    private List<WaitingForAllotWorkOrderVO> waitingForAllotWorkOrderList;

    private Integer num;

}
