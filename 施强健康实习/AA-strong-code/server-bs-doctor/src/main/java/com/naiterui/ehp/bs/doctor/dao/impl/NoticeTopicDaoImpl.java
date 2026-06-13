package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.NoticeTopic;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.INoticeTopicDao;

@Repository
public class NoticeTopicDaoImpl extends DefaultBaseDaoImpl<NoticeTopic, Long> implements INoticeTopicDao {

    /*
     * 获取公告主题 map
     * INoticeTopicDao.getTopicMap()
     */
    @Override
    public Map<Long, NoticeTopic> getTopicMap() {

        Map<Long, NoticeTopic> resultMap = new HashMap<>();
        List<NoticeTopic> noticeList = super.loadAll();
        if (null != noticeList && !noticeList.isEmpty()) {
            for (NoticeTopic noticeTopic : noticeList) {
                resultMap.put(noticeTopic.getId(), noticeTopic);
            }
        }
        return resultMap;
    }

}
