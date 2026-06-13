package com.naiterui.ehp.bs.recommend.mall;

import com.drstrong.health.common.dto.prescription.MedicationDealDTO;
import com.drstrong.health.order.model.dto.OrderInfoDTO;
import com.drstrong.health.order.remote.api.order.OrderRemoteApi;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 商城订单服务远程接口封装
 *
 * @author liuqiuyi
 * @date 2022/9/2 11:54
 */
@Service
@Slf4j
public class MallOrderRemoteServicePlus {
	@Resource
	OrderRemoteApi orderRemoteApi;

	/**
	 * 根据处方 id 和处方类型,获取商城的订单信息
	 *
	 * @author liuqiuyi
	 * @date 2022/9/2 13:45
	 */
	public List<OrderInfoDTO> getOrderByPrescriptionId(Long prescriptionId, Integer prescriptionType) {
		if (Objects.isNull(prescriptionId) || Objects.isNull(prescriptionType)) {
			return Lists.newArrayList();
		}
		log.info("invoke orderRemoteApi.getOrderByPrescriptionId() param;{},{}", prescriptionId, prescriptionType);
		try {
			return orderRemoteApi.getOrderByPrescriptionId(prescriptionId, prescriptionType);
		} catch (Exception e) {
			log.error("invoke orderRemoteApi.getOrderByPrescriptionId() an error occurred!", e);
			return Lists.newArrayList();
		}
	}

	public List<MedicationDealDTO> getInitMedicationChineseOrderListByDate(String startDate, String endDate) {
		if (Objects.isNull(startDate) || Objects.isNull(endDate)) {
			return Lists.newArrayList();
		}
		log.info("invoke orderRemoteApi.getInitMedicationChineseOrderListByDate() param;{},{}", startDate, endDate);
		try {
			return orderRemoteApi.getInitMedicationChineseOrderListByDate(startDate, endDate);
		} catch (Exception e) {
			log.error("invoke orderRemoteApi.getInitMedicationChineseOrderListByDate() an error occurred!", e);
			return Lists.newArrayList();
		}
	}

}
