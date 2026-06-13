//package com.drstrong.health.assistant.model.request;
//
//import com.drstrong.health.common.enums.BacklogOperationEnum;
//import com.drstrong.health.common.enums.BacklogTypeEnum;
//import io.swagger.annotations.ApiModel;
//import lombok.Data;
//
//import java.util.Date;
//
///**
// * @author xushaohua
// * @since 2022/7/5
// */
//@Data
//@ApiModel("线下挂号预约记录请求实体类")
//public class CureReserveRequest {
//
//    /**
//     * 待办类型
//     */
//    private BacklogTypeEnum backlogType;
//
//    /**
//     * 线下挂号操作类型
//     */
//    private BacklogOperationEnum backlogOperation;
//
//    /**
//     * 待办人id：医生：doctorId
//     */
//    private Long ownerId;
//
//    /**
//     * 待办人ucId：医生：ucDoctorId
//     */
//    private Long ucOwnerId;
//
//    /**
//     * 待办人类型  0：医生的待办   1 : 医助的待办
//     */
//    private Integer backlogOwnerType;
//
//    /**
//     * 业务类型：0：医生预约挂号  1：医生续方申请  2：正常问诊待接诊提醒  3：预约问诊待接诊提醒   4：医生的日程  101：医助的日程
//     */
//    private Integer businessType;
//
//    /**
//     * 优先级： 0  1  2
//     */
//    private Integer priority;
//
//    /**
//     * 待办状态 0：待处理  1：已处理
//     */
//    private Integer backlogStatus;
//
//    /**
//     * 业务状态 0：无状态 默认值    根据不同业务设定
//     * 预约挂号时：1：待确认  2：待就诊  3：待开方
//     */
//    private Integer businessStatus;
//
//    /**
//     * 待办标题
//     */
//    private String backlogTitle;
//
//    /**
//     * 待办内容
//     */
//    private String backlogContent;
//
//    /**
//     * 待办对象业务id：如果患者则为患者id
//     */
//    private Long businessId;
//
//    /**
//     * 待办对象业务名：如果是患者则为患者姓名
//     */
//    private String businessName;
//
//    /**
//     * 备注
//     */
//    private String remark;
//
//    /**
//     * 过期时间
//     */
//    private Date expiredTime;
//
//    /**
//     * 提醒时间
//     */
//    private Date remindTime;
//
//    /**
//     * 创建人类型 1 医生，0患者，6 bd  7 医助
//     */
//    private Long createdByIdentity;
//
//    /**
//     * 创建时间
//     */
//    private Date createdAt;
//
//    /**
//     * 创建人
//     */
//    private Long createdBy;
//
//    /**
//     * 更新时间
//     */
//    private Date changedAt;
//
//    /**
//     * 更新人
//     */
//    private Long changedBy;
//
//}
