package com.drstrong.health.assistant.bo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author liping
 * @since 2022/11/29
 */
@Data
public class CureReserveGzhMsgRemindBO {

    /**
     * 预约单详情
     */
    public static final String REGISTER_DETAIL_PAGE_URL = "/pages/hospital/registerDetail?reserveId=%s&fromWechat=1";

    /**
     * 医患IM页
     */
    public static final String GROUP_CHAT_ROOM_PAGE_URL = "/pages/home/groupChatRoom/groupChatRoom?chatTitle=%s&myChatName=%s&groupId=%s&fromWechat=1";

    @ApiModelProperty(value = "订单号")
    private String reserveSn;

    @ApiModelProperty(value = "预约单id")
    private Long cureReserveId;

    @ApiModelProperty(value = "患者id")
    private Long patientId;

    @ApiModelProperty(value = "患者ucid")
    private Long ucPatientId;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @ApiModelProperty(value = "医生ucid")
    private Long ucDoctorId;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty("不同意/未确认用户类型")
    private Integer accountType;

    @ApiModelProperty("预约日期")
    private String reserveDate;

    @ApiModelProperty(value = "复诊方式类型: 1-线上问诊 2-线下就诊")
    private Integer revisitType;

    @ApiModelProperty(value = "小程序跳转页路径")
    private String targetPage;

}
