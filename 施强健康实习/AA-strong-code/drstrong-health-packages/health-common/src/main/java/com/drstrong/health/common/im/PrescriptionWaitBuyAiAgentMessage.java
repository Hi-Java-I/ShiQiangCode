package com.drstrong.health.common.im;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.im.support.ImMessage;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * 处方待购智能体消息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrescriptionWaitBuyAiAgentMessage implements ImMessage {

    @ApiModelProperty("患者用户中心id")
    private Long ucPatientId;

    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty("消息内容")
    private String textContent;

    @ApiModelProperty("患者事件列表(患者端使用)")
    private List<ClickEvent> toPatientEvents;

    @ApiModelProperty("服务类型 0:被动,1:主动")
    private Integer agentServiceType;

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ClickEvent implements Serializable {

        @ApiModelProperty("事件名")
        private String eventName;

        @ApiModelProperty("事件类型")
        private Integer type;

        @ApiModelProperty("事件value")
        private String value;

    }

    public String getToPatientEvents() {
        if (CollUtil.isEmpty(toPatientEvents)) {
            toPatientEvents = Collections.emptyList();
        }
        return JSONUtil.toJsonStr(toPatientEvents);
    }
}
