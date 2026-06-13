package com.naiterui.ehp.bs.cms.modules.represent.feign.response;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import java.io.Serializable;

/**
 * @author aliangstory
 */
@Slf4j
@Data
public class StaffDetailInfo implements Serializable {

    /**
     员工Id
     */
    private Long user_id;

    /**
     * 员工姓名
     */
    private String true_name;

    /**
     * 员工档案号
     */
    private String staff_sn;

    /**
     * 部门名称
     */
    private String dpt_name;

    /**
     * 部门Id
     */
    private Long dpt_id;

    /**
     * 岗位Id
     */
    private Long job_id;

    /**
     * 岗位名称
     */
    private String job_name;

    /**
     * 员工状态
     */
    private String stuff_state;

    /**
     * 离职日期
     */
    private String leave_date;

    /**
     * 转正日期
     */
    private String regular_date;

    /**
     * 手机号码
     */
    private String mobile_pers;
}
