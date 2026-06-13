package com.naiterui.ehp.bs.cms.modules.user.vo;

import lombok.Data;

@Data
public class SimpleDaDoctorAssistantVO {

    /**
     * 主键
     */
    private Long id;

    /**
     * 用户中心的用户id
     */
    private Long ucUserId;
    /**
     * 真实姓名
     */
    private String realName;

    /**
     * ERP ID
     */
    private String erpId;

    /**
     * 账户状态0:正常，1:停用
     */
    private Integer accountStatus;
}
