//package com.drstrong.health.common.response.im;
//
//import com.fasterxml.jackson.annotation.JsonFormat;
//import com.fasterxml.jackson.databind.annotation.JsonSerialize;
//import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
//import io.swagger.annotations.ApiModelProperty;
//import lombok.Data;
//import org.springframework.format.annotation.DateTimeFormat;
//
//import java.io.Serializable;
//import java.util.Date;
//
//@Data
//public class MsgSimpleInfoResponse implements Serializable {
//
//    @ApiModelProperty("消息ID")
//    @JsonSerialize(using = ToStringSerializer.class)
//    private Long msgId;
//
//    private static final long serialVersionUID = 1L;
//
//    /**
//     * 业务消息类型，具体见 MsgTypeEnum 枚举类 code
//     */
//    private Integer msgType;
//
//    /**
//     * 消息状态 0：正常  -1 撤回
//     */
//    private Integer msgStatus;
//
//    /**
//     * 消息的发送方
//     */
//    private String from;
//
//    /**
//     * 消息的接收方
//     */
//    private String to;
//
//    /**
//     * 环信接收到此消息的时间戳
//     */
//    private Long timestamp;
//
//    /**
//     * 环信接收到此消息的时间
//     */
//    @JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
//    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
//    private Date date;
//
//
//    /**
//     * 环信接收到此消息的时间
//     */
//    private Long timeInterval;
//
//    /**
//     * 撤回时间
//     */
//    private Long recallTimestamp;
//
//    @ApiModelProperty("消息内容 文本类型")
//    private String msgText;
//
//    @ApiModelProperty("消息内容")
//    private MessagePayLoad payLoad;
//
//    @ApiModelProperty("消息内容json字符串(临时变量)")
//    private String payLoadJson;
//
//}
//
//
