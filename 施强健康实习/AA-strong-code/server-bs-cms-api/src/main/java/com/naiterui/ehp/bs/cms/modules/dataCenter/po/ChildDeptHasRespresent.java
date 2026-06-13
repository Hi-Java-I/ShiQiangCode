package com.naiterui.ehp.bs.cms.modules.dataCenter.po;

import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2020/11/18
 * @Description:
 */
@Data
public class ChildDeptHasRespresent {
    /**
     * 部门Id
     */
    private Long deptId;
    /**
     * 部门下的人
     */
    private String erpId;
    /**
     * 部门的下级部门
     */
    private Long deptParentId;
}