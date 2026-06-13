package com.naiterui.ehp.bs.doctor.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;


/**
 * @author lishixuan
 */

@AllArgsConstructor
@NoArgsConstructor
@Getter
public enum ConfigStatusEnum {

	/**
	 * 完成状态：0-未完成，1-已完成
	 */
	CONFIG_UNFINISHED(0, "未完成"),

	CONFIG_FINISH(1, "已完成"),
	;

	private Integer code;

	private String value;
}
