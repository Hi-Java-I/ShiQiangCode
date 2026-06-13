package com.drstrong.health.order.remote.outer.plus;

import com.drstrong.health.product.model.enums.StoreTypeEnum;
import com.drstrong.health.product.model.request.store.AgencyStoreVO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.chinese.ChineseRemoteApi;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import static java.util.stream.Collectors.toMap;

/**
 * @author liuqiuyi
 * @date 2022/8/10 16:18
 */
@Service
@Slf4j
public class ProductChinesePlusService {
	@Resource
	ChineseRemoteApi chineseRemoteApi;

	/**
	 * 根据店铺 id 获取互联网医院 id
	 *
	 * @author liuqiuyi
	 * @date 2022/8/10 16:54
	 */
	public Long getAgencyIdByStoreId(Long storeId) {
		List<AgencyStoreVO> agencyStoreVOList = listAgencyByStoreIds(Sets.newHashSet(storeId));
		return agencyStoreVOList.stream()
				.filter(agencyStoreVO -> Objects.equals(agencyStoreVO.getStoreId(), storeId) && Objects.equals(agencyStoreVO.getStoreType(), StoreTypeEnum.INT_HOSPITAL.getCode()))
				.map(AgencyStoreVO::getAgencyId)
				.findFirst().orElse(null);
	}

	/**
	 * 根据店铺 id 获取互联网医院 id
	 *
	 * @author liuqiuyi
	 * @date 2022/8/10 16:52
	 */
	public List<AgencyStoreVO> listAgencyByStoreIds(Set<Long> storeIds) {
		if (CollectionUtils.isEmpty(storeIds)) {
			return Lists.newArrayList();
		}
		try {
			log.info("invoke chineseRemoteApi.listAgencyByStoreIds() param:{}", storeIds);
			ResultVO<List<AgencyStoreVO>> resultVO = chineseRemoteApi.listAgencyByStoreIds(storeIds);
			if (Objects.isNull(resultVO) || !resultVO.isSuccess()) {
				log.info("invoke chineseRemoteApi.listAgencyByStoreIds() result is error! result:{}", resultVO);
				return Lists.newArrayList();
			}
			return resultVO.getData();
		} catch (Exception e) {
			log.error("invoke chineseRemoteApi.listAgencyByStoreIds() an error occurred!", e);
		}
		return Lists.newArrayList();
	}

	/**
	 * 根据互联网医院 id 获取店铺信息
	 *
	 * @author liuqiuyi
	 * @date 2022/8/10 17:25
	 */
	public Map<Long, AgencyStoreVO> getStoreToMap(Set<Long> agencyIds) {
		List<AgencyStoreVO> agencyStoreVOList = listStoreByAgencyIds(agencyIds);
		return agencyStoreVOList.stream().collect(toMap(AgencyStoreVO::getAgencyId, dto -> dto, (v1, v2) -> v1));
	}

	/**
	 * 根据互联网医院 id 获取店铺信息
	 *
	 * @author liuqiuyi
	 * @date 2022/8/10 17:25
	 */
	public AgencyStoreVO getStoreByAgencyId(Long agencyId) {
		if (Objects.isNull(agencyId)) {
			return null;
		}
		List<AgencyStoreVO> agencyStoreVOList = listStoreByAgencyIds(Sets.newHashSet(agencyId));
		return CollectionUtils.isEmpty(agencyStoreVOList) ? null : agencyStoreVOList.get(0);
	}

	/**
	 * 根据互联网医院 id 获取店铺 id
	 *
	 * @author liuqiuyi
	 * @date 2022/8/10 16:52
	 */
	public List<AgencyStoreVO> listStoreByAgencyIds(Set<Long> agencyIds) {
		if (CollectionUtils.isEmpty(agencyIds)) {
			return Lists.newArrayList();
		}
		try {
			log.info("invoke chineseRemoteApi.listStoreByAgencyIds() param:{}", agencyIds);
			ResultVO<List<AgencyStoreVO>> resultVO = chineseRemoteApi.listStoreByAgencyIds(agencyIds);
			if (Objects.isNull(resultVO) || !resultVO.isSuccess()) {
				log.info("invoke chineseRemoteApi.listStoreByAgencyIds() result is error! result:{}", resultVO);
				return Lists.newArrayList();
			}
			return resultVO.getData();
		} catch (Exception e) {
			log.error("invoke chineseRemoteApi.listStoreByAgencyIds() an error occurred!", e);
		}
		return Lists.newArrayList();
	}
}
