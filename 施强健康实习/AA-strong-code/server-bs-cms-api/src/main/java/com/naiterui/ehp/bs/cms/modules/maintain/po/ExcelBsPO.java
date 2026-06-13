package com.naiterui.ehp.bs.cms.modules.maintain.po;

import lombok.Data;

import java.util.Date;

/**
 * @Auther: lw
 * @Date: 2020/5/20
 * @Description:
 */
@Data
public class ExcelBsPO {
    private Long id;
    /**
     * 姓名
     */
    private String userName;
    /**
     * erp档案号
     */
    private String erpId;
    /**
     * 部门id
     */
    private Long departmentId;

    /**
     * 医生id
     */
    private Long doctorId;
    /**
     * 创建时间
     */
    private Date created_at;
    /**
     * 创建人
     */
    private String created_by;
}