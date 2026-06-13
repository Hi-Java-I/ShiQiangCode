package com.naiterui.ehp.bs.recommend.dao.impl;

import java.util.*;

import com.google.common.collect.Lists;
import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.recommend.bean.DrHealthPrescriptionDetail;
import com.naiterui.ehp.bs.recommend.dao.IDrHealthPrescriptionDetailDao;
import org.springframework.util.CollectionUtils;

@Repository
public class DrHealthPrescriptionDetailDaoImpl extends DefaultBaseDaoImpl<DrHealthPrescriptionDetail, Long> implements IDrHealthPrescriptionDetailDao {

	@Override
	public List<DrHealthPrescriptionDetail> findByPrescriptionId(Long prescriptionId) {
		String hql = "from DrHealthPrescriptionDetail where prescriptionId = ?";
		return super.find(hql, prescriptionId);
	}

	@Override
	public List<DrHealthPrescriptionDetail> getHealthPrescriptionDetailList(Set<Long> healthIds) {
		if (CollectionUtils.isEmpty(healthIds)) {
			return Lists.newArrayList();
		}
		String healthIdStr = healthIds.toString().substring(1, healthIds.toString().length() - 1);
		return super.find("from DrHealthPrescriptionDetail where prescriptionId in (" + healthIdStr + ") ");
	}

	@Override
	public Map<Long, List<DrHealthPrescriptionDetail>> getHealthDetails(Set<Long> healthIds){
		Map<Long, List<DrHealthPrescriptionDetail>> resultMap = new LinkedHashMap<>();
		if (!CollectionUtils.isEmpty(healthIds)){
			String healthIdStr = healthIds.toString().substring(1, healthIds.toString().length() - 1);
			List<DrHealthPrescriptionDetail> healthPrescriptionDetails = super.find("from DrHealthPrescriptionDetail where prescriptionId in (" + healthIdStr + ") ");
			// 按推荐ID分组推荐商品详情
			for (DrHealthPrescriptionDetail health : healthPrescriptionDetails) {
				if (!resultMap.containsKey(health.getPrescriptionId())) {
					List<DrHealthPrescriptionDetail> healthList = new ArrayList<>();
					healthList.add(health);
					resultMap.put(health.getPrescriptionId(), healthList);
				} else {
					resultMap.get(health.getPrescriptionId()).add(health);
				}
			}
		}
		return resultMap;
	}

}
