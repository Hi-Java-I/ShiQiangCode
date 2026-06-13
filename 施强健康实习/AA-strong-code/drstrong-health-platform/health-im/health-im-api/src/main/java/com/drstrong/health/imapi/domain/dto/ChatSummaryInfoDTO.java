package com.drstrong.health.imapi.domain.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;
import java.util.List;

/**
 * 聊天小结详情DTO
 */
@Accessors(chain = true)
@Data
public class ChatSummaryInfoDTO {

    /**
     * 聊天小结ID
     */
    @ApiModelProperty(value = "聊天小结ID" )
    private String chatSummaryId;

    /**
     * 群聊id
     */
    @ApiModelProperty(value = "群聊id" )
    private String groupId;

    /**
     * 群类型,0医患群、1医生团队群、2私聊群
     */
    @ApiModelProperty(value = "群类型,0医患群、1医生团队群、2私聊群" )
    private Integer groupType;

    /**
     * 内容
     */
    @ApiModelProperty(value = "内容" )
    private String contents;

    /**
     * 环信msg_id
     */
    @ApiModelProperty(value = "环信msg_id" )
    private List<String> msgIdList;

    /**
     * doctor ucId
     */
    @ApiModelProperty(value = "doctor ucId" )
    private Long ucDoctorId;

    /**
     * patient ucId
     */
    @ApiModelProperty(value = "patient ucId" )
    private Long ucPatientId;

    /**
     * 聊天记录
     */
    @ApiModelProperty(value = "聊天记录" )
    private List<ChatRecordDTO> chatRecordDTOS;

    @ApiModelProperty(value = "0-未转发 1-已转发")
    private Integer pushStatus;

    @ApiModelProperty(value = "聊天记录开始时间" )
    private Date chatRecordStartTime;

    @ApiModelProperty(value = "聊天记录结束时间" )
    private Date chatRecordEndTime;
}
