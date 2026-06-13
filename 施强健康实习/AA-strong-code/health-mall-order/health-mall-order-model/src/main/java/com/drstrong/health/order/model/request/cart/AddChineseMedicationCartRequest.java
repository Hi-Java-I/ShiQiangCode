package com.drstrong.health.order.model.request.cart;

import com.drstrong.health.order.constants.enums.PrescriptionTypeEnum;
import com.naiterui.ehp.bp.bo.b2c.VirtualGoodsDTO;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.Date;

/**
 * 中药添加购物车入参
 *
 * @author zkp
 * @date 2022/07/29 19:45
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ApiModel("添加购物车入参,供应链四期后所有类型的处方都添加到mallOrder的购物车")
public class AddChineseMedicationCartRequest implements Serializable {

	private static final long serialVersionUID = 7827591492729756565L;

	/**
	 * 处方类型 1-西药，2-中药，3-健康辅助方
	 * @see PrescriptionTypeEnum
	 */
	@ApiModelProperty("处方类型 1-西药，2-中药，3-健康辅助方")
	private Integer recommendType;

	@ApiModelProperty("处方 id")
	@NotNull(message = "处方 id 不能为空")
	private Long prescriptionId;

	@ApiModelProperty("处方过期时间")
	private Date expireAt;

	@ApiModelProperty("互联网医院 id")
	@NotNull(message = "互联网医院 id 不能为空")
	private Integer agencyId;

	@ApiModelProperty(value = "患者用户中心id")
	private Long ucPatientId;

	@ApiModelProperty(value = "虚拟商品对象")
	private VirtualGoodsDTO virtualGoods;
}
