package com.naiterui.ehp.bs.cms.modules.dataCenter.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.drstrong.health.mybatis.crypt.EncryptField;
import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2021/2/1
 * @Description:
 */
@Data
public class SalesExcelExport {
    @ColumnWidth(20)
    @ExcelProperty(value = "医生编号*（回回）", index = 0)
    private String doctorId;
    @ColumnWidth(20)
    @ExcelProperty(value = "大区", index = 1)
    private String deptName;
    @ColumnWidth(18)
    @ExcelProperty(value = "关联代表档案号", index = 2)
    private String repId;
    @ColumnWidth(18)
    @ExcelProperty(value = "关联代表姓名", index = 3)
    private String userName;
    @ExcelProperty(value = "姓名*", index = 4)
    private String docName;
    @ColumnWidth(30)
    @ExcelProperty(value = "医院", index = 5)
    private String hname;
    @ColumnWidth(21)
    @ExcelProperty(value = "月新增绑定患者数", index = 6)
    private String patientNum;
    @ColumnWidth(17)
    @ExcelProperty(value = "月问诊量", index = 7)
    private String interviewNum;
    @ColumnWidth(17)
    @ExcelProperty(value = "月诊断数", index = 8)
    private String recomNum;
    @ColumnWidth(18)
    @ExcelProperty(value = "月病例收集数", index = 9)
    private String buyRecomNum;
    @ColumnWidth(16)
    @ExcelProperty(value = "月销售额", index = 10)
    private String sales;
    @ColumnWidth(16)
    @ExcelProperty(value = "月问诊费", index = 11)
    private String interviewSales;
    @ColumnWidth(16)
    @ExcelProperty(value = "是否首单", index = 12)
    private String payStr;
    @ColumnWidth(20)
    @ExcelProperty(value = "备注(首单时间)", index = 13)
    private String payTime;
    @ColumnWidth(20)
    @ExcelProperty(value = "银行卡号", index = 14)
    private String carNumber;
    @ColumnWidth(18)
    @ExcelProperty(value = "银行卡所属行", index = 15)
    private String carName;
    @ColumnWidth(20)
    @ExcelProperty(value = "身份证", index = 16)
    private String cerNumber;
    @ColumnWidth(18)
    @ExcelProperty(value = "电话号码", index = 17)
    @EncryptField
    private String phone;
}