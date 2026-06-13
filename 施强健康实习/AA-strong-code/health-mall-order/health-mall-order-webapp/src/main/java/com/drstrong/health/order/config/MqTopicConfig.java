package com.drstrong.health.order.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

/**
 * mq 配置类
 *
 * @author liuqiuyi
 * @date 2022/1/19 15:53
 */
@Data
@Configuration
public class MqTopicConfig {
	@Value("${order.30.min.no.pay.topic}")
	private String order30MinNoPayTopic;

	@Value("${order.30.min.no.pay.tag}")
	private String order30MinNoPayTag;

	@Value("${order.address.topic}")
	private String orderAddressTopic;

	@Value("${order.address.tag}")
	private String orderAddressTag;

	@Value("${order.address.consumer.group}")
	private String orderAddressConsumerGroup;

	@Value("${order.auto.cancel.consumer.group}")
	private String orderAutoCancelConsumerGroup;

	@Value("${order.auto.cancel.topic}")
	private String orderAutoCancelTopic;

	@Value("${order.auto.cancel.tag}")
	private String orderAutoCancelTag;

	@Value("${order.auto.check.consumer.group}")
	private String orderAutoCheckConsumerGroup;

	@Value("${order.auto.check.topic}")
	private String orderAutoCheckTopic;

	@Value("${order.auto.check.tag}")
	private String orderAutoCheckTag;

	@Value("${order.bd.info.topic}")
	private String orderBdInfoTopic;

	@Value("${order.bd.info.tag}")
	private String orderBdInfoTag;

	@Value("${order.invoice.topic}")
	private String orderInvoiceTopic;

	@Value("${order.invoice.tag}")
	private String orderInvoiceTag;

	@Value("${order.invoice.consumer.group}")
	private String orderInvoiceConsumerGroup;

	@Value("${order.logistics.topic}")
	private String orderLogisticsTopic;

	@Value("${order.logistics.tag}")
	private String orderLogisticsTag;

	@Value("${order.logistics.consumer.group}")
	private String orderLogisticsConsumerGroup;

	@Value("${order.operate.topic}")
	private String orderOperateTopic;

	@Value("${order.operate.tag}")
	private String orderOperateTag;

	@Value("${order.operate.consumer.group}")
	private String orderOperateConsumerGroup;

	@Value("${order.push.third.topic}")
	private String orderPushThirdTopic;

	@Value("${order.push.third.tag}")
	private String orderPushThirdTag;

	@Value("${order.push.third.consumer.group}")
	private String orderPushThirdConsumerGroup;

	@Value("${order.query.pay.topic}")
	private String orderQueryPayTopic;

	@Value("${order.query.pay.consumer.group}")
	private String orderQueryPayConsumerGroup;

	@Value("${order.query.pay.tag}")
	private String orderQueryPayTag;

	@Value("${pay.call.back.topic}")
	private String payCallBackTopic;

	@Value("${pay.call.back.group}")
	private String payCallBackGroup;

	@Value("${pay.call.back.doctor-assistant-work-order-topic}")
	private String daWorkOrderTopic;

	@Value("${pay.call.back.doctor-assistant-work-order-tag}")
	private String daWorkOrderTag;

	@Value("${pay.call.back.prescription-pay-success-topic}")
	private String prescriptionPaySuccessTopic;


	/**
	 * 处方添加购物车
	 */
	@Value("${order.prescription.add-cart-topic}")
	private String addPrescriptionCartTopic;

	@Value("${order.prescription.add-cart-group}")
	private String addPrescriptionCartTopicGroup;

	/**
	 * 处方作废相关
	 */
	@Value("${prescription.mall.invalid-topic}")
	private String invalidPrescriptionTopic;

	@Value("${prescription.mall.invalid-group}")
	private String invalidPrescriptionGroup;

	/**
	 * 库存扣减
	 */
	@Value("${order.stock.change.topic}")
	private String orderStockChangeTopic;

	@Value("${order.stock.change.group}")
	private String orderStockChangeGroup;


	/**
	 * 处方、购物车状态更新
	 */
	@Value("${order.prescription-cart.update.topic}")
	private String orderPrescriptionCartUpdateTopic;

	@Value("${order.prescription-cart.update.group}")
	private String orderPrescriptionCartUpdateGroup;

	@Value("${third-party.mapping.topic}")
	private String thirdPartyMappingTopic;

	@Value(value = "${order.work-order-event-topic}")
	private String workOrderEventTopic;

	@Value(value = "${order.prescription-buy-tag}")
	private String prescriptionBuyTag;

	@Value(value = "${order.order-status-change-tag}")
	private String orderStatusChangeTag;

	@Value(value = "${order.generate-medication-plan-topic}")
	private String generateMedicationPlanTopic;

	@Value(value = "${order.sign-for-generate-medication-plan-tag}")
	private String signForGenerateMedicationPlanTag;

	@Value(value = "${cure.consult.generate.record.topic:topId_consult_generate_record}")
	private String generateCureRecordTopic;

	@Value(value = "${cure.consult.generate.record.tag:tagId_consult_generate_record}")
	private String generateCureRecordTag;

	@Value(value = "${recommend.sign.for.check.push.msg.topic:topId_sign_for_check_push_msg}")
	private String signForCheckPushMsgTopic;

	/**
	 * 处方埋点
	 */
	@Value(value = "${recommend.rocketmq.topic.recommend-trace-topic:topId_recommend_trace}")
	private String recommendTraceTopic;

	/**
	 * 处理患者待办MQ
	 */
	@Value("${order.handle.patient.backlog.topic:topId_patient_handle_backlog}")
	private String orderHandlePatientBacklogTopic;
}
