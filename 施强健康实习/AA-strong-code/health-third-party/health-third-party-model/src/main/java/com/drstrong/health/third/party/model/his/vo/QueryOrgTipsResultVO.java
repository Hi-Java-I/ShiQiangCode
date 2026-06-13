package com.drstrong.health.third.party.model.his.vo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author liuqiuyi
 * @date 2023/2/27 20:48
 */
@EqualsAndHashCode(callSuper = true)
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("4.1.19 查询机构提醒 返回值")
public class QueryOrgTipsResultVO extends HisApiResponseCommonVO implements Serializable {
	private static final long serialVersionUID = -1102189280289712735L;

	@ApiModelProperty("电子开票二维码")
	private String invoice_qr_code;

	@ApiModelProperty("取药提示")
	private List<DrugInfoVO> druginfo;

	@ApiModelProperty("通用提示信息列表 ")
	private List<CommonTipVO> common_tip_list;

	@AllArgsConstructor
	@NoArgsConstructor
	@Data
	@Builder
	@JsonIgnoreProperties(ignoreUnknown = true)
	@ApiModel("取药提示 返回值")
	public static class DrugInfoVO implements Serializable {
		private static final long serialVersionUID = -5526422506108498826L;

		@ApiModelProperty("取药流水号")
		private String drug_no;

		@ApiModelProperty("码值类型")
		private String code_type;

		@ApiModelProperty("取药码值-码值类型（bar、qr）")
		private String code_value;

		@ApiModelProperty("取药地点")
		private String drug_addr;

		@ApiModelProperty("取药窗口")
		private String drug_window;

		@ApiModelProperty("取药排序号")
		private String drug_seq_no;

		@ApiModelProperty("等待人数")
		private String wait_num;
	}

	@AllArgsConstructor
	@NoArgsConstructor
	@Data
	@Builder
	@JsonIgnoreProperties(ignoreUnknown = true)
	@ApiModel("提示项  返回值")
	public static class CommonTipVO implements Serializable {
		private static final long serialVersionUID = -6681642472214605037L;

		@ApiModelProperty("通用提醒")
		private String tip_title;

		@ApiModelProperty("提示项列表")
		private List<TipItemVO> tip_items;
	}

	@AllArgsConstructor
	@NoArgsConstructor
	@Data
	@Builder
	@JsonIgnoreProperties(ignoreUnknown = true)
	@ApiModel("提示项列表  返回值")
	public static class TipItemVO implements Serializable {
		private static final long serialVersionUID = -4613630980239869540L;

		@ApiModelProperty("提示键")
		private String tip_key;

		@ApiModelProperty("提示值")
		private String tip_value;

		@ApiModelProperty("码值类型（bar、qr）")
		private String code_type;

		@ApiModelProperty("取药码值")
		private String code_value;
	}
}
