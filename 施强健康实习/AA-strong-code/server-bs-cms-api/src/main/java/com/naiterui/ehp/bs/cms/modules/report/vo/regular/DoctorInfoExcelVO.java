package com.naiterui.ehp.bs.cms.modules.report.vo.regular;

import cn.afterturn.easypoi.excel.annotation.Excel;
import cn.afterturn.easypoi.excel.annotation.ExcelIgnore;
import lombok.Data;

import java.io.Serializable;

/**
 * @Auther: lw
 * @Date: 2020/5/5
 * @Description:
 */
@Data
public class DoctorInfoExcelVO implements Serializable{
    private static final long serialVersionUID = -5192955401148557753L;
    
    @ExcelIgnore
    private Long doctorId;
    //供后端排序使用
    @ExcelIgnore
    private Long departmentId;
    @Excel(name = "省份/ 直辖市/自治区", orderNum = "3",width = 25)
    private String cityName;
    @Excel(name = "医院", orderNum = "4",width = 25)
    private String hospitalName;
    @Excel(name = "医生姓名", orderNum = "5")
    private String doctorName;
    
}