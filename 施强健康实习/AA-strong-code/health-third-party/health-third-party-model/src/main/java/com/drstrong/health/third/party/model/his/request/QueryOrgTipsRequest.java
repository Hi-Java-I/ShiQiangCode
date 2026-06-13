package com.drstrong.health.third.party.model.his.request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * @author liuqiuyi
 * @date 2023/2/27 20:38
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("4.1.19 查询机构提醒")
public class QueryOrgTipsRequest implements Serializable {
	private static final long serialVersionUID = 598344450024766308L;

	@ApiModelProperty("医疗机构ID")
	private String med_org_id;

	@ApiModelProperty("就诊凭证类型")
	private String mdtrt_cert_type;

	@ApiModelProperty("就诊凭证编号")
	private String mdtrt_cert_no;

	@ApiModelProperty("患者院内证件号")
	private String his_cust_id;

	@ApiModelProperty("患者院内证件类型")
	private String his_cust_type;

	@ApiModelProperty("机构系统跟踪号")
	private String org_trace_no;

	@ApiModelProperty("单据流水号")
	private String doc_trace_no;
}
