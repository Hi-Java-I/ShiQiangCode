package com.naiterui.ehp.bs.cms.modules.dataCenter.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2021/2/22
 * @Description:
 */
@Data
public class ManpowerSalesExport {
    @ColumnWidth(20)
    @ExcelProperty(value = "关联代表档案号", index = 0)
    private String erpId;
    @ColumnWidth(18)
    @ExcelProperty(value = "办事处", index = 1)
    private String office;
    @ColumnWidth(18)
    @ExcelProperty(value = "大区", index = 2)
    private String deptName;
    @ColumnWidth(16)
    @ExcelProperty(value = "关联代表姓名", index = 3)
    private String userName;
    @ColumnWidth(15)
    @ExcelProperty(value = "月销售额", index = 4)
    private String sales;
    
    @ColumnWidth(20)
    @ExcelProperty(value = "月新增绑定预注册客户数", index = 5)
    private String preRegisterNum;
    @ColumnWidth(20)
    @ExcelProperty(value = "累计已认证备案客户数", index = 6)
    private String authedDoctorNum;
    @ColumnWidth(18)
    @ExcelProperty(value = "新增绑定患者数", index = 7)
    private String patientNum;
    @ColumnWidth(15)
    @ExcelProperty(value = "当月问诊量", index = 8)
    private String interviewNum;
    @ColumnWidth(15)
    @ExcelProperty(value = "已购处方数", index = 9)
    private String buyedRecomNum;
    @ColumnWidth(18)
    @ExcelProperty(value = "新增三方会话数", index = 10)
    private String patientDoctorNum;
    
}