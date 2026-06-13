package com.naiterui.ehp.bs.cms.modules.dataCenter.dto;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;


@Data
public class DoctorBankCardExcelExport {
    @ColumnWidth(20)
    @ExcelProperty(value = "id", index = 0)
    private String id;

    @ColumnWidth(20)
    @ExcelProperty(value = "医生id", index = 1)
    private Long doctorId;

    @ColumnWidth(18)
    @ExcelProperty(value = "医生姓名", index = 2)
    private String doctorName;

    @ColumnWidth(18)
    @ExcelProperty(value = "医生手机号", index = 3)
    private String phone;

    @ColumnWidth(30)
    @ExcelProperty(value = "医生执业医院", index = 4)
    private String hospital;

    @ColumnWidth(18)
    @ExcelProperty(value = "银行卡实名人", index = 5)
    private String realName;

    @ColumnWidth(20)
    @ExcelProperty(value = "实名人身份证", index = 6)
    private String realIdCard;

    @ColumnWidth(20)
    @ExcelProperty(value = "医生身份证", index = 7)
    private String doctorIdCard;

    @ColumnWidth(17)
    @ExcelProperty(value = "银行", index = 8)
    private String bank;

    @ColumnWidth(18)
    @ExcelProperty(value = "银行卡号", index = 9)
    private String bankCardNum;

    @ColumnWidth(16)
    @ExcelProperty(value = "绑定银行卡时间", index = 10)
    private String createdAt;
}