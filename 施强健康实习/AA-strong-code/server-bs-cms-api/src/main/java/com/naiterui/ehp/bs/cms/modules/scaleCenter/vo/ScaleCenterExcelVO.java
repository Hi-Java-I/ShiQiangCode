package com.naiterui.ehp.bs.cms.modules.scaleCenter.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/11/3 15:33
 * @ClassName: ScaleCenterExcelVO
 * @Description : 量表中心数据导入模板VO
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScaleCenterExcelVO {

    @ExcelProperty(value = "ID", index = 0)
    private Long id;

    /**
     * @see com.drstrong.health.user.enums.ScaleCenterTypeEnum
     */
    @ExcelProperty(value = "量表类型", index = 1)
    private Integer scaleType;

    /**
     * 量表中心模板ID
     */
    @ExcelProperty(value = "量表ID", index = 2)
    private Long scaleId;

    @ExcelProperty(value = "量表名称", index = 3)
    private String scaleName;

    /**
     * json序列化结构
     * [{\"title\":\"测评目的\",\"content\":\"筛查过去一周抑郁、焦虑、压力水平，为临床评估、科研分析及干预效果追踪提供依据；\"},
     * {\"title\":\"量表内容\",\"content\":\"核心维度含抑郁、焦虑、压力，覆盖负性情绪相关心理感受；\"},
     * {\"title\":\"适用人群\",\"content\":\"成人普通人群及疑似情绪困扰者；量表背景与权威性：基于负性情绪三维结构理论开发，信效度经广泛验证，是心理评估领域常用工具。\"},
     * {\"title\":\"测评理论\",\"content\":\"基于负性情绪三维结构理论，认为心理痛苦可划分为抑郁（低愉悦感）、焦虑（生理警觉）、应激（适应不良反应）三个独立维度，通过自评反映情绪调节与负性思维特征，量化心理困扰程度。\"}]
     */
    @ExcelProperty(value = "量表介绍", index = 4)
    private String scaleIntroduction;

    @ExcelProperty(value = "量表副标题", index = 5)
    private String scaleSubTitle;

    @ExcelProperty(value = "量表封面图URL", index = 6)
    private String scaleCoverUrl;

    @ExcelProperty(value = "量表排序值", index = 7)
    private Integer scaleSort;

    @ExcelProperty(value = "量表自拟标题", index = 8)
    private String scaleSelfDesignName;

    @ExcelProperty(value = "量表使用数量", index = 9)
    private Long scaleUsageCount;

    @ExcelProperty(value = "量表题目数", index = 10)
    private Integer scaleQuestionNum;

}
