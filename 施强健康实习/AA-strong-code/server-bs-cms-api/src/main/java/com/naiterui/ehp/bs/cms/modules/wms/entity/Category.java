package com.naiterui.ehp.bs.cms.modules.wms.entity;

import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseTree;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("p_category")
@ApiModel(description = "展示分类分类")
public class Category extends BaseTree implements Serializable {
    private static final long serialVersionUID = 8225331950302133356L;

    /** 中西药品顶级父分类ID值（新版本） */
    public static final Long MEDICINE_TOP_PARENT_ID_NEW = 0L;
    /** 中西药品顶级父分类ID值（旧版本） */
    public static final Long MEDICINE_TOP_PARENT_ID_OLD = -1L;
    /** 健康用品顶级父分类ID值：旧版本 */
    public static final Long HEALTH_PRODUCT_TOP_PARENT_ID = -2L;
    
    /**
     * 最大分类级别
     */
    public static final Integer MAX_LEVEL = 3;
    
    public static final Integer STATUS_DISABLE = 0;
    public static final Integer STATUS_ENABLE = 1;
    
    @ApiModelProperty(value = "分类名")
    private String name;

    @ApiModelProperty(value = "节子结点数量")
    private Integer leafCount = 0;
    
    @ApiModelProperty(value = "路径ID列表，以逗号分隔")
    private String idPath;
    
    @ApiModelProperty(value = "路径名称列表，以逗号分隔")
    private String namePath;
    
    @ApiModelProperty(value = "分类级别：以1开始")
    private Integer level = 0;
    
    @ApiModelProperty(value = "排序号")
    private Integer orderNumber = 0;
    
    @ApiModelProperty(value = "状态：1-启用，0-禁用, -1-删除")
    private Integer status;
    
    @ApiModelProperty(value = "已关联商品数量")
    private Integer pNumber = 0;

    @ApiModelProperty(value = "icon图标")
    private String icon;
    
    @ApiModelProperty(value = "描述")
    private String description;

}
