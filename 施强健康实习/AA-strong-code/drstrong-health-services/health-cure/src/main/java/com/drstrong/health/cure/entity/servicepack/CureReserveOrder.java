package com.drstrong.health.cure.entity.servicepack;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.drstrong.health.common.constant.CureReserveConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.cure.enums.CureConfirmTypeEnum;
import com.drstrong.health.cure.enums.ReserveDaOperationEnum;
import com.drstrong.health.cure.enums.ReserveStateEnum;
import com.drstrong.health.cure.enums.SourceFlagAiEnum;
import com.drstrong.health.mybatis.crypt.EncryptField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.Range;
import org.springframework.format.annotation.DateTimeFormat;

import javax.validation.constraints.NotNull;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Objects;
import java.util.Random;

/**
 * @author xialiang
 * @Description
 * @date Created in 17:02 2021/9/9
 */
@Data
@Slf4j
@Accessors(chain = true)
@TableName("cure_reserve_information")
public class CureReserveOrder {

    @TableId(value = "id",type = IdType.AUTO)
    private Long id;
    /**
     * 生成规则
     * 门诊预约：C+日期+3位随机+4位自增，如C2109082350001
     * 体检预约：T+日期+3位随机+4位自增，如T2109082340001
     * 手术预约：O+日期+3位随机+4位自增，如T2109082350001
     */
    private String reserveSn;

    /**
     * 复诊方式类型：0-线下，1-线上
     */
    @ApiModelProperty(value = "复诊方式类型: 1-线上问诊 2-线下就诊")
    private Integer revisitType;

//    /**
//     * 业务源类型：0-线下挂号预约，1-线下门诊病历，2-线上处方
//     */
//    @ApiModelProperty(value = "业务源类型：0-线下挂号预约，1-线下门诊病历，2-线上处方")
//    private Integer businessSourceType;
//
//    /**
//     * 业务id 病历时为病历的mongoId
//     */
//    @ApiModelProperty(value = "业务id 病历时为病历的mongoId")
//    private String businessSourceId;

    /**
     * 医生确认结果：0-待确认，1-同意，2-不同意，3-健管沟通后同意
     */
    @ApiModelProperty(value = "医生确认结果：0-待确认，1-同意，2-不同意，3-健管沟通后同意")
    private Integer doctorConfirmType;

    /**
     * 患者确认结果：0-待确认，1-同意，2-不同意，3-健管沟通后同意
     */
    @ApiModelProperty(value = "患者确认结果：0-待确认，1-同意，2-不同意，3-健管沟通后同意")
    private Integer patientConfirmType;

    /**
     * 医生意向复诊日期
     */
    @ApiModelProperty(value = "医生意向复诊日期")
    private Date doctorIntentionDate;


    @ApiModelProperty(value = "就诊人ID")
    private Long patientProfileId;



    /**
     * 医生意向复诊提醒具体时间段:0-未设置 1-上午 2-下午
     */
    @ApiModelProperty(value = "医生意向复诊提醒具体时间段:0-未设置 1-上午 2-下午")
    private Integer doctorIntentionDateDetail;

//    @ApiModelProperty(value = "用药周期 min  可能为空")
//    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
//    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
//    private Date medicationCycleMin;
//
//    @ApiModelProperty(value = "用药周期 max  可能为空")
//    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
//    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
//    private Date medicationCycleMax;

    /**
     * 复诊提醒日期具体时间端: 0-未设置 1-上午 2-下午
     */
    @ApiModelProperty(value = "复诊提醒日期具体时间端: 0-未设置 1-上午 2-下午")
    private Integer reserveDateDetail;

    /**
     * 患者id
     */
    private Long patientId;
    /**
     * 患者ucid
     */
    private Long ucPatientId;
    /**
     * 患者姓名
     */
    private String patientName;
    /**
     * 身份证
     */
    @EncryptField
    private String idCard;
    /**
     * 性别
     */
    private Integer gender;
    /**
     * 年龄
     */
    private Integer age;
    /**
     * 电话
     */
    @EncryptField
    private String mobile;
    /**
     * 预约类型 0：门诊预约 1：检查预约 2：手术预约 3：复诊预约 4 预约挂号
     */
    private Integer reserveType;

