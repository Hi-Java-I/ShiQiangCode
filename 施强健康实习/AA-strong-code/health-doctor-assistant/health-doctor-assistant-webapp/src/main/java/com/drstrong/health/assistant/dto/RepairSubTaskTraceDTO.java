package com.drstrong.health.assistant.dto;

import com.drstrong.health.assistant.entity.AdSubTaskRecord;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @Author Zan
 * @Create 2025/7/29 17:15
 * @ClassName: RepairSubTaskTraceDTO
 * @Description : 修复子工单埋点DTO
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("修复子工单痕迹埋点DTO")
public class RepairSubTaskTraceDTO {

    @ApiModelProperty("子工单List")
    public List<AdSubTaskRecord> adSubTaskRecordList;

    @ApiModelProperty("操作行为")
    private Integer operatorEnum;

    @ApiModelProperty("发送人用户中心ID")
    private Long ucUserId;

    @ApiModelProperty("发送人角色ID")
    private Integer roleId;

    @ApiModelProperty("操作时间")
    private LocalDateTime localDateTime;
}
