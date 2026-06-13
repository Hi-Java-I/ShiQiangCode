package com.naiterui.ehp.bs.cms.modules.wms.entity;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 商品申请操作日志
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("p_product_apply_log")
public class ProductApplyLog implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    @TableId
    @ApiModelProperty(value = "主键ID")
    private Long id;
    
    @ApiModelProperty(value = "商品申请ID")
    private Long applyId;
    
    @ApiModelProperty(value = "操作行为")
    private String operation;

    @ApiModelProperty(value = "操作详情")
    private String detail;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "操作时间")
    private Date createdAt;

    @TableField(fill = FieldFill.INSERT)
    @ApiModelProperty(value = "操作人")
    private String createdBy;
    
}
