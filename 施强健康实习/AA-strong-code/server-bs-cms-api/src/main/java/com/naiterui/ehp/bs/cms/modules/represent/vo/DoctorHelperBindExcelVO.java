package com.naiterui.ehp.bs.cms.modules.represent.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * @Auther: liping
 * @Date: 2021/8/24
 * @Description: 员工绑定医生Excel
 */
@Data
public class DoctorHelperBindExcelVO {

    @ExcelProperty("辅助号账号")
    private String phone;

    @ExcelProperty("医生ID")
    private Long doctorId;

}
