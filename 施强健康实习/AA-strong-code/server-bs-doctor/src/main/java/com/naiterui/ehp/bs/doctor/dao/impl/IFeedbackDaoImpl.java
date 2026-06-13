package com.naiterui.ehp.bs.doctor.dao.impl;


import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bp.domain.Feedback;
import com.naiterui.ehp.bs.doctor.dao.IFeedbackDao;
import org.springframework.stereotype.Repository;

@Repository
public class IFeedbackDaoImpl extends DefaultBaseDaoImpl<Feedback, Long> implements IFeedbackDao {
}
