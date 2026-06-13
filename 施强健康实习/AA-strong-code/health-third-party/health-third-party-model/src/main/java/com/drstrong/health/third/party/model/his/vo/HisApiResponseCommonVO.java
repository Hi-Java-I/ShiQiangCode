package com.drstrong.health.third.party.model.his.vo;

import com.drstrong.health.common.exception.BusinessException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Objects;

/**
 * HIS 接口中公共的对象
 *
 * @author liuqiuyi
 * @date 2023/2/8 14:58
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@ApiModel("HIS 接口中响应值的公共对象")
public class HisApiResponseCommonVO implements Serializable {
	private static final long serialVersionUID = -6329041001076559516L;

	public static final String SUCCESS = "SUCCESS";

	public static final String ERROR = "ERROR";

	@ApiModelProperty("可选值：SUCCESS、ERROR， SUCCES代表成功，ERROR代表失败。")
	private String result;

	@ApiModelProperty("失败信息")
	private String msg;

	/**
	 * 判断是否返回成功
	 *
	 * @author liuqiuyi
	 * @date 2023/2/9 10:08
	 */
	public Boolean checkIsSuccess() {
		return Objects.equals(SUCCESS, result);
	}

	/**
	 * 判断是否返回成功
	 *
	 * @author liuqiuyi
	 * @date 2023/2/9 10:08
	 */
	public void checkIsSuccessThrowError() {
		if (!checkIsSuccess()) {
			throw new BusinessException("HIS接口返回值异常,业务接口响应不是SUCCESS");
		}
	}

	/**
	 * 正常返回值
	 */
	public void buildSuccessInfo() {
		this.result = SUCCESS;
		this.msg = "";
	}

	/**
	 * 异常返回值
	 */
	public void buildErrorInfo(String errorMsg) {
		this.result = ERROR;
		this.msg = errorMsg;
	}
}
