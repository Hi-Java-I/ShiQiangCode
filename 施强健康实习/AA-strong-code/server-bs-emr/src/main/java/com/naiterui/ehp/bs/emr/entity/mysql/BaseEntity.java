/**
 * Copyright (c) 2019, zhonglian . All rights reserved. Use is subject to license terms.
 */
package com.naiterui.ehp.bs.emr.entity.mysql;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

import static com.baomidou.mybatisplus.annotation.IdType.AUTO;

/**
 * 实体类基类
 * 
 * @author xushaohua
 *
 */
@Data
public class BaseEntity implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 目前用的自增id
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@TableId(type = AUTO)
	private Long id;

	/**
	 * 创建时间
	 */
	@JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date createdAt ;

	/**
	 * 修改时间
	 */
	@JsonFormat(pattern= "yyyy-MM-dd HH:mm:ss",timezone = "GMT+8")
	@DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	private Date changedAt = new Date();

	/**
	 * 创建人
	 */
	private Long createdBy;

	/**
	 * 修改人
	 */
	private Long changedBy;

	/**
	 * 删除标记  1表示已删除
	 */
	private Boolean deleteFlag = false;
}
