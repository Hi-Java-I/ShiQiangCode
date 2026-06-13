package com.drstrong.health.third.party.letao.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/19 16:33
 */

@Data
@Service
public class LetaoUrlProperties {

    @Value("${letao.base.gateway.url:http://letao.cnstrong.cn}")
    private String letaoBaseUrl;

    @Value("${letao.base.url.getUserIdByToken:/letao-user-center/inner/free/login/getUserIdByToken}")
    private String getUserIdByToken;

    @Value("${letao.base.url.getDataUrlAndChildren:/letao-permission-center/inner/permissionRole/getDataUrlAndChildren}")
    private String getDataUrlAndChildren;

    @Value("${letao.base.url.msgBatchSend:/letao-msg-center/inner/msg/producer/sendBatch}")
    private String msgBatchSend;

    @Value("${letao.base.url.workOrderComplete:/letao-work-order/api/task/complete}")
    private String workOrderComplete;

    @Value("${letao.base.url.workOrderCreate:/letao-work-order/api/task/create}")
    private String workOrderCreate;

    @Value("${letao.base.url.workOrderDeal:/letao-work-order/api/task/deal}")
    private String workOrderDeal;

    @Value("${letao.base.url.workOrderInvalid:/letao-work-order/api/task/invalid}")
    private String workOrderInvalid;

    @Value("${letao.base.url.workOrderQueryTaskList:/letao-work-order/api/task/query/list}")
    private String workOrderQueryTaskList;

    @Value("${letao.read-timeout:60000}")
    private Integer readTimeout;

}
