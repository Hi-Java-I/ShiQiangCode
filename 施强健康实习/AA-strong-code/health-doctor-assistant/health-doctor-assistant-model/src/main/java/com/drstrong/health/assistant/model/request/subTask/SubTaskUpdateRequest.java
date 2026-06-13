package com.drstrong.health.assistant.model.request.subTask;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gujiadi@cnstrong.cn
 * @since 2024/7/3
 */
@Data
public class SubTaskUpdateRequest {

    @ApiModelProperty("任务ID")
    private Long taskId;

    @ApiModelProperty("业务类型")
    private String subTaskBusinessType;

    @ApiModelProperty("业务json数据")
    private String subTaskBusinessData;

    @ApiModelProperty("操作枚举 0 已知晓 1修改复诊日期 2确认无法联系")
    private Integer operatorEnum;

    @ApiModelProperty("操作人ucUserId")
    private Long operatorUcUserId;

    @ApiModelProperty("操作人名字")
    private String operatorName;

    @ApiModelProperty("完成标识 1 自动完成 2 手动完成")
    private Integer finishFlag;

    @ApiModelProperty("状态枚举，专门为工单适配")
    private Integer taskStatus;

    @ApiModelProperty("工单ID")
    private Long workOrderId;

    @ApiModelProperty("是否修改复诊日 0-未修改 1-已修改  -1-未更新版本 未填写")
    private Integer modifyReserveDateFlag;

    @ApiModelProperty("复诊预约入口  1-处方 2-推送补充诊疗记录卡片 3-患者档案补充诊疗记录  4-复诊预约")
    private Integer reserveEntry;

    /****************************************专门为复诊提醒工单质检场景设置的参数，注意使用情况 ****************************************/
    @ApiModelProperty(value = "是否需要进行质检")
    private Boolean hasQualityInspection = Boolean.FALSE;

    @ApiModelProperty("用户中心id")
    private Long ucUserId;

    @ApiModelProperty("用户中心角色")
    private Integer role;

    @ApiModelProperty("备注")
    private String remarks;

    @ApiModelProperty("操作时间  用于缓存中 记录该操作时间")
    private String operationTime;
}
