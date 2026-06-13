package com.drstrong.health.cure.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * @Author: zsy
 * @Date: 2024/12/21 14:46
 */
@Data
@TableName("hospital_branch_info")
@ApiModel(value = "HospitalBranchInfo", description = "医院分院信息表")
public class HospitalBranchInfoEntity implements Serializable {

    private static final long serialVersionUID=1L;

    /**
     *  主键id
     */
    @ApiModelProperty("主键id")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     *  医院id(dr_hospital表id)
     */
    @ApiModelProperty("医院id(dr_hospital表id)")
    private Long hospitalId;

    /**
     *  医院名称
     */
    @ApiModelProperty("医院名称")
    private String hospitalName;

    /**
     *  分院名称
     */
    @ApiModelProperty("分院名称")
    private String subBranchName;

    /**
     *  分院id
     */
    @ApiModelProperty("分院id")
    private String subBranchId;

    /**
     *  0 启用 1禁用
     */
    @ApiModelProperty("0 启用 1禁用")
    private Integer whetherEnable;

    /**
     *  创建时间
     */
    @ApiModelProperty("创建时间")
    private Date createdAt;

    /**
     *  创建人
     */
    @ApiModelProperty("创建人")
    private Long createdBy;

    /**
     *  修改时间
     */
    @ApiModelProperty("修改时间")
    private Date changedAt;

    /**
     *  修改人
     */
    @ApiModelProperty("修改人")
    private Long changedBy;

    /**
     *  删除标记：0未删除，1已删除
     */
    @ApiModelProperty("删除标记：0未删除，1已删除")
    @TableLogic
    private Integer deleteFlag;

    /**
     *  医院具体实现类编码,预约挂号根据此编码获取实现类进行查询
     */
    @ApiModelProperty("医院具体实现类编码,预约挂号根据此编码获取实现类进行查询")
    private String strategyTypeCode;

    /**
     * 医生信息同步url
     */
    @ApiModelProperty("医生信息同步url")
    private String doctorInfoSyncUrl;

}