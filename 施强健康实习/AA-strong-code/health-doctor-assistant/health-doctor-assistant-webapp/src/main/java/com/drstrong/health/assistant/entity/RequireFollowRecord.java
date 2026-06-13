package com.drstrong.health.assistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * 需求跟踪结果记录表
 */
@Data
@Accessors(chain = true)
@TableName("require_follow_record")
public class RequireFollowRecord implements Serializable {
    private static final long serialVersionUID = 202412022000523523L;
    /**
    * 自增主键
    */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
    * 患者UCID
    */
    private Long ucPatientId;

    /**
    * 医生UCID
    */
    private Long ucDoctorId;

    /**
    * 发放状态 0：未推送 1：已推送 2：取消推送 3；无需跟踪
    */
    private Integer recordSendStatus;

    /**
    * 创建场景：0：初始状态或健管提交 1：患者未绑定医生 2：补充诊疗记录无需复诊 3：患者已绑定医生未发起问诊 4：患者问诊后开具处方无复诊日期 5：患者补充诊疗记录无复诊日期 6：患者问诊后未开具处方
    */
    private Integer recordHitScene;

    /**
    * 创建场景命中详情
    */
    private String recordHitSceneDetail;

    /**
     * 预生成命中场景关联相关id
     */
    private String recordHitBusinessId;

    /**
    * 已推送关联工单ID
    */
    private String pushBusinessId;

    /**
     * 推送消息时间
     */
    private Date pushBusinessTime;

    /**
     * 实际发放命中创建场景：0：初始状态或健管提交 1：患者未绑定医生 2：补充诊疗记录无需复诊 3：患者已绑定医生未发起问诊 4：患者问诊后开具处方无复诊日期 5：患者补充诊疗记录无复诊日期 6：患者问诊后未开具处方
     */
    private Integer pushHitScene;

    /**
     * 实际发放场景命中详情
     */
    private String pushHitSceneDetail;

    /**
     * 实际生成的时候，命中场景关联相关id
     */
    private String pushHitBusinessId;

    /**
    * 健管填写关联工单ID
    */
    private Long businessWorkOrderId;

    /**
     * 健管填写上次命中场景（仅健管填充）
     */
    private Integer beforeRecordHitScene;

    /**
    * 跟踪结果枚举
    */
    private Long followRecordType;

    /**
    * 跟踪结果详情
    */
    private String followRecordDetail;

    /**
    * 下次跟踪时间
    */
    private Date followRecordNextTime;

    /**
    * 父id
    */
    private Long parentRecordId;


    /**
     * 自动或手动下次推送时，记录父id
     */
    private String parentRecordIdJson;

    /**
    * 无需跟踪标记 0:无需跟踪 1:需要跟踪
    */
    private Integer unFollowRecord;

    /**
    * 备注
    */
    private String remark;

    /**
    * 存在预约单才会取消推送，所以取消推送存入预约单id
    */
    private Long cureReserveId;

    /**
     * 推送成功后，关联的患者私聊工单
     */
    private Long privateChatWorkOrderId;

    /**
    * 操作人
    */
    private Long operatorId;

    /**
    * 操作人类型
    */
    private Integer operatorRule;

    /**
    * 创建时间
    */
    private Date createdAt;

    /**
    * 创建人
    */
    private Long createdBy;

    /**
    * 更新时间
    */
    private Date changedAt;

    /**
    * 更新人
    */
    private Long changedBy;

    /**
    * 1删除0正常
    */
    @TableLogic
    private Integer deletedFlag;
}