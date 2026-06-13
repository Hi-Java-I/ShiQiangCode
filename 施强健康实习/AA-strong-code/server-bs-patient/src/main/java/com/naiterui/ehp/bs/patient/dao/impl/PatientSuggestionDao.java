package com.naiterui.ehp.bs.patient.dao.impl;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.PatientSuggestion;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IPatientSuggestionDao;

/**
 * 患者意见持久化实现
 * @see DefaultBaseDaoImpl、IPatientSuggestionDao

 * @version 2015年6月25日 下午11:12:48 by Amber
 */
@Repository
public class PatientSuggestionDao extends DefaultBaseDaoImpl<PatientSuggestion,Long> implements IPatientSuggestionDao {

}
