package com.naiterui.ehp.bs.patient.dao.impl;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrConsultReport;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IDrConsultReportDao;

@Repository
public class DrConsultReportDaoImpl extends DefaultBaseDaoImpl<DrConsultReport,Long> implements IDrConsultReportDao {

}