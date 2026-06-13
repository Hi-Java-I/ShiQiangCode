package com.drstrong.health.common.vo.scaleCenter;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/11/3 16:37
 * @ClassName: ImportScaleCenterVO
 * @Description : 导入量表中心数据VO
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ImportScaleCenterVO {

    private Long id;

    private Integer scaleType;

    /**
     * 量表中心模板ID
     */
    private Long scaleId;

    private String scaleName;

    /**
     * json序列化结构
     * [{\"title\":\"测评目的\",\"content\":\"筛查过去一周抑郁、焦虑、压力水平，为临床评估、科研分析及干预效果追踪提供依据；\"},
     * {\"title\":\"量表内容\",\"content\":\"核心维度含抑郁、焦虑、压力，覆盖负性情绪相关心理感受；\"},
     * {\"title\":\"适用人群\",\"content\":\"成人普通人群及疑似情绪困扰者；量表背景与权威性：基于负性情绪三维结构理论开发，信效度经广泛验证，是心理评估领域常用工具。\"},
     * {\"title\":\"测评理论\",\"content\":\"基于负性情绪三维结构理论，认为心理痛苦可划分为抑郁（低愉悦感）、焦虑（生理警觉）、应激（适应不良反应）三个独立维度，通过自评反映情绪调节与负性思维特征，量化心理困扰程度。\"}]
     */
    private String scaleIntroduction;

    private String scaleSubTitle;

    private String scaleCoverUrl;

    private Integer scaleSort;

    private String scaleSelfDesignName;

    private Long scaleUsageCount;

    private Integer scaleQuestionNum;
}
