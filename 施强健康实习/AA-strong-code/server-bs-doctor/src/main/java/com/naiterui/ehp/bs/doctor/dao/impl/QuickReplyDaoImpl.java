package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.QuickReply;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IQuickReplyDao;

@Repository
public class QuickReplyDaoImpl extends DefaultBaseDaoImpl<QuickReply, Integer> implements IQuickReplyDao {

    @Override
    public List<QuickReply> findQuickReplyList(Long doctorId) {
        return super.find("from QuickReply where doctorId = ? order by createdAt desc", doctorId);
    }
    
    @Override
    public void saveBatch(List<String> replys,Long doctorId){
        if(replys==null||replys.size()<=0){
            return ;
        }
        for(String reply:replys){
            QuickReply replyBean = new QuickReply();
            replyBean.setDoctorId(doctorId);
            replyBean.setContent(reply);
            replyBean.setCreatedAt(new Date());
            super.save(replyBean);
        }
    }

}
