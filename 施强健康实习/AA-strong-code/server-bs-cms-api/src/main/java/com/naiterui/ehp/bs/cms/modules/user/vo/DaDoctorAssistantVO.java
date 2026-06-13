package com.naiterui.ehp.bs.cms.modules.user.vo;

import lombok.Data;

import java.util.Date;

@Data
public class DaDoctorAssistantVO {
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
     * 部门id
     */
    private Long departmentId;

    /**
     * 部门名称
     */
    private String departmentName;

    /**
     * 公司Id
     */
    private Long companyId;

    /**
     * 公司名称
     */
    private String companyName;

    /**
     * 职位Id
     */
    private Long jobId;

    /**
     * 职位名称
     */
    private String jobName;

    /**
     * 账户状态0:正常，1:停用
     */
    private Integer accountStatus;

    /**
     * 坐班状态0:坐班中，1:休息
     */
    private Integer shiftStatus;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 是否删除 0：正常 1：删除
     */
    private Integer delFlag;
}
