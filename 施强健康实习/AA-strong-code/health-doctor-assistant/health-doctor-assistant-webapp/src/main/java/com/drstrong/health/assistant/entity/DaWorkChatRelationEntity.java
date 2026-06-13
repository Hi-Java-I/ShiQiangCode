package com.drstrong.health.assistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 私聊工单事件记录
 */
@Data
@TableName("da_work_chat_relation")
public class DaWorkChatRelationEntity implements Serializable {
	private static final long serialVersionUID = 1L;
	/**
	 * 数据状态有效
	 */
	public final static int  valid_static = 0;
	/**
	 * 数据状态作废
	 */
	public final static int  invalid_static = 1;
	/**
	 * 主键
	 */
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 消息id
	 */
	private Long msgId;
	/**
	 * 患者id
	 */
	private Long ucPatientId;
	/**
	 * 群组ID
	 */
	private String groupId;
	/**
	 * 工单id
	 */
	private Long workOrderId;
	/**
	 * 工单状态：1：待分配 2 待处理 3 处理中 4 已完成 5 已失效
	 */
	private Integer orderStatus;
	/**
	 * 创建工单时间
	 */
	private Date workTime;

	/**
	 * 会话状态：0：正常 1 作废
	 */
	private Integer delFlag;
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


}
