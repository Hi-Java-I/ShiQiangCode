package com.naiterui.ehp.bs.doctor.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.drstrong.health.common.enums.YesNoEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 医生坐诊机构信息
 */
@Accessors(chain = true)
@Data
@TableName("dr_outpatient_info")
@ApiModel("医生坐诊机构信息实体")
public class DrOutpatientInfo {

    public static final Integer DEFAULT_REGISTER_FLAG = 1;

    @TableId(value = "id", type = IdType.AUTO)
    @ApiModelProperty("自增主键")
    private Long id;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("医生UCID")
    private Long ucDoctorId;

    @ApiModelProperty("医院ID")
    private Long hospitalId;

    @ApiModelProperty("医院简称")
    private String simpleHospitalName;

    @ApiModelProperty("预约挂号开关:0-开，1-关")
    private Integer registerFlag;

    @ApiModelProperty("第一执业医院:0-否，1-是")
    private Integer firstHospitalFlag;

    @ApiModelProperty("出诊时间")
    private String consultationTime;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("创建人")
    private Long createdBy;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    @ApiModelProperty("修改人")
    private Long changedBy;

    @ApiModelProperty("修改时间")
    private Date changedAt;

    @ApiModelProperty("是否删除（0：未删除，1：删除）")
    @TableLogic
    private Boolean delFlag;

    public static DrOutpatientInfo buildDefault() {
        DrOutpatientInfo drOutpatientInfo = new DrOutpatientInfo();
        drOutpatientInfo.setDelFlag(Boolean.FALSE);
        drOutpatientInfo.setFirstHospitalFlag(YesNoEnum.NO.getValue());
        return drOutpatientInfo;
    }
}