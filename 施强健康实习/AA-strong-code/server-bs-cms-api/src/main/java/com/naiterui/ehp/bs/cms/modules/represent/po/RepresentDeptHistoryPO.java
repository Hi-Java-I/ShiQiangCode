package com.naiterui.ehp.bs.cms.modules.represent.po;

import lombok.Data;

import java.util.Date;

/**
 * @Auther: lw
 * @Date: 2020/12/2
 * @Description:
 */
@Data
public class RepresentDeptHistoryPO {
    private String erpId;
    private Long deptId;
    private Date createdAt;
    private String createdBy;
    private Date changedAt;
    private String changedBy;
}