    /**
     * 协助类型 0：bd协助  1: 未协助
     */
    private Integer helpType;

    /**
     * 若为线下挂号时，且开了处方 则关联问诊id
     */
     private Long businessId;
    /**
     * 预约日期
     */
    private Date reserveDate;

    /**
     * 复诊日期确认时间
     */
    private Date reserveDateConfirmTime;

    /**
     * 医院id
     */
    private Long hospitalId;
    /**
     * 医院名称
     */
    private String hospitalName;
    /**
     * 科室
     */
    private String department;
    /**
     * 医生id
     */
    private Long doctorId;
    /**
     * 医生ucid
     */
    private Long ucDoctorId;
    /**
     * 医生姓名
     */
    private String doctorName;
    /**
     * 职称
     */
    private String academicTitle;
    /**
     * 创建时间
     */
    private Date createdAt;
    /**
     * 预约状态 0：待医生确认 1：已完成  2：已取消 3：待接诊 4：待开方 5：待患者确认 6：已失效 7：已过期
     */
    private Integer reserveState;

    /**
     * 原因type：0: 正常
     * 取消预约理由：
     * 1 已有其他安排，无法接诊
     * 2 患者计划有变，提出取消
     * 3 其他
     * 4 健管编辑诊疗记录
     * 5 无需复诊
     * 6 处方作废
     * 未就诊理由：
     * 11：当前时间正在忙，无法接诊
     * 12：患者计划有变，提出取消
     * 13：其他
     * @see com.drstrong.health.cure.enums.FailReasonTypeEnum
     */
    private Integer failReasonType;
    /**
     * 失败原因：展示文本
     */
    private String failReasonContent;

    /**
     * 患者未复诊原因：1-疾病痊愈 2-已就医等待检查结果中 3-不认可医生医疗水平 4-就医费用高 5-治疗方案效果不显著 10-其他
     * @see com.drstrong.health.cure.enums.UnRevisitReasonEnum
     */
    private String unRevisitReason;

    /**
     * 患者未复诊原因  补充说明
     */
    private String unRevisitSupplement;
    /**
     * 创建时间
     */
    private Date updateAt;
    /**
     * 创建人
     */
    private Long createdBy;
    /**
     * 修改人
     */
    private Long updateBy;

    /**
     * 已删除 0 否 1 是
     */
    @TableLogic
    private Integer isDeleted;

    private Integer createdAccountType;

    /**
     * 是否发送医嘱提醒（复诊预约单变为待开方/已完成）：0-否，1-是
     */
    private Integer isRemindFlag;

    /**
     * 是否弹窗提醒患者确认复诊日期：0-否  1-是
     */
    private Integer remindPatientFlag;

    private String remark;

    /**
     * 预约单与线下挂号是否一致 0 不一致  1 一致
     * isNullAble:0,defaultVal:0
     */
    @ApiModelProperty(value = "1 已挂号无医院挂号日期  2 已挂号已确认医院挂号日期")
    private Integer reserveDataFlag;

    /**
     *  是否来自AI
     */
    @ApiModelProperty(value = "是否来自AI")
    private Integer sourceFlagAi;

    /**
     * ai确认日期
     */
    @ApiModelProperty(value = "ai确认日期")
    private Date aiConfirmTime;

    /**
     * 新预约日期
     * isNullAble:1
     */
    @ApiModelProperty(value = "新预约日期")
    private Date newReserveDate;

    /**
     * 1 上午 2下午
     * isNullAble:1
     */
    @ApiModelProperty(value = "1 上午 2下午")
    private Integer newRevisitDateType;

