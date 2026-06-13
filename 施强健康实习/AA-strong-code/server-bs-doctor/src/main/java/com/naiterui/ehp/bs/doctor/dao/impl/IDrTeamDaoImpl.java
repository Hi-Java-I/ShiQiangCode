package com.naiterui.ehp.bs.doctor.dao.impl;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bp.domain.DrTeam;
import com.naiterui.ehp.bs.doctor.dao.IDrTeamDao;
import org.springframework.stereotype.Repository;

@Repository
public class IDrTeamDaoImpl  extends DefaultBaseDaoImpl<DrTeam, Long> implements IDrTeamDao {
}
