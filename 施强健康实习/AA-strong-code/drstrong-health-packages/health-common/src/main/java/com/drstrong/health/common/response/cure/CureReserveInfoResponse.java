package com.drstrong.health.common.response.cure;

import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.Date;

@Data
public class CureReserveInfoResponse {

    private static final long serialVersionUID = 1L;

    public final static Integer SOURCE_TYPE_ONLINE = 2;
    public final static Integer CONFIRM_TYPE_AGREE = 1;
    public final static Integer CONFIRM_TYPE_REFUSE = 2;

    @ApiModelProperty(value = "ID")
    private Long reserveId;

    @ApiModelProperty(value = "复诊方式类型：0-线下，1-线上")
    private String reserveSn;

    @ApiModelProperty(value = "复诊方式类型: 1-线上问诊 2-线下就诊")
    private Integer revisitType;

    @ApiModelProperty(value = "业务源类型：0-线下挂号预约，1-线下门诊病历，2-线上处方")
    private Integer businessSourceType;


    @ApiModelProperty(value = "就诊人详情")
    private PatientProfileCommonVO patientProfileCommonVO;

    @ApiModelProperty(value = "业务id 病历时为病历的mongoId")
    private String businessSourceId;

    @ApiModelProperty(value = "医生确认结果：0-待确认，1-同意，2-不同意，3-健管沟通后同意")
    private Integer doctorConfirmType;

    @ApiModelProperty(value = "患者确认结果：0-待确认，1-同意，2-不同意，3-健管沟通后同意")
    private Integer patientConfirmType;

    @ApiModelProperty(value = "医生意向复诊日期")
    private Date doctorIntentionDate;

    @ApiModelProperty(value = "医生意向复诊提醒具体时间段:0-未设置 1-上午 2-下午")
    private Integer doctorIntentionDateDetail;

    @ApiModelProperty(value = "用药周期 min  可能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date medicationCycleMin;

    @ApiModelProperty(value = "用药周期 max  可能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date medicationCycleMax;

    @ApiModelProperty(value = "复诊提醒日期具体时间端: 0-未设置 1-上午 2-下午")
    private Integer reserveDateDetail;

    @ApiModelProperty(value = "患者id")
    private Long patientId;

    @ApiModelProperty(value = "患者ucid")
    private Long ucPatientId;

    @ApiModelProperty(value = "患者姓名")
    private String patientName;

    @ApiModelProperty(value = "身份证")
    private String idCard;

    @ApiModelProperty(value = "性别")
    private Integer gender;

    @ApiModelProperty(value = "年龄")
    private Integer age;

    @ApiModelProperty(value = "电话")
    private String mobile;

    @ApiModelProperty(value = "预约类型 0：门诊预约 1：检查预约 2：手术预约 3：线下预约挂号 4：复诊预约")
    private Integer reserveType;

    @ApiModelProperty(value = "协助类型 0：bd协助  1: 未协助 2：健管协助")
    private Integer helpType;

    @ApiModelProperty(value = "若为线下挂号时，且开了处方 则关联问诊id")
    private Long businessId;

    @ApiModelProperty(value = "预约日期")
    private Date reserveDate;

    @ApiModelProperty(value = "医院id")
    private Long hospitalId;

    @ApiModelProperty(value = "医院名称")
    private String hospitalName;

    @ApiModelProperty(value = "科室")
    private String department;

    @ApiModelProperty(value = "医生id")
    private Long doctorId;

    @NotNull(message = "医生ucId不能为空")
    @ApiModelProperty(value = "医生ucid")
    private Long ucDoctorId;

    @ApiModelProperty(value = "医生姓名")
    private String doctorName;

    @ApiModelProperty(value = "职称")
    private String academicTitle;

    @ApiModelProperty(value = "创建时间")
    private Date createdAt;

    @ApiModelProperty(value = "预约状态 0：待医生确认 1：已完成  2：已取消 3：待接诊 4：待开方 5：待患者确认 6：已失效 7：已过期")
    private Integer reserveState;

    /**
     * 原因type：0: 正常
     * 取消预约理由：
     * 1 已有其他安排，无法接诊
     * 2 患者计划有变，提出取消
     * 3 其他
     * 未就诊理由：
     * 11：当前时间正在忙，无法接诊
     * 12：患者计划有变，提出取消
     * 13：其他
     */
    @ApiModelProperty(value = "")
    private Integer failReasonType;

    @ApiModelProperty(value = "失败原因：展示文本")
    private String failReasonContent;

    @ApiModelProperty(value = "修改时间")
    private Date updateAt;

    @ApiModelProperty(value = "创建人")
    private Long createdBy;

    @ApiModelProperty(value = "修改人")
    private Long updateBy;

    @ApiModelProperty(value = "已删除 0 否 1 是")
    private Integer isDeleted;

    @ApiModelProperty(value = "创建人类型")
    private Integer createdAccountType;

    @ApiModelProperty(value = "是否发送医嘱提醒（复诊预约单变为待开方/已完成）：0-否，1-是")
    private Integer isRemindFlag;

    @ApiModelProperty(value = "患者未复诊原因：1-疾病痊愈 2-已就医等待检查结果中 3-不认可医生医疗水平 4-就医费用高 5-治疗方案效果不显著 6-其他")
    private String unRevisitReason;

    @ApiModelProperty(value = "患者未复诊原因  补充说明")
    private String unRevisitSupplement;

    @ApiModelProperty("复诊跟踪工单 未复诊原因展示文案")
    private String unRevisitReasonStr;


    private LocalDate cureReverseDate;

    @ApiModelProperty(value = "预约日期")
    private String reserveDateStr;

    @ApiModelProperty("1:患者已门诊挂号，但未填写挂号时间，2:患者已门诊挂号(日期)")
    private Integer reserveDataFlag;

    @ApiModelProperty("新的预约日(挂号时间)")
    private Date newReserveDate;

    @ApiModelProperty("新的预约日，1:上午，2:下午")
    private Integer newRevisitDateType;

//    @ApiModelProperty(value = "业务类型关联关系")
//    private List<ReserveSourceRelationVO> reserveSourceRelations;
    @ApiModelProperty(value = "备注")
    private String remark;

    /**
     * 发送短信状态
     * {@link com.drstrong.health.common.enums.CureSmsTypeEnum}
     */
    @ApiModelProperty(value = "发送短信状态")
    private Integer sendSmsStatus;

    /**
     * 是否来自AI
     */
    @ApiModelProperty(value = "是否来自AI，0-不是，1-是")
    private Integer sourceFlagAi;

    public String getSimpleDateReserveTime() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(reserveDate);
    }
}
