package com.drstrong.health.order.model.old;

import lombok.Data;

import java.io.Serializable;

/**
 * cms 用户信息
 * @author liuqiuyi
 * @date 2022/10/12 15:26
 */
@Data
public class UserVO implements Serializable {
	private static final long serialVersionUID = -7639151879407594263L;

	private Long id;

	private String name;

	private String username;
}
