package com.drstrong.health.imapi.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * 群聊成员基本信息
 * @author xushaohua
 */
@Data
@Accessors(chain = true)
public class AllGroupMemberVO {

    /**
     *  所有成员信息
     */
    @ApiModelProperty(value = "所有成员信息",required = true)
    private List<GroupMemberInfoVO> allMemberInfos;

    @ApiModelProperty(value = "医生用户中心id",required = true)
    private Long ucDoctorId;

    @ApiModelProperty(value = "患者用户中心id",required = true)
    private Long ucPatientId;

    @ApiModelProperty(value = "患者老id",required = true)
    private Long patientId;

    @ApiModelProperty(value = "医生老id",required = true)
    private Long doctorId;
}
