package com.drstrong.health.user.po;

import lombok.Data;

import java.util.Date;

/**
 * @author liping
 * @since 2022/5/26
 */
@Data
public class DaDoctorAssistantPO {

    /**
     * 用户中心的用户id
     */
    private Long ucUserId;

    /**
     * 工单类型
     */
    private Integer workOrderType;

    /**
     * 账户状态0:禁用，1:正常',
     */
    private Integer accountStatus;

    /**
     * 真实姓名
     */
    private String realName;

    /**
     * ERP ID
     */
    private String erpId;

    /**
     * 坐班状态0:坐班中，1:休息
     */
    private Integer shiftStatus;

    /**
     * 切换坐班时间
     */
    private Date changedAt;

}
