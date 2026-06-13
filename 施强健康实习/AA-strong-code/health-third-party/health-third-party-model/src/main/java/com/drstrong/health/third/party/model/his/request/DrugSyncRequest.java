package com.drstrong.health.third.party.model.his.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 4.1.2 药品目录 DTO
 *
 * @author liuqiuyi
 * @date 2023/2/8 15:29
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("4.1.2 药品目录 DTO")
public class DrugSyncRequest extends HisApiRequestCommon implements Serializable {
	private static final long serialVersionUID = 595997647907144671L;

	@ApiModelProperty("药品目录编码，互联网医院系统中唯一号")
	private String med_list_codg;

	@ApiModelProperty("药品商品名")
	private String drug_prodname;

	@ApiModelProperty("药品通用名")
	private String genname_codg;

	@ApiModelProperty("药品剂型")
	private String drug_dosform_name;

	@ApiModelProperty("药品规格")
	private String drug_spec;

	@ApiModelProperty("生产企业名称")
	private String prodentp_name;

	@ApiModelProperty("最小计量单位")
	private String min_unt;

	@ApiModelProperty("最小单位计量")
	private String min_unt_capacity;

	@ApiModelProperty("最小包装单位")
	private String min_pacunt;

	@ApiModelProperty("包装单位")
	private String pacunt;

	@ApiModelProperty("包装数量")
	private Integer convrat;

	@ApiModelProperty("药品类别")
	private String drug_type;
}
