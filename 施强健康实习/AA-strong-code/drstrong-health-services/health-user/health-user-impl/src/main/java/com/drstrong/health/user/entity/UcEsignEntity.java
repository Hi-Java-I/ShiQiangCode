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
@TableName("uc_esign")
public class UcEsignEntity implements Serializable {


	private static final long serialVersionUID = -8337314064321348325L;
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
	 * 电子签名类型 0 合同签章
	 */
	private Integer esignType;

	/**
	 * 签章图片路径（不包含域名）
	 */
	private String esignUrl;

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