    /**
     * 健管操作 0-确认 1-修改
     * 不入库数据，虚拟字段，因为消息发放以实体类为入参，健管一言堂直接变为待就诊，判断不了是确认还是修改
     */
    @TableField(exist = false)
    private Integer daOperatorType;

    /**
     * 来源操作： 1 健管-工单详情：修改复诊日/患者详情进入复诊日程表修改复诊日
     * 3:患者修改 开发/补充诊疗记录 修改复诊日期
     */
    @TableField(exist = false)
    private Integer source;

    /**
     * 合作医院科室id
     */
    @ApiModelProperty(value = "合作医院科室id")
    private Long partnerHospitalDepartmentId;

    /**
     * 合作医院科室名称
     */
    @ApiModelProperty(value = "合作医院科室名称")
    private String partnerHospitalDepartmentName;

    /**
     * 发送短信状态
     * {@link com.drstrong.health.common.enums.CureSmsTypeEnum}
     */
    @ApiModelProperty(value = "发送短信状态")
    private Integer sendSmsStatus;

    @ApiModelProperty("角色类型")
    @TableField(exist = false)
    private Integer role;

    @ApiModelProperty("用户id")
    @TableField(exist = false)
    private Long ucUserId;

    /**
     * 是否在AI消息上确认修改: 0 不是AI ,1 是AI
     */
    @ApiModelProperty("是否在AI消息上确认修改 ")
    @TableField(exist = false)
    private Integer confirmInAI;

    //生成订单号
//     * 门诊预约：C+日期+3位随机+4位自增，如C2109082350001
//     * 体检预约：T+日期+3位随机+4位自增，如T2109082340001
//     * 手术预约：O+日期+3位随机+4位自增，如T2109082350001
//     * 线下挂号：R+日期+3位随机+4位自增，如R2109082350001
    public static String newReserveSn(Long sequence, int reserveType) {
        if (sequence > 9999) {
            sequence = sequence % 10000;
        }
        StringBuilder reserveSn = new StringBuilder();
        //     * 预约类型0：门诊预约 1：检查预约 2：手术预约 3:线下挂号
        switch (reserveType) {
            case 0:
                reserveSn.append("C");
                break;
            case 1:
                reserveSn.append("T");
                break;
            case 2:
                reserveSn.append("O");
                break;
            case 3:
                reserveSn.append("R");
                break;
            case 4:
                reserveSn.append("G");
                break;
            default:
                log.error("预约类型错误：{}", reserveType);
        }
        Calendar calendar = Calendar.getInstance();
        // 获取当前年
        int year = calendar.get(Calendar.YEAR);
        reserveSn.append(year);
// 获取当前月
        int month = calendar.get(Calendar.MONTH) + 1;
        if (month < 10) {
            reserveSn.append("0").append(month);
        } else {
            reserveSn.append(month);
        }
// 获取当前日
        int day = calendar.get(Calendar.DATE);
        if (day < 10) {
            reserveSn.append("0").append(day);
        } else {
            reserveSn.append(day);
        }
        int random = new Random().nextInt(1000);
        if (random < 10) {
            reserveSn.append("00").append(random);
        } else if (random < 100) {
            reserveSn.append("0").append(random);
        } else {
            reserveSn.append(random);
        }
        if (sequence < 10) {
            reserveSn.append("000");
        }else if (sequence < 100){
            reserveSn.append("00");
        }else if (sequence < 1000){
            reserveSn.append("0");
        }
        return reserveSn.append(sequence).toString();
    }

