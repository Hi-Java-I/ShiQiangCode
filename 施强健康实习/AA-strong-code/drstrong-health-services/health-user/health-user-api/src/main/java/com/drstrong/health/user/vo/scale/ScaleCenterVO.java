package com.drstrong.health.user.vo.scale;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author Zan
 * @Create 2025/9/18 16:33
 * @ClassName: ScaleCenterVO
 * @Description : 量表中心详情VO
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel(value = "量表中心详情VO")
public class ScaleCenterVO {

    /**
     * 主键
     */
    private Long id;

    /**
     * 类型（1-健康老随访量表，2-中台量表中心）
     */
    private Integer scaleType;

    /**
     * 量表ID（健康老随访量表ID、量表中心量表模板ID）
     */
    private Long scaleId;

    /**
     * 量表跳转路径
     */
    private String scaleUrl;

    /**
     * 量表名称
     */
    private String scaleName;

    /**
     * 量表介绍
     */
    private String scaleIntroduction;

    /**
     * 量表副标题
     */
    private String scaleSubtitle;

    /**
     * 量表封面图URL
     */
    private String scaleCoverImg;

    /**
     * 量表排序值
     */
    private Integer scaleSort;

    /**
     * 量表题目数
     */
    private Integer scaleQuestionNum;

    /**
     * 量表自拟标题
     */
    private String selfDesignName;

    /**
     * 量表使用数量（填写数量）
     */
    private Long scaleUsageCount;

    /**
     * 量表中心模板量表状态，0-启用，1-禁用
     */
    private Integer scaleCenterStatus;

    /**
     * 量表拼音（首字符大写）
     */
    private String firstScaleNamePinyin;

    /**
     * 量表拼音（全拼）
     */
    private String fullScaleNamePinyin;
}
