package com.drstrong.health.third.party.model.his.request;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * HIS 接口中公共的对象
 *
 * @author liuqiuyi
 * @date 2023/2/8 14:58
 */
@Data
@ApiModel("HIS 接口中公共的对象")
public class HisApiRequestCommon implements Serializable {
	private static final long serialVersionUID = -6329041001076559516L;

	@ApiModelProperty("医疗机构ID")
	private String med_org_id;
}
