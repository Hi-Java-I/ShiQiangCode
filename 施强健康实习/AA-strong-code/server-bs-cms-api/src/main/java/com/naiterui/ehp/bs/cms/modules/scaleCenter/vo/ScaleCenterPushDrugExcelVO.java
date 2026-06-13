package com.naiterui.ehp.bs.cms.modules.scaleCenter.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/11/10 11:58
 * @ClassName: ScaleCenterPushDrugExcelVO
 * @Description : 量表中心关联推药数据导入模板VO
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScaleCenterPushDrugExcelVO {

    @ExcelProperty(value = "ID", index = 0)
    private Long id;

    @ExcelProperty(value = "量表中心ID", index = 1)
    private Long scaleCenterId;

    @ExcelProperty(value = "推荐标题", index = 2)
    private String pushDrugTitle;

    /**
     * 使用 “ // ” 进行分隔对应的诊断
     */
    @ExcelProperty(value = "关联推荐诊断信息", index = 3)
    private String diagnosisInfo;

    @ExcelProperty(value = "关联推荐证型信息", index = 4)
    private String chineseDiagnosisInfo;
}
