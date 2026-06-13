package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * @author zhoupeipei
 * @date 2019-05-17 14:53
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("p_category")
public class Category implements Serializable {
    private static final long serialVersionUID = 8225331950302133356L;

    /**
     * 中西药品顶级父分类ID值（新版本）
     */
    public static final Long MEDICINE_TOP_PARENT_ID_NEW = 0L;
    /**
     * 中西药品顶级父分类ID值（旧版本）
     */
    public static final Long MEDICINE_TOP_PARENT_ID_OLD = -1L;
    /**
     * 健康用品顶级父分类ID值：旧版本
     */
    public static final Long HEALTH_PRODUCT_TOP_PARENT_ID = -2L;

    public static final Integer STATUS_DISABLE = 0;
    public static final Integer STATUS_ENABLE = 1;

    /**
     * 主键
     */
    private Long id;

    /**
     * 上级分类id，为0代表当前分类为一级
     */
    private Long parentId;

    /**
     * 分类名
     */
    private String name;

    /**
     * 节子结点数量
     */
    private Integer leafCount;

    /**
     * 路径ID列表，以逗号分隔
     */
    private String idPath;

    /**
     * 路径名称列表，以逗号分隔
     */
    private String namePath;

    /**
     * 分类级别：以1开始
     */
    private Integer level;

    /**
     * 排序号
     */
    private Integer orderNumber;

    /**
     * 状态：1-启用，0-禁用, -1-删除
     */
    private Integer status;

    /**
     * 已关联商品数量
     */
    private Integer pNumber;

    /**
     * icon图标
     */
    private String icon;

    /**
     * 描述
     */
    private String description;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private String createdBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 修改人
     */
    private String changedBy;

    /**
     * 乐观锁
     */
    private Integer version;

}
