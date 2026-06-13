package com.naiterui.ehp.bs.doctor.dao.impl;

import com.naiterui.ehp.bp.domain.AuditLogs;
import com.naiterui.ehp.bs.doctor.dao.IAuditLogDao;
import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;

@Repository
public class AuditLogDaoImpl extends DefaultBaseDaoImpl<AuditLogs, Long> implements IAuditLogDao {

}
