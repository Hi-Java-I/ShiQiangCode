package com.naiterui.ehp.bs.doctor.dao;

import java.util.List;

import com.naiterui.ehp.bp.domain.NoticeLabel;
import com.naiterui.common.repository.hibernate.IEntityDao;

/**
 * <p>Description: 公告-医生标签dao</p>
 * @author xudong

 * @date 2017年11月24日
 * @since 1.0.0
 */
public interface INoticeLabelDao extends IEntityDao<NoticeLabel, Long> {

    /**
     * 根据公告id查询医生标签
     * @Description
     * @param noticeId
     * @return
     */
    List<Long> getLabelIds(Long noticeId);
}
