package com.drstrong.health.cure.dto.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class ReservedConfirmRequest {

    @ApiModelProperty(value = "前端不需要传该参数")
    private Long userId;

    @ApiModelProperty(value = "前端不需要传该参数")
    private Integer role;

    @ApiModelProperty(value = "预约挂号ID")
    private Long reserveId;

    @ApiModelProperty(value = "预约挂号ID列表，只针对健管的批量处理，其他情况只能使用预约挂号ID单个处理")
    private List<Long> reserveIdList;

    @ApiModelProperty(value = "确认同意 不同意时需要传其他字段设置意向复诊时间的字段")
    private Boolean confirmed;

    @ApiModelProperty(value = "是否取消 无需复诊")
    private Boolean isCancel;

    @ApiModelProperty(value = "复诊提醒类型: 1-线上问诊 2-线下就诊")
    private Integer revisitType;

    @ApiModelProperty(value = "复诊日期")
    private Date reserveDate;

    @ApiModelProperty(value = "复诊日期 上午传 08:00:00  下午传 14:00:00")
    private Date reserveDateStr;

    @ApiModelProperty(value = "复诊提醒日期具体时间端: 1-上午 2-下午")
    private Integer reserveDateDetail;

    @ApiModelProperty(value = "消息id")
    private String messageId;

    @ApiModelProperty(value = "备注")
    private String remark;

    @ApiModelProperty("完成标识 1 自动完成 2 手动完成")
    private Integer finishFlag;

    @ApiModelProperty("是否需要上传修改复诊日期埋点")
    private boolean eventTraceFlag;

    @ApiModelProperty("来源: 1、健管-工单详情：修改复诊日/患者详情进入复诊日程表修改复诊日1 健管-工单详情：修改复诊日/患者详情进入复诊日程表修改复诊日")
    private Integer source;

    @ApiModelProperty("是否修改复诊日 0-未修改 1-已修改  -1-未更新版本 未填写")
    private Integer modifyReserveDateFlag;

    @ApiModelProperty("是否来自AI，0-不是 1-是")
    private Integer sourceFlagAi = 0;

    @ApiModelProperty("是否AI进来，0-不是 1-是")
    private Integer  aiImport= 0;

    @ApiModelProperty("复诊预约入口  1-处方 2-推送补充诊疗记录卡片 3-患者档案补充诊疗记录  4-复诊预约")
    private Integer reserveEntry;

    @ApiModelProperty("患者姓名")
    private String patientName;

    @ApiModelProperty("患者年龄")
    private Integer patientAge;

    @ApiModelProperty("患者性别, 0女，1男，2未知")
    private Integer patientGender;

    @ApiModelProperty("患者ucId")
    private Long ucPatientId;

    @ApiModelProperty("patientProfileId 就诊人ID")
    private Long patientProfileId;

    @ApiModelProperty("是否来自同步预约，0-不是 1-是")
    private Integer syncCureDay = 0;
}
