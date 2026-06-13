package com.drstrong.health.user.vo.scale;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @Author Zan
 * @Create 2025/10/14 10:03
 * @ClassName: ScaleCenterSendRecordVO
 * @Description : 量表中心发送记录VO
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScaleCenterSendRecordVO {

    @ApiModelProperty("ID")
    private Long id;

    @ApiModelProperty("发送人角色ID")
    private Integer sendUserType;

    @ApiModelProperty("发送人用户中心ID")
    private Long sendUserId;

    @ApiModelProperty("接收人角色ID")
    private Integer receiveUserType;

    @ApiModelProperty("接收人用户中心ID")
    private Long receiveUserId;

    @ApiModelProperty("量表中心ID")
    private Long scaleCenterId;

    @ApiModelProperty("量表模板ID")
    private Long scaleId;

    @ApiModelProperty("量表中心结果ID（初始化）")
    private Long scaleResultId;

    @ApiModelProperty("医生用户中心ID")
    private Long ucDoctorId;

    @ApiModelProperty("患者用户中心ID")
    private Long ucPatientId;

    @ApiModelProperty("创建时间")
    private Date createdAt;

    /**
     * 目前只有医生端发送量表的时候，插入日志的时候使用，为了给前端作区分
     */
    @ApiModelProperty("业务类型")
    private Integer businessType;
}
