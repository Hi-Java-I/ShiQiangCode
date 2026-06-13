package com.drstrong.health.user.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * @ClassName: StaffInfoDTO
 * @Author:fant
 * @Description: 员工dto
 * @Date:Create in 17:22 2022/9/20
 * @version: v1.0
 */
@Data
public class StaffInfoDTO implements Serializable {
    /**
     * 	岗位名称
     */
    private String jobName;

    /**
     * 	入职日期
     */
    private String hireDate;

    /**
     * 	是否删除
     */
    private boolean flag;

    /**
     * 	部门名称
     */
    private String dptName;

    /**
     * 是否主岗
     */
    private boolean isMain;

    /**
     * 	员工状态, 01:实习生,02:带训期,03:试用期,04:已转正,07:兼职,10:外包,98:拟离职,99:离职
     */
    private Integer stuffState;

    /**
     * 公司名称
     */
    private String companyName;

    /**
     * 	员工姓名
     */
    private String trueName;

    /**
     * 岗位ID
     */
    private Integer jobId;

    /**
     * 公司ID
     */
    private Integer companyId;

    /**
     * 	大区ID
     */
    private Integer majorAreaId;

    /**
     * 	大区名称
     */
    private String majorAreaName;

    /**
     * 部门Id
     */
    private Integer dptId;

    /**
     * 	离职日期
     */
    private String leaveDate;

    /**
     * 转正日期
     */
    private String regularDate;

    /**
     * 部门层级
     */
    private Integer dptLevel;

    /**
     * 员工档案号
     */
    private String staffSn;
}
