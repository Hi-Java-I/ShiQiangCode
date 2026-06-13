package com.drstrong.health.user.entity.scale;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * @Author Zan
 * @Create 2025/9/16 14:13
 * @ClassName: ScaleCenterEntity
 * @Description : 量表中心主表
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@TableName("scale_center")
public class ScaleCenterEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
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
    @TableField(value = "first_scale_name_pinyin")
    private String firstScaleNamePinyin;

    /**
     * 量表拼音（全拼）
     */
    @TableField(value = "full_scale_name_pinyin")
    private String fullScaleNamePinyin;

    /**
     * 版本号
     */
    @Version
    private Integer version;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 逻辑删除位：0-未删除，1-已删除
     */
    @TableLogic
    private Integer delFlag;
}