    /**
     * 生成预约单时，根据角色设置默认状态及医患同意情况
     * @param roleType
     */
    public void dealCreateParamByRole(Integer roleType) {
        // 患者发起时，待医生确认
        if (AccountTypeEnum.isPatient(roleType)) {
            this.setReserveState(ReserveStateEnum.TO_BE_CONTACTED.getValue());
            this.setDoctorConfirmType(CureReserveConstant.CONFIRM_TYPE_TODO);
            this.setPatientConfirmType(CureReserveConstant.CONFIRM_TYPE_AGREE);
            return;
        }

        // 医生发起时，待患者确认
        if (AccountTypeEnum.isDoctor(roleType)) {
            this.setReserveState(ReserveStateEnum.MODIFY.getValue());
            this.setDoctorConfirmType(CureReserveConstant.CONFIRM_TYPE_AGREE);
            this.setPatientConfirmType(CureReserveConstant.CONFIRM_TYPE_TODO);
            return;
        }

        // BD发起时，需要医生先确认，患者再确认
        if (AccountTypeEnum.isAssistant(roleType)) {
            this.setReserveState(ReserveStateEnum.TO_BE_CONTACTED.getValue());
            this.setDoctorConfirmType(CureReserveConstant.CONFIRM_TYPE_TODO);
            this.setPatientConfirmType(CureReserveConstant.CONFIRM_TYPE_TODO);
            return;
        }

        // 健管发起时，待就诊
        if (AccountTypeEnum.isDoctorAssistant(roleType)) {
            this.setReserveState(ReserveStateEnum.TO_CONSULT.getValue());
            this.setDoctorConfirmType(CureReserveConstant.CONFIRM_TYPE_HELP_AGREE);
            this.setPatientConfirmType(CureReserveConstant.CONFIRM_TYPE_HELP_AGREE);
        }
    }

    /**
     * 患者确认预约单
     *
     * @param result   1-同意，0-不同意
     * @param isCancel 是否取消 1-取消 0-不取消 null不处理
     */
    public void patientConfirm(Integer result, Integer isCancel,Integer sourceFlagAi) {
        if (!Objects.equals(this.getReserveState(), ReserveStateEnum.MODIFY.getValue()) && !Objects.equals(sourceFlagAi, SourceFlagAiEnum.IS_AI.getCode())) {
            return;
        }
        if (YesNoEnum.isYes(result)) {
            this.setPatientConfirmType(CureReserveConstant.CONFIRM_TYPE_AGREE);
            if (Objects.equals(this.getDoctorConfirmType(), CureConfirmTypeEnum.AGREE.getValue()) || Objects.equals(this.getDoctorConfirmType(), CureConfirmTypeEnum.AGREE_AFTER_COMMUNICATION.getValue())) {
                this.setReserveState(ReserveStateEnum.TO_CONSULT.getValue());
            } else {
                this.setReserveState(ReserveStateEnum.TO_BE_CONTACTED.getValue());
            }
        } else {
            if (Objects.nonNull(isCancel) && YesNoEnum.isYes(isCancel)) {
                this.setPatientConfirmType(CureReserveConstant.CONFIRM_TYPE_REFUSE);
                this.setReserveState(ReserveStateEnum.CANCELLED.getValue());
            }else {
                this.setPatientConfirmType(CureReserveConstant.CONFIRM_TYPE_REFUSE);
                this.setReserveState(ReserveStateEnum.INVALID.getValue());
            }
        }
    }

    /**
     * 医生确认预约单
     *
     * @param result   1-同意，0-不同意
     * @param isCancel 是否取消 1-取消 0-不取消
     */
    public void doctorConfirm(Integer result, Integer isCancel) {
        if (!Objects.equals(this.getReserveState(), ReserveStateEnum.TO_BE_CONTACTED.getValue())) {
            return;
        }
        if (YesNoEnum.isYes(result)) {
            this.setDoctorConfirmType(CureReserveConstant.CONFIRM_TYPE_AGREE);
            if (Objects.equals(this.getPatientConfirmType(), CureConfirmTypeEnum.AGREE.getValue()) || Objects.equals(this.getPatientConfirmType(), CureConfirmTypeEnum.AGREE_AFTER_COMMUNICATION.getValue())) {
                this.setReserveState(ReserveStateEnum.TO_CONSULT.getValue());
            }else {
                this.setReserveState(ReserveStateEnum.MODIFY.getValue());
            }
        } else {
            if (Objects.nonNull(isCancel) && YesNoEnum.isYes(isCancel)) {
                this.setDoctorConfirmType(CureReserveConstant.CONFIRM_TYPE_REFUSE);
                this.setReserveState(ReserveStateEnum.CANCELLED.getValue());
            }else {
                this.setDoctorConfirmType(CureReserveConstant.CONFIRM_TYPE_REFUSE);
                this.setReserveState(ReserveStateEnum.INVALID.getValue());
            }
        }
    }

