package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.Version;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Accessors(chain = true)
@JsonIgnoreProperties(ignoreUnknown = true)
@TableName("activity_project_org")
public class ActivityProjectOrgEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("id")
    @TableId(type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("父机构id")
    private Long parentOrgId;

    @ApiModelProperty("机构层级，1-表示一级，2-表示二级，以此类推")
    private Integer orgLevel;

    @ApiModelProperty("项目id")
    private Long projectId;

    @ApiModelProperty("机构类型 0普通机构 1随项目初始化机构")
    private Integer orgType;

    @ApiModelProperty("机构编码")
    private String orgCode;

    @ApiModelProperty("机构名称")
    private String orgName;

    @ApiModelProperty("负责人")
    private String leaderName;

    @ApiModelProperty("计划任务数")
    private Integer planTaskCount;

    @ApiModelProperty("医生二维码")
    private String doctorQrcode;

    @ApiModelProperty("患者二维码")
    private String patientQrcode;

    @ApiModelProperty("项目患者端banner图片")
    private String projectImgUrl;

    @ApiModelProperty("项目医生banner图片")
    private String projectDoctorImgUrl;

    @ApiModelProperty("项目介绍图片")
    private String projectInfoImgUrl;

    @ApiModelProperty("医生注册页面图片")
    private String projectDoctorRegisterImgUrl;

    @ApiModelProperty("版本号")
    @Version
    private Integer version;

    @ApiModelProperty("创建人")
    private Long createdBy;

    @ApiModelProperty("创建时间")
    @TableField(fill = FieldFill.INSERT)
    private Date createdAt;

    @ApiModelProperty("修改人")
    private Long changedBy;

    @ApiModelProperty("修改时间")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date changedAt;

    @ApiModelProperty("是否删除 0：正常 1：删除")
    @TableLogic
    private Integer delFlag;

}
