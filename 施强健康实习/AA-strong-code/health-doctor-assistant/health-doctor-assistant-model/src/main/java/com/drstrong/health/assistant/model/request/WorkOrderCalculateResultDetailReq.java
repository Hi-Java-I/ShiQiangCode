package com.drstrong.health.assistant.model.request;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @Author: zsy
 * @Date: 2024/9/4 20:06
 */
@Data
public class WorkOrderCalculateResultDetailReq {
    /**
     * 结算结果表宽表数据库
     */
    private String database;
    /**
     *  结算中心创建开始时间
     */
    private LocalDate createdAtState;
    /**
     *  结算中心创建结束时间
     */
    private LocalDate createdAtEnd;
    /**
     *  用户erpID
     */
    private String erpId;
    /**
     *  ucUserId
     */
    private String ucUserId;
    /**
     *  用户姓名
     */
    private String realName;
    /**
     *  业务ID
     */
    private String businessId;
    private List<String> businessIds;
    /**
     *  工单业务类型
     */
    private Integer workOrderBusinessType;
    /**
     *  计算类型：处方待购成功服务患者数
     */
    private String calculateType;

    /**
     *  计算结果最小值(不包含)
     */
    private BigDecimal calculateResultMin;

    /**
     *  计算结果最大值(不包含)
     */
    private BigDecimal calculateResultMax;
}
