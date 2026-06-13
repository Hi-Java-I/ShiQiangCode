package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("p_sku_image")
public class SkuImageEntity implements java.io.Serializable {
    private static final long serialVersionUID = -4641266825839036854L;
    /**
     * 大图
     */
    public static final int TYPE_BIG = 1;
    /**
     * 缩略图
     */
    public static final int TYPE_THUMB = 2;
    /**
     * ICON
     */
    public static final int TYPE_ICON = 3;
    /**
     * 大图尺寸
     */
    public static final String TYPE_BIG_SIZE = "800X800";
    /**
     * 缩略图尺寸
     */
    public static final String TYPE_THUMB_SIZE = "400X400";
    /**
     * ICON尺寸
     */
    public static final String TYPE_ICON_SIZE = "100X100";
    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 商品id
     */
    private Long skuId;

    /**
     * 文件路径
     */
    private String path;

    /**
     * 文件类型 1：大图 2：缩略图 3:icon
     */
    private Integer type;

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
