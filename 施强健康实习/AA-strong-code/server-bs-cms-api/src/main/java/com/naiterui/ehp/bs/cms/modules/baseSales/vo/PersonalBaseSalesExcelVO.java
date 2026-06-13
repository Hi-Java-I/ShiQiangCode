package com.naiterui.ehp.bs.cms.modules.baseSales.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

/**
 * @author liping
 * @since 2023/2/6
 */
@Data
public class PersonalBaseSalesExcelVO {

    @ExcelProperty("ERP编号")
    private String erpId;

    @ExcelProperty("基础销售额")
    private String baseSales;

}
