package cn.strong.letao.work.order.model;

import cn.strong.mybatis.model.MyBatisPlusBaseModel;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 工单信息表
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-07-15
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("workorder_info")
public class WorkorderInfo extends MyBatisPlusBaseModel<WorkorderInfo> {

    private static final long serialVersionUID = 1L;

    /**
     * 工单id
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 工单标题
     */
    @TableField(value = "title")
    private String title;

    /**
     * 业务类型 1私聊工单 2建档工单 3随访确认工单 4疗效追踪工单
     */
    @TableField(value = "business_type")
    private Integer businessType;

    /**
     * 工单类型,1001:BD回复工单;1002:医助跟进工单;1003:BD管理抄送工单 1004:代办
     */
    @TableField(value = "type")
    private Integer type;

    /**
     * 工单等级，10:低;20:中;30:高;
     */
    @TableField(value = "priority")
    private Integer priority;

    /**
     * 工单来源，1:系统;2:个人;
     */
    @TableField(value = "source")
    private Integer source;

    /**
     * 工单状态，1:待分配，100:待处理,101:处理中 200:已完成;400:已失效;
     */
    @TableField(value = "state")
    private Integer state;

    /**
     * 子状态  json  second_state 子状态:1已解决 2未解决 3无需解决 4条件失效 5超时失效 6已过期 7无法处理'
     */
    @TableField(value = "sub_state")
    private String subState;

    /**
     * 关联的工单id,例如：如果工单类型为跟进工单或抄送工单，则关联的工单id为BD工单id
     */
    @TableField(value = "parent_id")
    private Long parentId;

    /**
     * 系统类型ID
     */
    @TableField(value = "system_id")
    private Long systemId;

    /**
     * 工单备注
     */
    @TableField(value = "remark")
    private String remark;

    /**
     * 工单所属用户id
     */
    @TableField(value = "belong_user_id")
    private Long belongUserId;

    /**
     * 工单完成用户id
     */
    @TableField(value = "complete_user_id")
    private Long completeUserId;

    /**
     * 工单开始时间--分配成功
     */
    @TableField(value = "start_time")
    private LocalDateTime startTime;

    /**
     * 工单超时时间
     */
    @TableField(value = "timeout_time")
    private LocalDateTime timeoutTime;

    /**
     * 工单完成时间
     */
    @TableField(value = "complete_time")
    private LocalDateTime completeTime;


    /**
     * 处理时间
     */
    @TableField(value = "deal_time")
    private LocalDateTime dealTime;

    /**
     * 工单完成耗时
     */
    @TableField(value = "duration")
    private Long duration;

    /**
     * 扩展信息,json格式
     */
    @TableField(value = "extra_info")
    private String extraInfo;

    /**
     * 租户id
     */
    @TableField(value = "tenant_id")
    private Integer tenantId;

    /**
     * 父级路径
     */
    @TableField(value = "parent_path")
    private String parentPath;

    /**
     * 任务完成度
     */
    @TableField(value = "task_complete_progress")
    private BigDecimal taskCompleteProgress;

    /**
     * 任务类型
     */
    @TableField(value = "task_type_id")
    private Long taskTypeId;

    /**
     * 任务拓展信息，json格式
     */
    @TableField(value = "task_extra_info")
    private String taskExtraInfo;
    /**
     * 任务子状态的二级状态
     */
    @TableField(value = "sub_state_secondState", insertStrategy = FieldStrategy.NEVER, updateStrategy = FieldStrategy.NEVER)
    private Integer subStateSecondState;

    @TableField(exist = false)
    private String processTitle;

    @TableField(exist = false)
    private Boolean hasExpired;

    /**
     * 对接方的业务唯一id
     */
    @TableField(value = "biz_id")
    private String bizId;

    /**
     * 其他角色信息Map，key为角色类型，value为角色人ID列表
     */
    @TableField(exist = false)
    private Map<Integer, List<Long>> otherRoleMap;

    /**
     * 已分配次数
     */
    @TableField(value = "allocated_num")
    private Integer allocatedNum;

    /**
     * 工单状态标签：1-自动完成（无痕迹）；2-健管完成；3-自动完成（有痕迹）
     */
    @TableField(value = "state_tag")
    private Integer stateTag;

    /**
     * 工单挂起标签：0-不挂起；1-主动挂起；2-自动挂起
     */
    @TableField(value = "suspend_tag")
    private Integer suspendTag;

    /**
     * 关联工单
     */
    @TableField(value = "relation_sign")
    private Long relationSign;

    @Override
    public Serializable pkVal() {
        return this.id;
    }

}
