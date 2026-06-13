package com.drstrong.health.user.dto.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 活动量表推送request
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 20:10 2025/3/13
 * @description ：活动量表推送request
 */
@Data
@Accessors(chain = true)
public class ActivityProjectScaleRecordPushRequest {

    /**
     * 项目编码
     */
    private String projectCode;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 推送人类型
     */
    private Integer pushUserType;

    /**
     * 推送人id
     */
    private Long pushUcUserId;

    /**
     * 表单id
     */
    private Long scaleId;

    /**
     * 表单版本号
     */
    private Integer scaleVersion;

    /**
     * 推送群组id
     */
    private String groupId;

    /**
     * 用户中心的用户id
     */
    private Long ucUserId;

    /**
     * 用户类型：1患者、2医生、3销售、4医助
     */
    private Integer userType;

    @ApiModelProperty("医助随访计划Id：随访子计划ID，用于适配随访计划")
    private Long adPlanId;
}
