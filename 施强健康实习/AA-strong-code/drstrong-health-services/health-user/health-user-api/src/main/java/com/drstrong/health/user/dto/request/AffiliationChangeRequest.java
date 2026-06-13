package com.drstrong.health.user.dto.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;

@Data
public class AffiliationChangeRequest {

    @ApiModelProperty("参与主体类型：2-医生，101-医生团队")
    @NotNull(message = "参与主体类型不能为空")
    private Integer participantType;

    @ApiModelProperty("参与主体ID")
    @NotNull(message = "参与主体ID不能为空")
    private Long participantId;

    @ApiModelProperty("归属对象类型：1-项目，2-医生团队")
    @NotNull(message = "归属对象类型不能为空")
    private Integer affiliationType;

    @ApiModelProperty("归属对象ID")
    @NotNull(message = "归属对象ID不能为空")
    private Long affiliationId;

    @ApiModelProperty("行为类型：1-加入，2-退出")
    @NotNull(message = "行为类型不能为空")
    private Integer actionType;

    @ApiModelProperty("操作时间")
    @NotNull(message = "操作时间不能为空")
    private Date actionTime = new Date();

    @ApiModelProperty("操作原因（如主动加入、管理员移除等）")
    private String reason;

    @ApiModelProperty("备注")
    private String remarks;

    @ApiModelProperty("操作人ID")
    private Long operatorId;

    @ApiModelProperty("操作人类型：0-系统 ")
    private Integer operatorType;

    @ApiModelProperty("审批记录ID，未走审批传0")
    private Long approvalId = 0L;

    @ApiModelProperty("修改人")
    private Long changedBy;

    // --------------------- 静态常量定义 ---------------------

    /**
     * 参与主体类型
     */
    public static final int PARTICIPANT_TYPE_DOCTOR = 2;
    public static final int PARTICIPANT_TYPE_TEAM = 101;

    /**
     * 归属对象类型
     */
    public static final int AFFILIATION_TYPE_PROJECT = 1;
    public static final int AFFILIATION_TYPE_TEAM = 2;

    /**
     * 行为类型
     */
    public static final int ACTION_TYPE_JOIN = 1;
    public static final int ACTION_TYPE_QUIT = 2;

    /**
     * 操作人类型
     */
    public static final int OPERATOR_TYPE_SYSTEM = 0;
}
