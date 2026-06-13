package com.naiterui.ehp.bs.doctor.dao;

import java.util.Map;

import com.naiterui.ehp.bp.domain.NoticeTopic;
import com.naiterui.common.repository.hibernate.IEntityDao;

/**
 * 公告主题Dao

 * @since 2.3.0
 */
public interface INoticeTopicDao extends IEntityDao<NoticeTopic, Long> {

    /**
     * 获取公告主题 map
     * INoticeTopicDao.getTopicMap()

     * @Date 2016年3月29日
     * @since 2.3.0
     * @return
     */
    Map<Long, NoticeTopic> getTopicMap();

}
