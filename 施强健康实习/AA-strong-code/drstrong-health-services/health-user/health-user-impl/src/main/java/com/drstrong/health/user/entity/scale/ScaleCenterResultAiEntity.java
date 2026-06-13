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
 * @Create 2025/11/24 12:00
 * @ClassName: ScaleCenterResultAiEntity
 * @Description : 量表中心测评结果AI表
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@TableName("scale_center_result_ai")
public class ScaleCenterResultAiEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 量表中心量表ID
     */
    private Long scaleCenterId;

    /**
     * 量表中心测评结果ID
     */
    private Long scaleResultId;

    /**
     * 是否生成AI温暖话术，0-未生成，1-已生成
     */
    private Integer warmContentStatus;

    /**
     * AI温暖话术
     */
    private String warmContent;

    /**
     * 是否生成AI推荐药品理由，0-未生成，1-已生成
     */
    private Integer drugRecommendStatus;

    /**
     * AI推荐药品理由
     */
    private String drugRecommendReason;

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
