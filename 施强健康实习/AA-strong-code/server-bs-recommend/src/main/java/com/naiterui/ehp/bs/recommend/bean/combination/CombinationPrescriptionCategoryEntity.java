package com.naiterui.ehp.bs.recommend.bean.combination;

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
 * @Create 2025/5/8 15:52
 * @ClassName: CombinationPrescriptionCategoryEntity
 * @Description : 组合方关联分类表
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@TableName(value = "combination_prescription_category", autoResultMap = true)
public class CombinationPrescriptionCategoryEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 分类类型（1:所有科室，2:所有常用诊断，3:科室关联科室，4:科室关联常用诊断）
     */
    @TableField(value = "classification_type")
    private Integer classificationType;

    /**
     * 业务ID（科室ID）
     */
    private Long businessId;

    /**
     * 关联ID（科室ID、常用诊断ID）
     */
    private Long associationId;

    /**
     * 排序值
     */
    private Integer sort;

    /**
     * 各个科室对应的bannerURL
     */
    private String bannerUrl;

    /**
     * banner点击跳转详情(医生端)
     */
    @TableField(value = "banner_jump_link")
    private String bannerJumpLink;

    /**
     * banner点击跳转详情(BD端)
     */
    @TableField(value = "banner_jump_link_bd")
    private String bannerJumpLinkBd;

    /**
     * 版本号
     */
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
