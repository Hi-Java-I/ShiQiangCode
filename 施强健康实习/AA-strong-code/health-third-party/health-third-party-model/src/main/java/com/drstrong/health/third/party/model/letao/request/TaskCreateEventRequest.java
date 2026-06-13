package com.drstrong.health.third.party.model.letao.request;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2024/4/10 19:31
 */
@Data
public class TaskCreateEventRequest implements Serializable {

    private Integer appTypeCode;

    // 待办标题
    private String title;

    // 待办类型 1 日程类型 2
    private Integer type;

    // 优先级可不传
    private Integer priority = 0;

    // 任务执行人ID（用户中心ID）
    private Long belongUserId;

    // com.drstrong.health.third.party.enums.LetaoBusinessCodeEnum
    private String taskTypeCode;

    // 对应工单ID，日程可不传
    private String bizId;

    private Long operatorId;

    private String remark;

    @ApiModelProperty("自定义待办/日程的信息文案")
    private String msgText;

    @ApiModelProperty("自定义待办/日程的超时信息文案")
    private String timeoutText;

    @ApiModelProperty("任务开始时间，格式：yyyy-MM-dd hh:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @ApiModelProperty("任务超时时间，格式：yyyy-MM-dd hh:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime timeoutTime;

    private Map<String, String> urlParams;

    private Boolean needTaskIdToUrl;

    @ApiModelProperty("自定义多段待办/日程的跳转路径")
    private List<UrlDTO> targetUrls;

    public String getTimeoutText() {
        return CharSequenceUtil.isEmpty(timeoutText) ? msgText : timeoutText;
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class UrlDTO implements Serializable {

        private static final long serialVersionUID = 1L;
        @ApiModelProperty("跳转类型：0-默认；1-web；2-h5；3-pad；4-app")
        private Integer type;

        @ApiModelProperty("跳转路由")
        private String url;

        @ApiModelProperty("当url为空时的提示文案")
        private String msg;

    }
}
