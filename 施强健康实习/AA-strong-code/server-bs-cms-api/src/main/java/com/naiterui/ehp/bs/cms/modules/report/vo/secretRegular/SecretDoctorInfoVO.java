package com.naiterui.ehp.bs.cms.modules.report.vo.secretRegular;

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
public class SecretDoctorInfoVO implements Serializable{
    private static final long serialVersionUID = -5192955401148557753L;
    
    @ExcelIgnore
    private Long doctorId;
    //供后端排序使用
    @ExcelIgnore
    private Long departmentId;
    @Excel(name = "省份/ 直辖市/自治区", orderNum = "3",width = 25)
    private String cityName;
    @Excel(name = "KH", orderNum = "4")
    private String doctorName;
    
}