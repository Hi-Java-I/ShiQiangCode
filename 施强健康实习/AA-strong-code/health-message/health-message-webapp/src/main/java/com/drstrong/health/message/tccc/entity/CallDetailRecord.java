package com.drstrong.health.message.tccc.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 通话记录
 * </p>
 *
 * @author lx
 * @since 2023-02-01
 */
@Data
@TableName("call_detail_record")
public class CallDetailRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 主叫方类型：1患者、2医生、3销售bd、4医生助手
     */
    private Integer callerType;

    /**
     * 主叫用户中心id
     */
    private Long callerUcUserId;

    /**
     * 主叫方非用户中心id
     */
    private Long callerId;

    /**
     * 主叫方ErpId
     */
    private String callerErpId;

    /**
     * 主叫方姓名
     */
    private String callerName;

    /**
     * 被叫方类型：1患者、2医生、3销售bd、4医生助手
     */
    private Integer calleeType;

    /**
     * 被叫方用户中心id
     */
    private Long calleeUcUserId;

    /**
     * 被叫方非用户中心id
     */
    private Long calleeId;

    /**
     * 被叫方ErpId
     */
    private String calleeErpId;

    /**
     * 被叫方姓名
     */
    private String calleeName;

    /**
     * 医生用户中心id
     */
    private Long ucDoctorId;

    /**
     * 医生id
     */
    private Long doctorId;

    /**
     * 医生名字
     */
    private String doctorName;

    /**
     * 状态：0新建、1已回调
     */
    private Integer cdrStatus;

    /**
     * 腾讯云呼叫中心会话id
     */
    private String tcccSessionId;

    /**
     * 腾讯云呼叫中心录音记录id
     */
    private String tcccRecordId;

    /**
     * 会话结束状态：ok正常结束、unconnected未接通、error系统错误、unknown未知状态、notAnswer未接听、userReject拒接挂断、powerOff关机、numberNotExist空号、busy通话中、outOfCredit欠费、operatorError运营商线路异常、callerCancel主叫取消、notInService不在服务区
     */
    private String tcccEndStatus;

    /**
     * 会话整体方向：0呼入（患者回拨客服），1呼出（客服给患者拨打电话）
     */
    private Integer tcccDirection;

    /**
     * 会话开始时间
     */
    private Date tcccStartTime;

    /**
     * 响铃时间
     */
    private Date tcccRingTime;

    /**
     * 接听时间
     */
    private Date tcccAcceptTime;

    /**
     * 会话结束时间
     */
    private Date tcccEndTime;

    /**
     * 会话持续时长（结束时间 - 接听时间），单位秒
     */
    private Integer tcccDuration;

    /**
     * 腾讯云呼叫中心主叫方,邮箱或手机号
     */
    private String tcccCaller;

    /**
     * 腾讯云呼叫中心被叫方,邮箱或手机号
     */
    private String tcccCallee;

    /**
     * 挂断方（user - 用户挂断 或 seat - 坐席挂断）
     */
    private String tcccHungUpside;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 创建人
     */
    private Long createdBy;

    /**
     * 修改时间
     */
    private Date changedAt;

    /**
     * 修改人
     */
    private Long changedBy;

    /**
     * 删除标记：0未删除，1已删除
     */
    @TableLogic
    private Integer deleteFlag;

    /**
     * 乐观锁
     */
    private Integer version;

    /**
     * 业务类型 0:无，1:工单
     */
    private Integer businessType;

    /**
     * 业务信息，用JSON格式存储
     */
    private String businessInfo;

    /**
     * 处理人UCID
     */
    private Long processingBy;

    /**
     * 处理标识 0:未处理,1:已处理
     */
    private Integer processingFlag;

    /**
     * 服务事项
     */
    private String serviceMatters;

    /**
     * 0被动服务 1主动服务
     */
    private Integer serviceFlag;

    /**
     * 备注
     */
    private String mattersRemark;

}
