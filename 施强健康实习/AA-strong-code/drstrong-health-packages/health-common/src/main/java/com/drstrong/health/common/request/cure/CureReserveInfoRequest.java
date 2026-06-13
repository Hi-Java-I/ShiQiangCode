package com.drstrong.health.common.request.cure;

import com.drstrong.health.common.dto.emr.PatientDiseaseDTO;
import com.drstrong.health.common.dto.recommend.MedicationRecommendDTO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Data
@Accessors(chain = true)
public class CureReserveInfoRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 是否修改复诊日 0-未修改 1-已修改  -1-未更新版本 未填写
     */
    private Integer modifyReserveDateFlag;

    /**
     * 复诊预约入口  1-处方 2-推送补充诊疗记录卡片 3-患者档案补充诊疗记录  4-复诊预约
     */
    private Integer reserveEntry;

    @ApiModelProperty(value = "复诊方式类型: 1-线上问诊 2-线下就诊")
    @NotNull(message = "复诊方式类型不能为空")
    private Integer revisitType;

    @ApiModelProperty(value = "业务源类型：0-线下挂号预约，1-线下门诊病历，2-线上处方")
    @NotNull(message = "业务源类型不能为空")
    private Integer businessSourceType;

    @ApiModelProperty(value = "业务id 病历时为病历的mongoId")
    @NotNull(message = "businessSourceId不能为空")
    private String businessSourceId;

    @ApiModelProperty(value = "医生确认结果：0-待确认，1-同意，2-不同意，3-健管沟通后同意")
    @NotNull(message = "doctorConfirmType不能为空")
    private Integer doctorConfirmType;

    @ApiModelProperty(value = "患者确认结果：0-待确认，1-同意，2-不同意，3-健管沟通后同意")
    @NotNull(message = "patientConfirmType不能为空")
    private Integer patientConfirmType;

    @ApiModelProperty(value = "复诊提醒日期具体时间端: 0-未设置 1-上午 2-下午")
    @NotNull(message = "reserveDateDetail不能为空")
    private Integer reserveDateDetail;

    @ApiModelProperty(value = "患者id")
    @NotNull(message = "patientId不能为空")
    private Long patientId;

    @ApiModelProperty(value = "患者ucid")
    @NotNull(message = "ucPatientId不能为空")
    private Long ucPatientId;

    @ApiModelProperty(value = "就诊人ID")
    private Long patientProfileId;


    @ApiModelProperty(value = "预约类型 0：门诊预约 1：检查预约 2：手术预约 3：线下预约挂号 4：复诊预约")
    @NotNull(message = "reserveType不能为空")
    private Integer reserveType;

    @ApiModelProperty(value = "协助类型 0：bd协助  1: 未协助 2：健管协助")
    @NotNull(message = "helpType不能为空")
    private Integer helpType;

    @ApiModelProperty(value = "若为线下挂号时，且开了处方 则关联问诊id")
    @NotNull(message = "businessId不能为空")
    private Long businessId;

    @ApiModelProperty(value = "预约日期")
    @NotNull(message = "reserveDate不能为空")
    private Date reserveDate;

    @ApiModelProperty(value = "医生id")
    @NotNull(message = "doctorId不能为空")
    private Long doctorId;

    @ApiModelProperty(value = "医生ucId")
    @NotNull(message = "ucDoctorId不能为空")
    private Long ucDoctorId;

    @ApiModelProperty(value = "预约状态 0：待医生确认 1：已完成  2：已取消 3：待接诊 4：待开方 5：待患者确认 6：已失效 7：已过期")
    @NotNull(message = "reserveState不能为空")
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
    @ApiModelProperty(value = "失败原因")
    @NotNull(message = "failReasonType不能为空")
    private Integer failReasonType;

    @ApiModelProperty(value = "创建人")
    @NotNull(message = "createdBy不能为空")
    private Long createdBy;

    @ApiModelProperty(value = "已删除 0 否 1 是")
    @NotNull(message = "isDeleted不能为空")
    private Integer isDeleted;

    @ApiModelProperty(value = "创建人类型")
    @NotNull(message = "createdAccountType不能为空")
    private Integer createdAccountType;

    @ApiModelProperty(value = "是否发送医嘱提醒（复诊预约单变为待开方/已完成）：0-否，1-是")
    @NotNull(message = "isRemindFlag不能为空")
    private Integer isRemindFlag;


    @ApiModelProperty(value = "条件查询时传")
    private List<Long> businessIds;

    @ApiModelProperty(value = "条件查询时传")
    private List<String> businessSourceIds;

    @ApiModelProperty(value = "是否是明天标签：选择日期是第二天，直接生成待就诊预约单（后端流传值）")
    private Boolean ifTomorrowTag;

    @ApiModelProperty("ai自动保存标识")
    private Integer sourceFlagAi;

//    @ApiModelProperty(value = "ID")
//    private Long reserveId;
//
//    @ApiModelProperty(value = "复诊方式类型：0-线下，1-线上")
//    private String reserveSn;

//    @ApiModelProperty(value = "医生意向复诊日期")
//    private Date doctorIntentionDate;
//
//    @ApiModelProperty(value = "医生意向复诊提醒具体时间段:0-未设置 1-上午 2-下午")
//    private Integer doctorIntentionDateDetail;

//    @ApiModelProperty(value = "用药周期 min  可能为空")
//    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
//    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
//    private Date medicationCycleMin;
//
//    @ApiModelProperty(value = "用药周期 max  可能为空")
//    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
//    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
//    private Date medicationCycleMax;


//    @ApiModelProperty(value = "患者姓名")
//    private String patientName;
//
//    @ApiModelProperty(value = "身份证")
//    private String idCard;
//
//    @ApiModelProperty(value = "性别")
//    private Integer gender;
//
//    @ApiModelProperty(value = "年龄")
//    private Integer age;
//
//    @ApiModelProperty(value = "电话")
//    private String mobile;

//    @ApiModelProperty(value = "失败原因：展示文本")
//    private String failReasonContent;
//
//    @ApiModelProperty(value = "修改时间")
//    private Date updateAt;

//    @ApiModelProperty(value = "修改人")
//    private Long updateBy;


//    @ApiModelProperty(value = "医院id")
//    private Long hospitalId;
//
//    @ApiModelProperty(value = "医院名称")
//    private String hospitalName;
//
//    @ApiModelProperty(value = "科室")
//    private String department;

//    @ApiModelProperty(value = "医生姓名")
//    private String doctorName;
//
//    @ApiModelProperty(value = "职称")
//    private String academicTitle;
//
//    @ApiModelProperty(value = "创建时间")
//    private Date createdAt;


    /****************************************专门为核销预约单设置的参数，注意使用情况 ****************************************/
    @ApiModelProperty(value = "线下病历")
    private PatientDiseaseDTO patientDisease;

    @ApiModelProperty(value = "处方")
    private MedicationRecommendDTO recom;

    /**
     * 开方隐藏系统文案-等待患者确认复诊日期
     */
    @ApiModelProperty(value = "来源类型： 1、开方")
    private Integer type;


}
