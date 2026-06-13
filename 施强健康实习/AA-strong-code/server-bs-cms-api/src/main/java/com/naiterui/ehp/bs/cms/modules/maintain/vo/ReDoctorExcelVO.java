package com.naiterui.ehp.bs.cms.modules.maintain.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2020/5/20
 * @Description: 医生和医药代表关系Excel
 */
@Data
public class ReDoctorExcelVO {
    private Long deptId;
    @ExcelProperty("大区")
    private String deptName;
    private Long representId;
    @ExcelProperty("代表")
    private String representName;
    @ExcelProperty("erp档案号")
    private String erpId;
    private Long doctorId;
    @ExcelProperty("医生姓名")
    private String doctorName;
    @ExcelProperty("医生手机号")
    private String doctorPhone;
}