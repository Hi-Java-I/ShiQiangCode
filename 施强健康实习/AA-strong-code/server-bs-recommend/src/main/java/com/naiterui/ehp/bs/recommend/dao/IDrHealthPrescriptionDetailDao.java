package com.naiterui.ehp.bs.recommend.dao;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.recommend.bean.DrHealthPrescriptionDetail;

public interface IDrHealthPrescriptionDetailDao extends IEntityDao<DrHealthPrescriptionDetail, Long> {

	List<DrHealthPrescriptionDetail> findByPrescriptionId(Long prescriptionId);

	List<DrHealthPrescriptionDetail> getHealthPrescriptionDetailList(Set<Long> healthIds);

	Map<Long, List<DrHealthPrescriptionDetail>> getHealthDetails(Set<Long> healthIds);

}
