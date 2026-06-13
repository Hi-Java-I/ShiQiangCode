package com.naiterui.ehp.bs.doctor.dao.scale.impl;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.scale.ScaleRecord;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.scale.IScaleRecordDao;

/**
 * @author mudou
 * @since 2.8.0
 */
@Repository
public class ScaleRecordDaoImpl extends DefaultBaseDaoImpl<ScaleRecord, Long> implements IScaleRecordDao {

}
