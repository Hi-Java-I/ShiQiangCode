package com.naiterui.ehp.bs.cms.modules.scaleCenter.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/11/10 10:28
 * @ClassName: ScaleCenterDepartmentExcelVO
 * @Description : 量表中心关联科室数据导入模板VO
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScaleCenterDepartmentExcelVO {

    @ExcelProperty(value = "ID", index = 0)
    private Long id;

    @ExcelProperty(value = "端", index = 1)
    private Integer appType;

    @ExcelProperty(value = "科室ID", index = 2)
    private Long departmentId;

    @ExcelProperty(value = "量表中心ID", index = 3)
    private Long scaleCenterId;
}
