package com.drstrong.health.assistant.dto;

import com.drstrong.health.assistant.entity.AdSubTaskRecord;
import com.drstrong.health.assistant.entity.AdSubTaskRecordLog;
import com.drstrong.health.assistant.enums.SubWorkOrderEventTypeEnum;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author Zan
 * @Create 2025/7/31 10:03
 * @ClassName: RepairSubTaskDTO
 * @Description : 修复子工单埋点
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("修复子工单埋点DTO")
public class RepairSubTaskDTO {

    @ApiModelProperty("子工单操作类型")
    private SubWorkOrderEventTypeEnum subWorkOrderEventTypeEnum;

    @ApiModelProperty("子待办List")
    private List<AdSubTaskRecord> adSubTaskRecordList;

    @ApiModelProperty("子待办日志List（可能为空）")
    private List<AdSubTaskRecordLog> adSubTaskRecordLogList;

    @ApiModelProperty("操作行为")
    private Integer operatorEnum;

    @ApiModelProperty("发送人用户中心ID")
    private Long ucUserId;

    @ApiModelProperty("发送人角色ID")
    private Integer roleId;
}
