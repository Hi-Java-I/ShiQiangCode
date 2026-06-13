package com.drstrong.health.common.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @Author: zsy
 * @Date: 2025/5/19 10:40
 */
@Data
public class PatientCaseInfoRequest implements Serializable {
    /**
     * 主键id
     */
    @ApiModelProperty("主键id")
    private Long id;

    /**
     *  医生ID
     */
    @ApiModelProperty("医生ID")
    @NotNull(message = "医生ID不能为空")
    private Long doctorId;

    /**
     *  医生用户ID
     */
    @ApiModelProperty("医生用户ID")
    @NotNull(message = "医生用户ID不能为空")
    private Long ucDoctorId;

    /**
     *  医生团队ID
     */
    @ApiModelProperty("医生团队ID")
    @NotNull(message = "医生团队ID不能为空")
    private Long doctorTeamId;

    /**
     *  患者ID
     */
    @ApiModelProperty("患者ucID")
    @NotNull(message = "患者ucID不能为空")
    private Long ucPatientId;

    /**
     *  小结内容
     */
    @ApiModelProperty("小结内容")
    @NotBlank(message = "小结内容不能为空")
    private String summary;

    /**
     *  聊天记录ids
     */
    @ApiModelProperty("聊天记录ids")
    private List<Long> imMsgId;

    /**
     *  治疗方案ids
     */
    @ApiModelProperty("治疗方案ids")
    private List<String> recomIds;

    /**
     *  指导意见
     */
    @ApiModelProperty("指导意见")
    private String guidanceAdvice;

    /**
     *  成员id
     */
    @ApiModelProperty("成员id")
    @NotNull(message = "成员id不能为空")
    private Long teamMemberUcId;

    /**
     *  成员角色
     */
    @ApiModelProperty("成员角色")
    @NotNull(message = "成员角色不能为空")
    private Integer teamMemberRole;
    /**
     *  问诊id
     */
    @ApiModelProperty("问诊id")
    private Long sessionId;
    /**
     *  备注
     */
    @ApiModelProperty("备注")
    private String remarks;


}
