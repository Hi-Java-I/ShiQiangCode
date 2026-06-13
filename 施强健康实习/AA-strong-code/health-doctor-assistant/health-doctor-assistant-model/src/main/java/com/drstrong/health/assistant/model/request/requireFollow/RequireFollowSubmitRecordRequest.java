package com.drstrong.health.assistant.model.request.requireFollow;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @ClassName RequireFollowSubmitRecordRequest
 * @Description
 * @Author xuchenkang
 * @Date 2024/11/14 17:25
 */
@Data
public class RequireFollowSubmitRecordRequest implements Serializable {
    private static final long serialVersionUID = 202411141756523523L;

    @ApiModelProperty("患者用户中心id")
    @NotNull(message = "患者id不能为空")
    private Long ucPatientId;

    @ApiModelProperty("医生用户中心id")
    @NotNull(message = "医生id不能为空")
    private Long ucDoctorId;

    @ApiModelProperty("健管提交关联的工单id")
    @NotNull(message = "工单id不能为空")
    private Long businessWorkOrderId;

    @ApiModelProperty("是否需要跟踪标记 0：需要跟踪 1：无需跟踪（无需跟踪下面数据不需要传）")
    @NotNull(message = "跟踪标记不能为空")
    private Integer unFollowRecord;

    @ApiModelProperty("跟踪结果枚举")
    private Long followRecordType;

    @ApiModelProperty("跟踪结果详情")
    private String followRecordDetail;

    @ApiModelProperty("下次跟踪时间")
    private String followRecordNextTime;

    @ApiModelProperty("备注信息")
    private String remark;

    @ApiModelProperty("用户中心的用户id，根据token获取")
    private Long ucUserId;

    @ApiModelProperty("用户类型，根据token获取")
    private Integer role;
}
