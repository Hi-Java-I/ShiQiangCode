package com.drstrong.health.assistant.model.request.pool;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2023/8/10
 */
@Data
public class DoctorPoolRequest {

    @ApiModelProperty("BD ID")
    private Long bdId;

    @ApiModelProperty("患者用户中心ID")
    private Long ucPatientId;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("注册开始时间")
    private String startTime;

    @ApiModelProperty("注册结束时间")
    private String endTime;

    @ApiModelProperty("科室ID")
    private Long deptId;

    @ApiModelProperty("城市ID")
    private Long cityId;

    @ApiModelProperty("平台状态")
    private Integer recordStatus;

    @ApiModelProperty("注销状态")
    private Integer isCancel;

    @ApiModelProperty("认证状态")
    private Integer status;

    @ApiModelProperty("职业类型")
    private Integer careerType;

    @ApiModelProperty(value = "分页参数：页码 不填默认为1", required = false)
    private Integer pageNo = 1;

    @ApiModelProperty(value = "分页参数：每页数据条数 不填默认为20", required = false)
    private Integer pageSize = 20;

}
