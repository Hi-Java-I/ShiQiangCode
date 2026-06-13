package com.drstrong.health.message.tccc.response;

import com.drstrong.health.common.utils.DateUtil;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.Objects;

/**
 * @author lx
 * @date 2023/2/1 10:31
 */
@Data
@ApiModel("通话记录VO")
public class CdrVO {

    @ApiModelProperty("主键")
    private Long cdrId;

    @ApiModelProperty("主叫方类型：1患者、2医生、3销售bd、4医生助手")
    private Integer callerType;

    @ApiModelProperty("主叫用户中心id")
    private Long callerUcUserId;

    @ApiModelProperty("主叫方非用户中心id")
    private Long callerId;

    @ApiModelProperty("主叫方ErpId")
    private String callerErpId;

    @ApiModelProperty("主叫方姓名")
    private String callerName;

    @ApiModelProperty("被叫方类型：1患者、2医生、3销售bd、4医生助手")
    private Integer calleeType;

    @ApiModelProperty("被叫方用户中心id")
    private Long calleeUcUserId;

    @ApiModelProperty("被叫方非用户中心id")
    private Long calleeId;

    @ApiModelProperty("被叫方ErpId")
    private String calleeErpId;

    @ApiModelProperty("被叫方姓名")
    private String calleeName;

    @ApiModelProperty("医生用户中心id")
    private Long ucDoctorId;

    @ApiModelProperty("医生id")
    private Long doctorId;

    @ApiModelProperty("医生名字")
    private String doctorName;

    @ApiModelProperty("腾讯云呼叫中心会话id")
    private String tcccSessionId;

    @ApiModelProperty("腾讯云呼叫中心录音记录id")
    private String tcccRecordId;

    @ApiModelProperty("会话结束状态：ok正常结束、unconnected未接通、error系统错误、unknown未知状态、notAnswer未接听、userReject拒接挂断、powerOff关机、numberNotExist空号、busy通话中、outOfCredit欠费、operatorError运营商线路异常、callerCancel主叫取消、notInService不在服务区")
    private String endStatus;

    @ApiModelProperty("会话结束状态描述")
    private String endStatusDesc;

    @ApiModelProperty("会话整体方向：0呼入（患者回拨客服），1呼出（客服给患者拨打电话）")
    private Integer direction;

    @ApiModelProperty("会话开始时间")
    private Date startTime;

    @ApiModelProperty("接听时间")
    private Date acceptTime;

    @ApiModelProperty("会话结束时间")
    private Date endTime;

    @ApiModelProperty("会话持续时长（结束时间 - 接听时间），单位秒")
    private Integer duration;

    @ApiModelProperty("会话持续时长转换")
    private String durationDesc;

    @ApiModelProperty("录音url")
    private String audioUrl;

    @ApiModelProperty("被叫方头像url")
    private String calleeUrl;

    @ApiModelProperty("挂断方（user - 用户挂断 或 seat - 坐席挂断）")
    private String tcccHungUpside;

    @ApiModelProperty("服务标志，0被动服务，1主动服务")
    private Integer serviceFlag;

    public final static String TCCC_HUNG_UPSIDE_USER = "user";
    public final static String TCCC_HUNG_UPSIDE_SEAT = "seat";
    public String getDurationDesc() {
        if (Objects.equals(endStatus, "ok")){
            return DateUtil.toDayHoursMinSec(Long.valueOf(duration));
        }
        return endStatusDesc;
    }
}
