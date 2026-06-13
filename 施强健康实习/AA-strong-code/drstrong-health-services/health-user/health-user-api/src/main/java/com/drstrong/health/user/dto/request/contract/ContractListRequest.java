package com.drstrong.health.user.dto.request.contract;

import com.drstrong.health.common.model.PageRequestDTO;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 合同列表查询参数
 *
 * @author liuqiuyi
 * @date 2022/9/16 17:31
 */
@EqualsAndHashCode(callSuper = true)
@Data
@ApiModel("合同列表查询入参信息")
public class ContractListRequest extends PageRequestDTO implements Serializable {
	private static final long serialVersionUID = -4616450455533703132L;

	@ApiModelProperty("用户账号 id,老的 id,非账户中心 id")
	private Long userId;

	@ApiModelProperty("医生姓名")
	private String doctorName;

    /**
     *  职业类别(1-医生, 2-心理咨询师)
     */

    @ApiModelProperty(value = "职业类别(1-医生, 2-心理咨询师)")
    private Integer careerType;


    @ApiModelProperty("甲方id (集团id,0：集团性质，1：海南互联网医院，2：桐庐互联网医院)")
	private Integer agencyId;

	@ApiModelProperty("合同编号")
	private String templateCode;

	@ApiModelProperty("合同状态")
	private Integer contractStatus;

	@ApiModelProperty("创建开始时间")
	@JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime createTimeFrom;

	@ApiModelProperty("创建结束时间")
	@JsonFormat(locale = "zh", timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
	private LocalDateTime createTimeTo;
}
