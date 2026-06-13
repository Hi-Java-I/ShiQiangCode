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
 * 4.1.1 疾病与诊断目录 DTO 对象
 *
 * @author liuqiuyi
 * @date 2023/2/8 14:58
 */
@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@ApiModel("4.1.1 疾病与诊断目录 DTO 对象")
public class DiagnosisSyncRequest extends HisApiRequestCommon implements Serializable {
	private static final long serialVersionUID = -6055075310168531799L;

	@ApiModelProperty("诊断目录ID，互联网医院系统中唯一号")
	private String diag_list_id;

	@ApiModelProperty("诊断名称")
	private String diag_name;

	@ApiModelProperty("诊断代码，ICD-10")
	private String diag_code;

	@ApiModelProperty("诊断类型")
	private String diag_type;
}
