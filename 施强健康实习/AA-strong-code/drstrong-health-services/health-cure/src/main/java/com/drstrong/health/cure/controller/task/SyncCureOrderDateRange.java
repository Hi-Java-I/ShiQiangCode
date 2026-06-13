package com.drstrong.health.cure.controller.task;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/2/21 11:39
 */
@Data
public class SyncCureOrderDateRange implements Serializable {
    private Date startTime;

    private Date endTime;
}
