package com.drstrong.health.user.entity.scale;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;
import org.springframework.data.mongodb.core.mapping.Field;

import java.io.Serializable;
import java.util.Date;

/**
 * @Author Zan
 * @Create 2025/9/16 14:36
 * @ClassName: ScaleCenterCategoryDictEntity
 * @Description : 量表分类字典表
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@TableName("scale_center_category_dict")
public class ScaleCenterCategoryDictEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 分类类型（TOPIC-主题，MODEL-模块，SECTION-板块，自定义等）
     */
    private String categoryType;

    /**
     * 分类编码
     */
    private String categoryCode;

    /**
     * 分类名称
     */
    private String categoryName;

    /**
     * 分类副标题
     */
    @Field(value = "category_subtitle")
    private String categorySubtitle;

    /**
     * 分类图标
     */
    private String categoryIcon;

    /**
     * 父级分类ID（支持树形分类）
     */
    private Long parentId;

    /**
     * 排序值
     */
    private Integer sortOrder;

    /**
     * 状态：0-启用，1-禁用
     */
    private Integer categoryStatus;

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
