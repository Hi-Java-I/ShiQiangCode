package com.drstrong.health.datasync.model.ehp.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @author liuqiuyi
 * @date 2023/2/8 16:08
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@TableName("dr_department")
public class DrDepartmentEntity implements Serializable {
	private static final long serialVersionUID = -5595431174704371236L;

	@TableId(type = IdType.INPUT)
	private Integer id;

	private String name;

	private int parentId;

	private Boolean available;

	private String createdBy;

	private Date createdAt;

	private String changedBy;

	private Date changedAt;

	private Integer sort;
}
