package com.naiterui.ehp.bs.doctor.service.impl;

import com.naiterui.ehp.bp.domain.QuickReply;
import com.naiterui.ehp.bs.doctor.dao.IQuickReplyDao;
import com.naiterui.ehp.bs.doctor.service.IQuickReplyService;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class QuickReplyServiceImpl implements IQuickReplyService{
    
    @Autowired
    private IQuickReplyDao quickReplyDao;

    @Override
    public List<QuickReply> findQuickReplyByDoctorId(Long doctorId) {
        return quickReplyDao.findQuickReplyList(doctorId);
    }

    @Override
    public void saveQuickReply(Long doctorId, String content) {
        QuickReply quickReply = new QuickReply();
        quickReply.setDoctorId(doctorId);
        quickReply.setContent(content);
        quickReply.setCreatedAt(new Date());

        quickReplyDao.save(quickReply);
     
    }



    @Override
    public void deleteQuickReplyByIds(String ids) {
        
        if(ids!=null){
            String[] idArr = ids.split(",");
            for(String id:idArr){
                if(NumberUtils.isNumber(id)){
                    quickReplyDao.removeById(Integer.valueOf(id));
                }
            }
        }
       
    }

}
