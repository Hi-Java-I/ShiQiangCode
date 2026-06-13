package com.naiterui.ehp.bs.doctor.dao.impl;


import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.BusinessArea;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IBusinessAreaDao;
@Repository
public class BusinessAreaDaoImpl extends DefaultBaseDaoImpl<BusinessArea, Long> implements IBusinessAreaDao {

	@Override
	public BusinessArea getBusiAreaInfo(Long businessId, Long areaId) {
		List<BusinessArea> docRelationList = super.find("from BusinessArea where businessId=? and areaId=?", businessId, areaId);
		if( null != docRelationList && !docRelationList.isEmpty()){
			return docRelationList.get(0);
		}
		return null;
	}

}
