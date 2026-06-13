package com.drstrong.health.user.vo.contract;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户订单详情
 *
 * @author liuqiuyi
 * @date 2022/9/17 22:01
 */
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("用户订单详情的返回值")
public class UcContractDetailVO implements Serializable {
	private static final long serialVersionUID = 2768244721657330657L;

	@ApiModelProperty("合同id")
	private Long contractId;

	@ApiModelProperty("用户 ID,非账户中心 id")
	private Long userId;

	@ApiModelProperty("医生名称")
	private String doctorName;

	@ApiModelProperty("公司名称")
	private String agencyName;

	@ApiModelProperty("合同名称")
	private String contractName;

	@ApiModelProperty("合同编号")
	private String contractNo;

	@ApiModelProperty("合同状态")
	private Integer contractStatus;

	@ApiModelProperty("合同状态名称")
	private String contractStatusStr;

    /**
     *  职业类别(1-医生, 2-心理咨询师)
     */

    @ApiModelProperty(value = "职业类别(1-医生, 2-心理咨询师)")
    private Integer careerType;

    /**
     *  职业类别(1-医生, 2-心理咨询师)
     */

    @ApiModelProperty(value = "职业类别(1-医生, 2-心理咨询师)")
    private String careerTypeString;

	@ApiModelProperty("合同效力类型（0：永久有效，1：有效期限）")
	private Integer contractEffectType;
	/**
	 * 平台类型（0：施强，1：霖珑云）
	 */
	@ApiModelProperty("平台类型（0：施强，1：霖珑云）")
	private Integer platformType;

	@ApiModelProperty("合同生效时间")
	@JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime contractEffectTime;

	@ApiModelProperty("合同失效时间")
	@JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime contractLoseEffectTime;

	@ApiModelProperty("合同创建时间")
	@JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime createTime;

	@ApiModelProperty("签署时间")
	@JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime signedTime;

	@ApiModelProperty("合同地址信息")
	private List<ContractUrlInfoVO> contractUrlInfoVoList;



	@Data
	@AllArgsConstructor
	@NoArgsConstructor
	@Builder
	@JsonIgnoreProperties(ignoreUnknown = true)
	@ApiModel("合同地址信息")
	public static class ContractUrlInfoVO implements Serializable {
		private static final long serialVersionUID = -5221674122469781770L;

		@ApiModelProperty("合同地址类型 0-初始,1-已签名")
		private Integer contractUrlType;

		@ApiModelProperty("合同地址")
		private String contractUrl;
	}
}
