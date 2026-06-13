package com.naiterui.ehp.bs.cms.modules.scaleCenter.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/11/10 10:19
 * @ClassName: ScaleCenterCategoryExcelVO
 * @Description : 量表中心关联分类数据导入模板VO
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScaleCenterCategoryExcelVO {

    @ExcelProperty(value = "ID", index = 0)
    private Long id;

    @ExcelProperty(value = "量表中心名称", index = 1)
    private String scaleCenterName;

    @ExcelProperty(value = "分类名称", index = 2)
    private String categoryName;
}
