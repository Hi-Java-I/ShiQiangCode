package com.drstrong.health.message.tccc.response;

import cn.hutool.core.util.DesensitizedUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.message.tccc.enums.CdrEndStatusEnum;
import com.drstrong.health.message.tccc.enums.TcccDirectionEnum;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author gujiadi@cnstrong.cn
 * @date 2023/6/8
 */
@Data
@ApiModel("通话记录VO")
public class CdrQueryVO {

    @ApiModelProperty("主键")
    private Long cdrId;

    @ApiModelProperty("主叫方类型：1患者、2医生、3销售bd、4医生助手")
    private Integer callerType;

    @ApiModelProperty("主叫方姓名")
    private String callerName;

    @ApiModelProperty("主叫用户中心id")
    private Long callerUcUserId;

    @ApiModelProperty("被叫方类型：1患者、2医生、3销售bd、4医生助手")
    private Integer calleeType;

    @ApiModelProperty("被叫方用户中心id")
    private Long calleeUcUserId;

    @ApiModelProperty("被叫方姓名")
    private String calleeName;

    @ApiModelProperty("会话开始时间")
    private Date startTime;

    @ApiModelProperty("会话结束时间")
    private Date endTime;

    @ApiModelProperty("会话持续时长（结束时间 - 接听时间），单位秒")
    private Integer duration;

    @ApiModelProperty("会话整体方向：0呼入（患者回拨客服），1呼出（客服给患者拨打电话）")
    private Integer direction;

    @ApiModelProperty("录音url")
    private String audioUrl;

    @ApiModelProperty("会话结束状态：ok正常结束、unconnected未接通、error系统错误、unknown未知状态、notAnswer未接听、userReject拒接挂断、powerOff关机、numberNotExist空号、busy通话中、outOfCredit欠费、operatorError运营商线路异常、callerCancel主叫取消、notInService不在服务区")
    private String endStatus;

    @ApiModelProperty("会话结束状态描述")
    private String endStatusDesc;

    @ApiModelProperty("业务信息")
    private String businessInfo;

    @ApiModelProperty("工单IDS")
    private List<Long> workOrderIds;

    @ApiModelProperty("处理标识 0:未处理,1:已处理")
    private Integer processingFlag;

    @ApiModelProperty("医生ID")
    private Long doctorId;

    @ApiModelProperty("医生姓名")
    private String doctorName;

    @ApiModelProperty("按钮展示")
    private Boolean buttonDisplay;

    @ApiModelProperty("错误展示")
    private Boolean errorStatusFlag;

    @ApiModelProperty("0被动服务 1主动服务")
    private Integer serviceFlag;

    @ApiModelProperty("服务事项")
    private String serviceMatters;

    @ApiModelProperty("服务事项备注")
    private String mattersRemark;

    @ApiModelProperty("处理人")
    private Long processingBy;

    @ApiModelProperty("处理人姓名")
    private String processingName;

    @ApiModelProperty("主叫号码")
    private String tcccCaller;

    @ApiModelProperty("被叫号码")
    private String tcccCallee;

    @ApiModelProperty("脱敏主叫号码")
    private String tcccCallerMask;

    @ApiModelProperty("脱敏被叫号码")
    private String tcccCalleeMask;

    @ApiModelProperty("关联工单")
    private List<CurrentWorkOrder> relatedTickets;

    @ApiModelProperty("小结id")
    private String chatSummaryId;

    @ApiModelProperty("阅读权限")
    private Integer readSummaryCheck;

    @ApiModelProperty("修改权限")
    private Integer writeSummaryCheck;

    public void setTcccCaller(String tcccCaller) {
        if (StrUtil.isNotBlank(tcccCaller)) {
            //去除0086前缀
            String processed = StrUtil.removePrefix(tcccCaller, "0086");
            this.tcccCaller = processed;
            //判断是否为手机号并进行脱敏
            if (processed.matches("^1\\d{10}$")) {
                processed = DesensitizedUtil.mobilePhone(processed);
            }
            this.tcccCallerMask = processed;
        }
    }

    public void setTcccCallee(String tcccCallee) {
        if (StrUtil.isNotBlank(tcccCallee)) {
            //去除0086前缀
            String processed = StrUtil.removePrefix(tcccCallee, "0086");
            this.tcccCallee = processed;
            //判断是否为手机号并进行脱敏
            if (processed.matches("^1\\d{10}$")) {
                processed = DesensitizedUtil.mobilePhone(processed);
            }
            this.tcccCalleeMask = processed;
        }
    }

    public List<Long> getWorkOrderIds() {
        return StrUtil.isNotEmpty(businessInfo) ? JSONUtil.toList(businessInfo, Long.class) : new ArrayList<>();
    }

    public Boolean getButtonDisplay() {
        //呼入 + 未接通 + 有健管参与的
//        return isDoctorAssistant() && CdrEndStatusEnum.isErrorStatus(endStatus);
        return TcccDirectionEnum.isCallIn(direction);
    }

    public Boolean getErrorStatusFlag() {
        return isDoctorAssistant() && CdrEndStatusEnum.isErrorStatus(endStatus);
    }

    public Boolean isDoctorAssistant() {
        return TcccDirectionEnum.isCallIn(direction) && (AccountTypeEnum.isDoctorAssistant(calleeType) || AccountTypeEnum.isDoctorAssistant(callerType));
    }

    @Data
    public static class CurrentWorkOrder{

        /**
         * 工单Id
         */
        private Long workOrderId;

        /**
         * 是否需要高亮 true:高亮
         */
        private Boolean currentStatus=false;


        /**
         * 工单业务类型
         */
        private Integer businessType;
    }
}
