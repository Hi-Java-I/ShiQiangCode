package com.naiterui.ehp.bs.cms.modules.sys.entity;

import com.baomidou.mybatisplus.annotation.SqlCondition;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.naiterui.ehp.bs.cms.common.entity.BaseTree;
import com.naiterui.ehp.bs.cms.common.json.FormatOriginalType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 数据字典
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("dict")
public class Dict extends BaseTree implements Serializable {
    private static final long serialVersionUID = 1314169789079603883L;

    /**
     * 字典名称
     */
//    @TableField(condition = SqlCondition.LIKE, strategy = FieldStrategy.NOT_EMPTY)
    @TableField(condition = SqlCondition.LIKE)
    private String name;
    /**
     * 字典类型
     */
    private String type;
    /**
     * 字典码
     */
    @FormatOriginalType
    private String code;
    /**
     * 字典值
     */
    private String value;
    /**
     * 排序
     */
    private Integer orderNum;
    /**
     * 备注
     */
    private String remark;
    /**
     * 删除标记 -1：已删除 0：正常
     */
    @TableLogic
    private Integer delFlag;

    @ApiModelProperty(value = "icon图片路径")
    private String url;
}
