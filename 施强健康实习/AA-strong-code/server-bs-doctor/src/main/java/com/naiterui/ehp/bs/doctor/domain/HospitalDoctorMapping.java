package com.naiterui.ehp.bs.doctor.domain;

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
 * @Date: 2024/12/9 9:37
 */
@Data
@TableName("hospital_doctor_mapping")
@ApiModel(value = "HospitalDoctorMapping", description = "医院医生映射表")
public class HospitalDoctorMapping implements Serializable {

    private static final long serialVersionUID=1L;

    /**
     *  主键id
     */
    @ApiModelProperty("主键id")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     *  医院医生id
     */
    @ApiModelProperty("医院医生id")
    private String hospitalDoctorId;

    /**
     *  医生姓名
     */
    @ApiModelProperty("医生姓名")
    private String doctorName;

    /**
     *  医生用户中心id
     */
    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;

    /**
     *  医生id
     */
    @ApiModelProperty("医生id")
    private Long doctorId;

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
     *  医院科室id
     */
    @ApiModelProperty("医院科室id")
    private String hospitalDeptId;

    /**
     *  医院科室名称
     */
    @ApiModelProperty("医院科室名称")
    private String hospitalDeptName;

    /**
     *  分院id
     */
    @ApiModelProperty("分院id")
    private String subBranchId;

    /**
     *  分院名称
     */
    @ApiModelProperty("分院名称")
    private String subBranchName;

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

}