    /**
     * 健管确认预约单
     *
     * @param result           1-同意，0-不同意
     * @param isCancel         是否取消 1-取消 0-不取消
     * @param updateDateStatus 是否更新 0不更新 1更新
     */
    public void doctorAssistantConfirm(Integer result, Integer isCancel,Integer updateDateStatus) {
        if (YesNoEnum.isYes(result)) {
            //同意，直接把状态改为待就诊，子状态不为确认的，改为健管沟通后确定
            this.setReserveState(ReserveStateEnum.TO_CONSULT.getValue());
            //患者、医生不为确定或健管沟通后确认，改为健管沟通后确认
            if (!Objects.equals(this.getPatientConfirmType(), CureConfirmTypeEnum.AGREE.getValue())
                    || !Objects.equals(this.getPatientConfirmType(), CureConfirmTypeEnum.AGREE_AFTER_COMMUNICATION.getValue())) {
                this.setPatientConfirmType(CureConfirmTypeEnum.AGREE_AFTER_COMMUNICATION.getValue());
            }
            if (!Objects.equals(this.getDoctorConfirmType(), CureConfirmTypeEnum.AGREE.getValue())
                    || !Objects.equals(this.getDoctorConfirmType(), CureConfirmTypeEnum.AGREE_AFTER_COMMUNICATION.getValue())) {
                this.setDoctorConfirmType(CureConfirmTypeEnum.AGREE_AFTER_COMMUNICATION.getValue());
            }
            this.setDaOperatorType(ReserveDaOperationEnum.TO_BE_CONTACTED.getValue());
        } else {
            //不同意，如果传了复诊日期，改复诊日期，状态改为待就诊。未传复诊日期，改为取消
            if (Objects.nonNull(isCancel) && YesNoEnum.isYes(isCancel)) {
                //取消
                this.setReserveState(ReserveStateEnum.CANCELLED.getValue());
            } else {
                //传了复诊日期，修改日期
                if (Objects.nonNull(updateDateStatus) && YesNoEnum.isYes(updateDateStatus)) {
                    this.setPatientConfirmType(CureConfirmTypeEnum.AGREE_AFTER_COMMUNICATION.getValue());
                    this.setDoctorConfirmType(CureConfirmTypeEnum.AGREE_AFTER_COMMUNICATION.getValue());
                    this.setReserveState(ReserveStateEnum.TO_CONSULT.getValue());
                    this.setDaOperatorType(ReserveDaOperationEnum.TO_UPDATE_CONTACTED.getValue());
                } else {
                    //未传复诊日期，改为失效
                    this.setReserveState(ReserveStateEnum.INVALID.getValue());
                }
            }
        }
    }

    public String createReserveRole(Integer createdAccountType) {
        if (AccountTypeEnum.isDoctor(createdAccountType)) {
            return AccountTypeEnum.DOCTOR.getDescription();
        } else if (AccountTypeEnum.isPatient(createdAccountType)) {
            return AccountTypeEnum.PATIENT.getDescription();
        } else if (AccountTypeEnum.isAssistant(createdAccountType)) {
            return AccountTypeEnum.ASSISTANT.getDescription();
        } else if (AccountTypeEnum.isDoctorAssistant(createdAccountType)) {
            return "健管";
        } else {
            return StrUtil.EMPTY;
        }
    }

    public String getSimpleDateReserveTime() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(reserveDate);
    }
}
