package com.drstrong.health.order.remote.outer.plus;

import com.drstrong.health.product.remote.api.store.DeliveryRemoteApi;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @author liuqiuyi
 * @date 2022/8/12 15:55
 */
@Slf4j
@Service
public class DeliveryRemotePlusService {

	@Resource
	DeliveryRemoteApi deliveryRemoteApi;

	/**
	 * 根据地区 id 和店铺 id,获取店铺的配送优先级
	 *
	 * @author liuqiuyi
	 * @date 2022/8/12 16:00
	 */
	public List<Long> getStoreSupplierIds(Long storeId, Long areaId) {
		if (Objects.isNull(storeId) || Objects.isNull(areaId)) {
			return Lists.newArrayList();
		}
		try {
			log.info("invoke deliveryRemoteApi.getDeliveryInfoByArea() param:{},{}", storeId, areaId);
			return deliveryRemoteApi.getDeliveryInfoByArea(storeId, areaId);
		} catch (Exception e) {
			log.error("invoke deliveryRemoteApi.getDeliveryInfoByArea() an error occurred!", e);
		}
		return Lists.newArrayList();
	}
}
