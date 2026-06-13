package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.NoticeLabel;
import com.naiterui.common.repository.hibernate.CompatibleBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.INoticeLabelDao;

@Repository
public class NoticeLabelDaoImpl extends CompatibleBaseDaoImpl<NoticeLabel, Long> implements INoticeLabelDao {

    @Override
    public List<Long> getLabelIds(Long noticeId) {
        String hql = " SELECT labelId FROM NoticeLabel WHERE noticeId=? ";
        List<Long> list = super.findForAny(hql, new Object[]{noticeId});
        return list;
    }
}
