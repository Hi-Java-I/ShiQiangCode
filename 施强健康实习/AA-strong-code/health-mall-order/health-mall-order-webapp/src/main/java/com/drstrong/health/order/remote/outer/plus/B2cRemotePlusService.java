package com.drstrong.health.order.remote.outer.plus;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.bd.BdShippingInfoParamVO;
import com.drstrong.health.order.remote.outer.B2cRemoteService;
import com.drstrong.health.user.vo.ShippingInfoVO;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.bo.b2c.ShippingInfoBO;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * b2c 远程接口调用处理类
 *
 * @author liuqiuyi
 * @date 2021/12/29 10:31
 */
@Service
@Slf4j
public class B2cRemotePlusService {

	@Resource
	B2cRemoteService b2cRemoteService;

	/**
	 * b2c获取token
	 *
	 * @author qiaojie
	 * @return token
	 */
	public String getAppToken(Integer agencyId){
		if (Objects.isNull(agencyId)) {
			return StringUtils.EMPTY;
		}
		log.info("invoke b2cRemoteService.getAppToken() param:{}", agencyId);
		Result<String> result;
		try {
			result = b2cRemoteService.getAppToken(agencyId);
		} catch (Exception e){
			log.error("invoke b2cRemoteService.getAppToken() an error occurred!", e);
			throw new BusinessException("系统异常");
		}
		if (Objects.isNull(result) || !result.isSuccess()) {
			log.error("invoke b2cRemoteService.getAppToken() result is error! result:{}", result);
			throw new BusinessException(result.getMsg());
		}
		return result.getData();
	}

	public List<ShippingInfoBO> getMyAddressOrderByChangeAt(Long ucPatientId) {
		if (ObjectUtil.isEmpty(ucPatientId)) {
			return Lists.newArrayList();
		}
		try {
			log.info("invoke B2cRemotePlusService.getMyAddress() param:{}", ucPatientId);
			Result<List<ShippingInfoBO>> result = b2cRemoteService.getMyAddressOrderByChangeAt(ucPatientId);
			if (ObjectUtil.isNotNull(result) && result.isSuccess() && CollectionUtil.isNotEmpty(result.getData())) {
				return result.getData();
			}
			return Lists.newArrayList();
		} catch (Exception e) {
			log.error("invoke B2cRemotePlusService.getMyAddress() an exception occurred !!!", e);
			return Lists.newArrayList();
		}
	}

	public ShippingInfoBO getAddressFromBD(Long ucPatientId) {
		log.info("invoke B2cRemotePlusService.getAddressFromBD() param:{}", ucPatientId);
		if (ObjectUtil.isEmpty(ucPatientId)) {
			return null;
		}
		try {
			Result<ShippingInfoBO> result = b2cRemoteService.getAddressFromBD(ucPatientId);
			if (ObjectUtil.isNotNull(result) && result.isSuccess()) {
				return result.getData();
			}
			return null;
		} catch (Exception e) {
			log.error("invoke B2cRemotePlusService.getAddressFromBD() an exception occurred !!!", e);
			return null;
		}
	}

	public ShippingInfoVO saveShippingInfo(BdShippingInfoParamVO newAddress) {
		log.info("invoke B2cRemotePlus.saveShippingInfo newAddress:{}", JSONObject.toJSONString(newAddress));
		try {
			ResponseVO<ShippingInfoVO> result = b2cRemoteService.saveShippingInfo(newAddress);
			return Optional.ofNullable(result).map(ResponseVO::getData).map(d->d.get(0)).orElse(null);
		} catch (Exception e) {
			log.error("invoke B2cRemotePlus.saveShippingInfo an exception occurred !!!", e);
			return null;
		}
	}

	public Map<Long, List<ShippingInfoVO>> getPatientAddressMap(List<Long> ucPatientIdList) {
		if (CollectionUtil.isEmpty(ucPatientIdList)) {
			return Maps.newHashMap();
		}
		try {
			log.info("invoke B2cRemotePlus.getPatientAddressMap() param:{}", ucPatientIdList);
			Result<Map<Long, List<ShippingInfoVO>>> result = b2cRemoteService.getPatientAddressMap(ucPatientIdList);
			log.info("invoke B2cRemotePlus.getPatientAddressMap() result:{}", result);
			if (ObjectUtil.isNotNull(result) && result.isSuccess() && CollectionUtil.isNotEmpty(result.getData())) {
				return result.getData();
			}
			return Maps.newHashMap();
		} catch (Exception e) {
			log.error("invoke B2cRemotePlus.getPatientAddressMap() an exception occurred !!!", e);
			return Maps.newHashMap();
		}
	}

	/**
	 * 获取合作医院收货地址
	 *
	 * @param ucPatientId 缓存ucId
	 * @param hospitalId  医院id
	 * @param type        医院ID类型  1-合作医院id 2-实体医院id（dr_hospital表的id）
	 * @return
	 */
	public ShippingInfoBO getHospitalAddress(Long ucPatientId, Long hospitalId, Integer type) {
		if (Objects.isNull(ucPatientId) || Objects.isNull(hospitalId) || Objects.isNull(type)) {
			return null;
		}
		try {
			log.info("invoke B2cRemotePlus.getHospitalAddress() ucPatientId:{},hospitalId:{},type:{}", ucPatientId, hospitalId, type);
			Result<ShippingInfoBO> result = b2cRemoteService.getHospitalAddress(ucPatientId, hospitalId, type);
			log.info("invoke B2cRemotePlus.getHospitalAddress() result:{}", result);
			if (ObjectUtil.isNotNull(result) && result.isSuccess()) {
				return result.getData();
			}
			return null;
		} catch (Exception e) {
			log.error("invoke B2cRemotePlus.getHospitalAddress() an exception occurred !!!", e);
			return null;
		}
	}

}
