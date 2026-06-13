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
public class ERPSalesExport {
    @ColumnWidth(18)
    @ExcelProperty(value = "关联代表档案号", index = 0)
    private String erpId;
    @ColumnWidth(18)
    @ExcelProperty(value = "办事处", index = 1)
    private String doctorId;
    @ColumnWidth(15)
    @ExcelProperty(value = "月销售额", index = 2)
    private String sales;
    @ColumnWidth(16)
    @ExcelProperty(value = "备注", index = 3)
    private String remark;
}