package com.drstrong.health.common.model.trace.cure;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.drstrong.health.common.enums.ReserveEntryEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class CureReserveActionRecordInfo {

    private static final long serialVersionUID = 1L;

    public static final String ACTION_ADD = "add";
    public static final String ACTION_UPDATE = "update";

    @ApiModelProperty(value = "ReserveEntryEnum.getAction")
    private String action;

    @ApiModelProperty(value = "ReserveEntryEnum.getName")
    private String reserveEntryName;

    @ApiModelProperty(value = "ReserveEntryEnum")
    private ReserveEntryEnum reserveEntryEnum;

    private CureReserveInfo beforeUpdateCureReserveInfo;

    @ApiModelProperty(value = "cure_reserve_information 实体类对象 CureReserveOrder")
    private CureReserveInfo cureReserveInfo;

    @ApiModelProperty(value = "公共eventUser")
    private String eventUser;

    @ApiModelProperty(value = "预约单ID")
    private Long cureReserveId;

    @ApiModelProperty(value = "提交的角色")
    private Integer submitRoleAccountType;

    @ApiModelProperty(value = "是否修改复诊日 0-未修改 1-已修改")
    private Integer modifyReserveDateFlag;

    @ApiModelProperty(value = "复诊预约入口  1-处方 2-推送补充诊疗记录卡片 3-患者档案补充诊疗记录  4-复诊预约")
    private Integer reserveEntry;

    @Data
    public static class CureReserveInfo {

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
        private Integer revisitType;

        /**
         * 医生确认结果：0-待确认，1-同意，2-不同意，3-健管沟通后同意
         */
        private Integer doctorConfirmType;

        /**
         * 患者确认结果：0-待确认，1-同意，2-不同意，3-健管沟通后同意
         */
        private Integer patientConfirmType;

        /**
         * 医生意向复诊日期
         */
        private Date doctorIntentionDate;

        /**
         * 医生意向复诊提醒具体时间段:0-未设置 1-上午 2-下午
         */
        private Integer doctorIntentionDateDetail;

        /**
         * 复诊提醒日期具体时间端: 0-未设置 1-上午 2-下午
         */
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
        private String mobile;
        /**
         * 预约类型 0：门诊预约 1：检查预约 2：手术预约 3：复诊预约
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

        /**
         * 备注
         */
        private String remark;

        /**
         * 健管操作 0-确认 1-修改
         * 不入库数据，虚拟字段，因为消息发放以实体类为入参，健管一言堂直接变为待就诊，判断不了是确认还是修改
         */
        private Integer daOperatorType;

    }

}
