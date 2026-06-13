package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DoctorRelation;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IDoctorRelationDao;
@Repository
public class DoctorRelationDaoImpl extends DefaultBaseDaoImpl<DoctorRelation, Long> implements IDoctorRelationDao {

	@Override
	public DoctorRelation getLogByDoctorId(Long doctorId) {

		List<DoctorRelation> docRelationList = super.find("from DoctorRelation where doctorId=?", doctorId);
		if( null != docRelationList && !docRelationList.isEmpty()){
			return docRelationList.get(0);
		}
		return null;
	}

}
