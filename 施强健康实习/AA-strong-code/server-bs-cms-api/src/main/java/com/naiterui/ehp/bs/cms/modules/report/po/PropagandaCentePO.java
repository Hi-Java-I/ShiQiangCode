package com.naiterui.ehp.bs.cms.modules.report.po;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

/**
 * @Auther: lw
 * @Date: 2021/3/19
 * @Description:
 */
@Data
public class PropagandaCentePO {
    @ColumnWidth(15)
    @ExcelProperty(value = "部门")
    private String deptName;
    @ColumnWidth(21)
    @ExcelProperty(value = "新增绑定患者数" ,index = 1)
    private Long num1;
    @ColumnWidth(15)
    @ExcelProperty(value = "复诊患者数",index = 2)
    private Long num2;
    @ColumnWidth(15)
    @ExcelProperty(value = "复购患者数",index = 3)
    private Long num3;
    @ColumnWidth(21)
    @ExcelProperty(value = "增加注册备案人数",index = 4)
    private Long num4;
    @ColumnWidth(18)
    @ExcelProperty(value = "开单医生人数",index = 5)
    private Long num5;
    @ExcelProperty(value = "处方数",index = 6)
    private Long num6;
    @ColumnWidth(15)
    @ExcelProperty(value = "购买处方数",index = 7)
    private Long num7;
    @ExcelProperty(value = "销售额",index = 8)
    private String num8;
    @ExcelProperty(value = "处方数",index = 9)
    private Long num9;
    @ColumnWidth(15)
    @ExcelProperty(value = "购买处方数",index = 10)
    private Long num10;
    @ExcelProperty(value = "销售额",index = 11)
    private String num11;
}