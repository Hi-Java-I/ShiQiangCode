package com.drstrong.health.order.model.response.order;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Date;

/**
 * @author liuqiuyi
 * @date 2023/2/15 11:11
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("处方基础信息")
public class RecommCommonResponse implements Serializable {
	private static final long serialVersionUID = 5047785154557930173L;

	@ApiModelProperty("订单所属医生id(医生的 UcUserId)")
	private Long doctorId;

	@ApiModelProperty("医生名称")
	private String doctorName;

	@ApiModelProperty("医生国家医保编码")
	private String doctorNationMedicalCode;

	@ApiModelProperty("医生部门id")
	private Long departmentId;

	@ApiModelProperty("医生部门名称")
	private String departmentName;

	@ApiModelProperty("处方类型，1-西药 2-中药 3-健康辅助方")
	private Integer businessType;

	@ApiModelProperty("中药处方/西药处方/健康辅助方id")
	private Long businessId;

	@ApiModelProperty("中药处方/西药处方/健康辅助方编号")
	private String businessSn;

	@ApiModelProperty("处方总金额")
	private Long totalAmount;

	@ApiModelProperty("中药处方/西药处方/健康辅助方 创建时间")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
	private Date businessCreateTime;
}
