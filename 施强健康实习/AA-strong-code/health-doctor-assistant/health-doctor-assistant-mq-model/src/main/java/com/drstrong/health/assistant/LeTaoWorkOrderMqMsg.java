package com.drstrong.health.assistant;

import cn.strong.letao.work.order.model.request.query.WorkOrderInfoQueryReq;
import com.drstrong.health.common.mq.BaseMessage;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * @author liuqiuyi
 * @date 2024/6/14 11:10
 */
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("工单记录 mq 消息体")
public class LeTaoWorkOrderMqMsg extends BaseMessage {

    private String taskId;

    private Long ucUserId;

    private WorkOrderInfoQueryReq workOrderInfoQueryReq;
}
