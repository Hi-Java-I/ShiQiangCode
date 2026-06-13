package com.drstrong.health.assistant.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;

/**
 * 医生助手工单关联乐桃工单系统
 * 
 * @author qiaojie
 * @email qiaojie@cnstrong.cn
 * @date 2022-07-25 10:38:44
 */
@Data
@TableName("da_work_order_relation")
public class DaWorkOrderRelationEntity implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键id
	 */
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 医生助手工单id
	 */
	private Long healthWorkOrderId;
	/**
	 * 乐桃工单id
	 */
	private Long letaoWorkOrderId;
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
