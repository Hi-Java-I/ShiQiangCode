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
 * 西药诊断信息
 *
 * @author liuqiuyi
 * @date 2023/2/8 14:46
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@TableName("dr_standard_diagnosis")
public class DrStandardDiagnosisEntity implements Serializable {
	private static final long serialVersionUID = -4875311079595112270L;

	/**
	 * 主键
	 */
	@TableId(type = IdType.INPUT)
	private Long id;

	/**
	 * 主要编码
	 */
	private String mainCode;

	/**
	 * 附加编码
	 */
	private String attachCode;

	/**
	 * 名称
	 */
	private String name;

	/**
	 * 别名
	 */
	private String alias;

	/**
	 * 常用搜索词
	 */
	private String commonKeywords;

	/**
	 * 初始权重(常用诊断，上限9)
	 */
	private Integer weightDef;

	/**
	 * 自定义权重(上限51)
	 */
	private Integer weightCustom;

	/**
	 * 乐观锁
	 */
	private Integer version;

	/**
	 * 创建时间
	 */
	private Date createdAt;

	/**
	 * 创建人
	 */
	private String createdBy;

	/**
	 * 更新时间
	 */
	private Date changedAt;

	/**
	 * 更新人
	 */
	private String changedBy;
}
