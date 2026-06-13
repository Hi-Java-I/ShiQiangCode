package com.naiterui.ehp.bs.cms.modules.mall.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.util.Date;

@Data
public class PostSaleImageVO implements java.io.Serializable {
    /**
     * 大图
     */
    public static final int TYPE_BIG = 1;
    /**
     * 缩略图
     */
    public static final int TYPE_THUMB = 2;
    /**
     * 大图尺寸
     */
    public static final String TYPE_BIG_SIZE = "800X800";
    /**
     * 缩略图尺寸
     */
    public static final String TYPE_THUMB_SIZE = "400X400";
    /**
     * 主键
     */
    @ApiModelProperty(value = "主键")
    private Long id;

    /**
     * 商品id
     */
    @ApiModelProperty(value = "商品id")
    private Long postsaleId;
    /**
     * 图片编号
     */
    @ApiModelProperty(value = "图片编号")
    private Integer imgNum;
    /**
     * 文件路径
     */
    @ApiModelProperty(value = "文件路径")
    private String path;

    /**
     * 文件类型 1：大图 2：缩略图 3:icon
     */
    @ApiModelProperty(value = "文件类型")
    private Integer type;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private Date createdAt;

    /**
     * 创建人
     */
    @ApiModelProperty(value = "创建人")
    private String createdBy;

    /**
     * 修改时间
     */
    @ApiModelProperty(value = "修改时间")
    private Date changedAt;

    /**
     * 修改人
     */
    @ApiModelProperty(value = "修改人")
    private String changedBy;


}
