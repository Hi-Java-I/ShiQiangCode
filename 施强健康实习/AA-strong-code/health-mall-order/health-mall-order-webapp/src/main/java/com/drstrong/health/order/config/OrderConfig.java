package com.drstrong.health.order.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * mallOrder 配置类
 *
 * @author zkp
 */
@Data
@Configuration
public class OrderConfig {

	@Deprecated
	@Value("${prescription.mall.invalid.albuy}")
	private String invalidPrescriptionAlBuy;

	@Deprecated
	@Value("${prescription.mall.invalid.unbuy}")
	private String invalidPrescriptionUnBuy;

	@Deprecated
	@Value("${prescription.mall.invalid.miniprogram.content}")
	private String invalidPrescriptionContent;

	@Value("${new.invalid.prescription.content}")
	private String newInvalidPrescriptionContent;

	@Value("${invalid.health.prescription.content}")
	private String invalidHealthPrescriptionContent;

	@Value("${mall.order.robot}")
	private String orderRobot;

	@Value("${mall.order.invoice.robot}")
	private String orderInvoiceRobot;

	@Value("${mall.order.calculate.robot}")
	private String orderCalculateRobot;

	@Value("${order.tip.title.flag:true}")
	private Boolean orderTipTitleFlag;

	@Value("${push.zb.code.date:2024-04-01 00:00:00}")
	private String pushZbCodeDate;

	@Deprecated
	@Value("${order.new.business.flag:false}")
	private Boolean orderNewBusinessFlag;

	@Value("${order.auto.check.delayTime:900}")
	private Integer autoCheckDelayTime;

	@Value("#{'${check.order.subStatusList:21,24,26,28}'.split(',')}")
	private List<Integer> checkOrderSubStatusList;

	/**
	 * 判断是否启用供应链新业务
	 *
	 * @author liuqiuyi
	 * @date 2023/11/11 15:27
	 */
	public boolean checkUseNewBusiness() {
		return orderNewBusinessFlag;
	}
}
