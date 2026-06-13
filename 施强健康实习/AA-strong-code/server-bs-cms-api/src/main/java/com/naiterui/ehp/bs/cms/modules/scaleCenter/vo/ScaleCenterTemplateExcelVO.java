package com.naiterui.ehp.bs.cms.modules.scaleCenter.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/11/3 14:34
 * @ClassName: ScaleCenterTemplateExcelVO
 * @Description : 量表中心模板Excel导入VO
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScaleCenterTemplateExcelVO {

    @ExcelProperty(value = "ID", index = 0)
    private Long id;

    /**
     * 量表中心模板ID
     */
    @ExcelProperty(value = "模板ID", index = 1)
    private Long templateId;

    /**
     * 量表中心模板名称
     */
    @ExcelProperty(value = "模板名称", index = 2)
    private String templateName;

    /**
     * 量表中心模板跳转路径
     */
    @ExcelProperty(value = "模板跳转路径", index = 3)
    private String templateUrl;

    /**
     * 量表中心模板描述
     */
    @ExcelProperty(value = "模板描述", index = 4)
    private String templateDesc;
}
