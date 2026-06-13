package com.naiterui.ehp.bs.cms.modules.wms.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseEntity;

import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * sku图片
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("p_sku_image")
public class SkuImage extends BaseEntity {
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
     * 商品id
     */
    private Long skuId;

    /**
     * 文件路径
     */
    private String path;

    /**
     * 文件类型 1：大图 2：缩略图
     */
    private Integer type;

}
