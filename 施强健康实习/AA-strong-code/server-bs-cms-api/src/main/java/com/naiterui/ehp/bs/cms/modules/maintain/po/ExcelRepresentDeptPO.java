package com.naiterui.ehp.bs.cms.modules.maintain.po;

import lombok.Data;

import java.io.Serializable;

/**
 * @Auther: lw
 * @Date: 2020/5/20
 * @Description:
 */
@Data
public class ExcelRepresentDeptPO implements Serializable{
    private static final long serialVersionUID = 6364243132592830607L;
    private Long id;
    /**
     * 部门名称
     */
    private String deptName;
}