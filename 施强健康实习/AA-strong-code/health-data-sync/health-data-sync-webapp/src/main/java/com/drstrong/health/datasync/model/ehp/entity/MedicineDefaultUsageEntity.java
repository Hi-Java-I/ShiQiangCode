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
 * @date 2023/2/8 16:23
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
@TableName("p_medicine_default_usage")
public class MedicineDefaultUsageEntity implements Serializable {
	private static final long serialVersionUID = -3996205116573455692L;

	private static final String M = "每";
	private static final String C = "次";

	@TableId(type = IdType.INPUT)
	private Integer id;

	/**
	 * 药品skuId
	 */
	private Long skuId;

	/**
	 * 几月、几日 、几小时:有0.5的情况
	 */
	private Double dosageCycle;

	/**
	 * 单位：日、隔日、小时、周、月等
	 */
	private String dosageCycleUnit;

	/**
	 * 次数:有若干次的情况
	 */
	private Integer dosageCount;

	/**
	 * 每次几片,几毫克,几粒等等:有适量的情况
	 */
	private String eachDosageCount;

	/**
	 * 药品单位
	 */
	private String eachDoseUnit;

	/**
	 * 服用时间
	 */
	private String usageTime;

	/**
	 * 服用方式
	 */
	private String usageMethod;

	/**
	 * 用药周期
	 */
	private Integer medicationCycle;

	/**
	 * 最小规格包装数（如：一盒有多少片 ）
	 */
	private Double packagSpec;

	/**
	 * 药品单位:盒、瓶
	 */
	private String quantityUnit;

	/**
	 * 创建时间
	 */
	private Date createdAt;

	/**
	 * 创建人
	 */
	private String createdBy;

	/**
	 * 修改人
	 */
	private String changedBy;

	/**
	 * 修改时间
	 */
	private Date changedAt;

	/**
	 * 乐观锁
	 */
	private Integer version;

	public String getMedicationFrequency(){
		return M + dosageCycle + dosageCycleUnit + dosageCount + C;
	}
}
