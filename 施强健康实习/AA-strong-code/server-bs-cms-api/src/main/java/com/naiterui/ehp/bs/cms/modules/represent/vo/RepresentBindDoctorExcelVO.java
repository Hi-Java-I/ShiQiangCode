package com.naiterui.ehp.bs.cms.modules.represent.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * @Auther: liping
 * @Date: 2021/8/24
 * @Description: 员工绑定医生Excel
 */
@Data
public class RepresentBindDoctorExcelVO {

    @ExcelProperty("ERP编号")
    private String erpId;

    @ExcelProperty("员工姓名")
    private String representName;

    @ExcelProperty("员工办事处")
    private String deptName;

    @ExcelProperty("医生姓名")
    private String doctorName;

    @ExcelProperty("医生手机号")
    private String doctorPhone;

}
