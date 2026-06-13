package com.drstrong.health.cure.entity.servicepack;
import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.Date;

/**
*
*  @author wuheng
*/
@Data
@Slf4j
@Accessors(chain = true)
@TableName("cure_reserve_log")
@Builder
public class CureReserveLog implements Serializable {

    private static final long serialVersionUID = 1731547276083L;


    /**
    * 主键
    * isNullAble:0
    */
    @TableId(value = "id",type = IdType.AUTO)
    private Long id;

    /**
    * 预约单id
    * isNullAble:0,defaultVal:0
    */
    @ApiModelProperty(value = "预约单id")
    private Long reserveId;

    /**
    * 预约单与线下挂号是否一致 0 不一致  1 一致
    * isNullAble:0,defaultVal:0
    */
    @ApiModelProperty(value = "预约单与线下挂号是否一致 0 不一致  1 一致")
    private Integer reserveDataFlag;

    /**
    * 原预约日期
    * isNullAble:0
    */
    @ApiModelProperty(value = "原预约日期")
    private Date oldReserveDate;

    /**
    * 新预约日期
    * isNullAble:1
    */
    @ApiModelProperty(value = "新预约日期")
    private Date newResereDate;

    /**
    * 1 上午 2下午
    * isNullAble:1
    */
    @ApiModelProperty(value = "1 上午 2下午")
    private Integer newRevisitDateType;

    /**
    * 创建时间
    * isNullAble:0
    */
    @ApiModelProperty(value = "创建时间")
    @TableField(fill = FieldFill.INSERT)
    private Date createdAt;

    /**
    * 修改时间
    * isNullAble:0
    */
    @ApiModelProperty(value = "修改时间")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateAt;

    /**
    * 创建人
    * isNullAble:0,defaultVal:0
    */
    @ApiModelProperty(value = "创建人")
    private Long createdBy;

    /**
    * 修改人
    * isNullAble:0,defaultVal:0
    */
    @ApiModelProperty(value = "修改人")
    private Long updateBy;

    /**
    * 逻辑删除 0 未删除 1 删除
    * isNullAble:0,defaultVal:0
    */
    @ApiModelProperty(value = "逻辑删除 0 未删除 1 删除")
    @TableLogic
    private Integer isDeleted;

    /**
    * 1、线上 2 线下
    * isNullAble:0,defaultVal:0
    */
    @ApiModelProperty(value = "1、线上 2 线下")
    private Integer newRevisitType;

    /**
     * 患者ucid
     */
    @ApiModelProperty(value = "患者ucid")
    private Long ucPatientId;

    /**
     * 医生ucid
     */
    @ApiModelProperty(value = "医生ucid")
    private Long ucDoctorId;



}
