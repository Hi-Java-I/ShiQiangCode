package com.drstrong.health.third.party.model.letao.request;

import lombok.Data;

import java.io.Serializable;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/10 19:38
 */
@Data
public class TaskDealEventRequest implements Serializable {
    private Long taskId;

    private Long operatorId;
}
