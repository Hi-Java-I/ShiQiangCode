package com.naiterui.ehp.bs.cms.modules.scaleCenter.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/11/10 13:46
 * @ClassName: ScaleCenterDrugSettingExcelVO
 * @Description :  量表中心关联推荐药品配置数据导入模板VO
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScaleCenterDrugSettingExcelVO {

    @ExcelProperty(value = "ID", index = 0)
    private Long id;

    @ExcelProperty(value = "量表中心ID", index = 1)
    private Long scaleCenterId;

    @ExcelProperty(value = "关联推荐方ID", index = 2)
    private Long combinationId;

    @ExcelProperty(value = "关联药品类型", index = 3)
    private Integer businessType;

    @ExcelProperty(value = "关联药品Code", index = 4)
    private String businessCode;

    @ExcelProperty(value = "关联药品名称", index = 5)
    private String businessName;

    @ExcelProperty(value = "关联药品描述", index = 6)
    private String businessDesc;

    @ExcelProperty(value = "关联药品图片", index = 7)
    private String businessImg;
}
