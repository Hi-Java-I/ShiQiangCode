package com.drstrong.health.user.vo.contract;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 分页查询合同信息列表的返回值
 *
 * @author liuqiuyi
 * @date 2022/9/16 17:45
 */
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("分页查询合同信息列表的返回值")
public class PageContractListVO implements Serializable {
	private static final long serialVersionUID = -1448799663509702145L;

	@ApiModelProperty("合同 id")
	private Long contractId;

	@ApiModelProperty("模板编号")
	private String templateCode;

	@ApiModelProperty("合同编号")
	private String contractNo;

	@ApiModelProperty("合同名称")
	private String contractName;

	@ApiModelProperty("用户账号 id,老的 id,非账户中心 id")
	private Long userId;

	@ApiModelProperty("医生名称")
	private String doctorName;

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

	@ApiModelProperty("企业名称")
	private String agencyName;

	@ApiModelProperty("合同状态")
	private Integer contractStatus;

	@ApiModelProperty("合同状态名称")
	private String contractStatusStr;

	@ApiModelProperty("合同效力类型（0：永久有效，1：有效期限）")
	private Integer contractEffectType;

	@ApiModelProperty("合同生效时间")
	@JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime contractEffectTime;

	@ApiModelProperty("合同失效时间")
	@JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime contractLoseEffectTime;

	@ApiModelProperty("合同创建时间")
	@JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime createTime;
}
