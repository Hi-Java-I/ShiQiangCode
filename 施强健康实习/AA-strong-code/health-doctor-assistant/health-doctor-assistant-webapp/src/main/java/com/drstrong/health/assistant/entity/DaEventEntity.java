package com.drstrong.health.assistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 医生助手工单事件表
 * 
 * @author qiaojie
 * @email qiaojie@cnstrong.cn
 * @date 2021-12-22 10:34:22
 */
@Data
@TableName("da_event")
public class DaEventEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 事件规则id
	 */
	private String eventId;
	/**
	 * 阶段: 2：诊前，3：诊中，4：诊后，1：其他
	 */
	private Integer stage;
	private String stageContent;
	/**
	 * 事件类型:stage + 序号
	 */
	private String eventType;
	/**
	 * 代办事项：患者已开始问诊，待提醒医生接诊
	 */
	private String eventContent;
	/**
	 * 事件类型：医生待接诊
	 */
	private String eventTypeContent;
	/**
	 * 事件规则
	 */
	private String eventRule;
	/**
	 * 过期条件
	 */
	private String expireCondition;
	/**
	 * 待提醒人类型：0：患者，1：医生
	 */
	private Integer toBeRemindedType;
	/**
	 * 使用状态：1：开启，0：禁用
	 */
	private Integer useStatus;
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
	 * 优先级
	 * */
	private Integer priority;

}
