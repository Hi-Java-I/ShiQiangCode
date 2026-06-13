package com.drstrong.health.assistant.model.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 工单处理痕迹信息
 * @Author: zsy
 * @Date: 2024/8/28 11:47
 */
@Data
@ApiModel("处理痕迹")
public class WorkOrderProcessTraceVo implements Serializable {
    @ApiModelProperty("排序")
    private Integer sortResults;

    // 处理事件的流程id
    @ApiModelProperty("流程ID")
    private Long processId;

    @ApiModelProperty("开始处理时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dealTimeBegin;

    @ApiModelProperty("结束处理时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dealTimeEnd;

    @ApiModelProperty("处理人")
    private String dealUserName;

    @ApiModelProperty("处理人erpSn")
    private String dealUserErpSn;

    // 痕迹类型（1三方会话 2医生私聊 3患者私聊 4医生虚拟电话 5患者虚拟电话 6BD虚拟电话 7导诊群） 对应ReachEnum枚举
    @ApiModelProperty("痕迹类型")
    private Integer traceType;
    @ApiModelProperty("痕迹名称")
    private String traceName;

    // 是否触达医生
    @ApiModelProperty("是否触达医生")
    private Boolean isReachDoctor = false;

    // 是否触达患者
    @ApiModelProperty("是否触达患者")
    private Boolean isReachPatient = false;

    // 是否触达BD
    @ApiModelProperty("是否触达BD")
    private Boolean isReachBd = false;

    // 如果是im处理痕迹，那就是发送的第一条消息的id，如果是通话，那就是通话的id
    @ApiModelProperty("消息id 或者 通话id")
    private String msgOrTcccRecordId;

    @ApiModelProperty("消息ids 或者通话ids")
    private List<String> msgOrTcccRecordIds;

    // 前端自己根据痕迹类型，判断群聊类型
    @ApiModelProperty("消息群聊id")
    private String msgGroupId;

    //只有是短信埋点改属性才会被赋值 用于前端弹窗查询记录入参
    @ApiModelProperty("短信id")
    private List<Long> smsIds;

}
