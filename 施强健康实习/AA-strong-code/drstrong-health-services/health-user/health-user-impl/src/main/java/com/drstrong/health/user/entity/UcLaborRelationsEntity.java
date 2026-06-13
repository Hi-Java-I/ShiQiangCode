package com.drstrong.health.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * @author zkp
 * @description 劳动关系表
 * @date 2022-09-16 20:02:52
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@TableName("uc_labor_relations")
public class UcLaborRelationsEntity implements Serializable {


	private static final long serialVersionUID = -6914980629264334504L;
	/**
	 * 主键
	 */
	@TableId(type = IdType.INPUT)
	private Long id;
	/**
	 * 用户中心ID
	 */
	private Long ucUserId;

	/**
	 * 0 灵工 1 劳务
	 */
	private Integer laborStatus;


	/**
	 * 创建时间
	 */
	@TableField(fill = FieldFill.INSERT)
	private LocalDateTime createdAt;
	/**
	 * 创建人
	 */
	private Long createdBy;
	/**
	 * 修改时间
	 */
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private LocalDateTime changedAt;
	/**
	 * 修改人
	 */
	private Long changedBy;
	/**
	 * 是否删除 0：正常 1：删除
	 */
	@TableLogic
	private Integer delFlag;
}
