package com.drstrong.health.order.model.response.order;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2023/2/15 11:09
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("处方信息详情")
public class RecommDetailResponse extends RecommCommonResponse implements Serializable {
	private static final long serialVersionUID = -650901331962421340L;

	@ApiModelProperty("b2c中的订单编号,供应链四期迁移完成后,这里是商城订单编号")
	private String b2cOrderSn;

	@ApiModelProperty("b2c中的父订单编号,供应链四期迁移完成后,这里是商城订单编号")
	private String b2cParentOrderSn;

	@ApiModelProperty("b2c中的订单id,供应链四期迁移完成后,这里是商城订单编号")
	private Long b2cOrderId;

	@ApiModelProperty("b2c中的订单的创建时间,供应链四期迁移完成后,这里是商城订单创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date b2cOrderCreateTime;

	@ApiModelProperty("虚拟父订单编号，用于支付的编号")
	private String orderCombineSn;

	@ApiModelProperty("西药诊断详情")
	private List<WesternDiagnosisDetailDTO> diagnosisDetailDTOList;

	@ApiModelProperty("西药详情")
	private List<WesternMedicineDetailDTO> medicineDetailDTOList;

	@Data
	@Builder
	@AllArgsConstructor
	@NoArgsConstructor
	@ApiModel("西药诊断详情")
	public static class WesternDiagnosisDetailDTO implements Serializable {
		private static final long serialVersionUID = -2641358235620774546L;

		@ApiModelProperty("诊断 id")
		private Long diagnosisId;

		@ApiModelProperty("诊断主要编码")
		private String mainCode;

		@ApiModelProperty("诊断附加编码")
		private String attachCode;

		@ApiModelProperty("诊断名称")
		private String name;

		@ApiModelProperty("诊断别名")
		private String alias;
	}

	@Data
	@Builder
	@AllArgsConstructor
	@NoArgsConstructor
	@ApiModel("西药详情")
	public static class WesternMedicineDetailDTO implements Serializable {
		private static final long serialVersionUID = 5694593185908245719L;

		@ApiModelProperty("skuId")
		private Long skuId;

		@ApiModelProperty("sku编码")
		private String skuCode;

		@ApiModelProperty("sku名称")
		private String skuName;

		@ApiModelProperty("sku规格")
		private String skuPackingSpec;

		@ApiModelProperty("包装单位")
		private String packingUnit;

		@ApiModelProperty("售价")
		private Long salePrice;

		@ApiModelProperty("数量")
		private Integer quantity;

		@ApiModelProperty("用法用量id")
		private Long medicationDefaultUsageId;

		@ApiModelProperty("用量周期")
		private Double dosageCycle;

		@ApiModelProperty("用量周期单位")
		private String dosageCycleUnit;

		@ApiModelProperty("用量次数")
		private String dosageCount;

		@ApiModelProperty("用法")
		private String usageMethod;

		@ApiModelProperty("使用时间")
		private String usageTime;

		@ApiModelProperty("每次用量")
		private String eachDosageCount;

		@ApiModelProperty("每次用量单位")
		private String eachDoseUnit;

		@ApiModelProperty("用药周期")
		private Double drugCycle;

		@ApiModelProperty("用药周期单位")
		private String drugCycleUnit;
	}
}
