package com.drstrong.health.third.party.model.generic.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author Zan
 * @Create 2025/4/16 9:51
 * @ClassName: GenericMessageRequest
 * @Description : 通用消息请求类
 */
@Data
@ApiModel("通用消息请求类")
public class GenericMessageRequest {

    /**
     * 目前看去系统中没有使用该字段
     */
    @ApiModelProperty(value = "系统内通知")
    private String notice;

    @ApiModelProperty(value = "推送内容")
    private String content;

    @ApiModelProperty(value = "消息的跳转链接，非必填")
    private String messageJumpUrl;

    /**
     * @see com.naiterui.ehp.bs.doctor.enums.NoticeSystemTypeEnum
     */
    @ApiModelProperty(value = "系统消息类型，1账户动态，2诊后随访结果")
    private Integer type;

    @ApiModelProperty(value = "扩展字段，业务相关ID")
    private String recordId;
}
