package com.drstrong.health.user.vo.erp;

import lombok.Data;

import java.util.Date;

/**
 * @Auther: lw
 * @Date: 2020/11/20
 * @Description:
 */
@Data
public class BsUserManageDeptVO {
    private Long id;
    private String erpId;
    private Long deptId;
    private Long deptParentId;
    //是否直属部门，0不是，1是
    private Integer deptDirectlyUnderStatus;
    //是否删除 0：正常 1：删除
    private Integer delFlag;
    private Date createdAt;
    private String createdBy;
    private Date changedAt;
    private String changedBy;
    
}