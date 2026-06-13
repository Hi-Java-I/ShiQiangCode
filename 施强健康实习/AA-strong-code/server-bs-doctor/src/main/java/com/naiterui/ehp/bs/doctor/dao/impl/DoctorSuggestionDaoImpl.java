package com.naiterui.ehp.bs.doctor.dao.impl;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DoctorSuggestion;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IDoctorSuggestionDao;

@Repository
public class DoctorSuggestionDaoImpl extends DefaultBaseDaoImpl<DoctorSuggestion, Long> implements IDoctorSuggestionDao {

}
