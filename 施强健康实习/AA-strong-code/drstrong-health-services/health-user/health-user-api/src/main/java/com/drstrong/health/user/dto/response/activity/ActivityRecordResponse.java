package com.drstrong.health.user.dto.response.activity;

import com.drstrong.health.user.dto.response.SkipFlagInfoVO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
public class ActivityRecordResponse {
    /**
     * 记录id
     */
    private Long id;

    /**
     * 项目id
     */
    private Long projectId;

    /**
     * 项目编码
     */
    private String projectCode;

    /**
     * 机构id
     */
    private Long orgId;

    /**
     * 用户类型
     */
    private Integer userType;

    /**
     * 用户中心用户id
     */
    private Long ucUserId;

    /**
     * 填写时间
     */
    private Date writingAt;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 患者id
     */
    private Long patientId;

    /**
     * 推送用户类型
     */
    private Integer pushUserType;

    /**
     * 推送用户中心用户id
     */
    private Long pushUcUserId;

    /**
     *  就诊人ID
     */
    private Long patientProfileId;


    /**
     * 量表id
     */
    private Long scaleId;

    /**
     * 量表结果id
     */
    private Long scaleResultId;

    /**
     * 量表状态
     */
    private Integer scaleStatus;

    /**
     * 推荐医生
     */
    private Long recommendUcDoctorId;

    /**
     * 推送时间
     */
    private Date createdAt;

    /**
     * 量表识别图片
     */
    private List<String> scaleImages;

    /**
     * 推送IM的群组号
     */
    private String imGroupId;
    /**
     * 绑定状态：0-待绑定 1-绑定中 2-绑定成功 3-未接诊
     */
    private Integer bindStatus;

    @ApiModelProperty(value = "页面跳转信息")
    private SkipFlagInfoVO skipFlagInfoVO;

    /**
     * 目前只有医生端发送量表的时候，插入日志的时候使用，为了给前端作区分
     */
    @ApiModelProperty("业务类型")
    private Integer businessType;

    @ApiModelProperty("额外消息")
    private ExtraInfo extraInfo;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    @ApiModel("额外信息对象")
    public static class ExtraInfo {

        @ApiModelProperty("医助随访计划Id：随访子计划ID")
        private Long adPlanId;
    }
}
