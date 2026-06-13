package com.drstrong.health.user.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 查询用户合同的返回值
 *
 * @author liuqiuyi
 * @date 2022/9/26 14:28
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class QueryUserContractResultEntity extends UcUserContractEntity implements Serializable {
	private static final long serialVersionUID = 7586997669905242283L;

	/**
	 * 医生 id
	 */
	private Long doctorId;

	/**
	 * 医生名称
	 */
	private String doctorName;

    /**
     *  职业类别(1-医生, 2-心理咨询师)
     */

    private Integer careerType;

}
