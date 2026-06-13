package com.drstrong.health.datasync.model.mall.order.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * mallOrder 数据校验的事件类
 *
 * @author liuqiuyi
 * @date 2022/11/28 14:11
 */
@Getter
public class MallOrderDataCheckEvent extends ApplicationEvent implements Serializable {
	private static final long serialVersionUID = 6322164283043247716L;

	/**
	 * 当前时间
	 */
	private LocalDateTime localDateTime;

	public MallOrderDataCheckEvent(Object source) {
		super(source);
		localDateTime = LocalDateTime.now();
	}
}