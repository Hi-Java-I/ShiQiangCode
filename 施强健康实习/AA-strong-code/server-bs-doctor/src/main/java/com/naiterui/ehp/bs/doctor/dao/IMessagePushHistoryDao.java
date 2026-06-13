package com.naiterui.ehp.bs.doctor.dao;

import java.util.Date;

import com.naiterui.ehp.bp.domain.MessagePushHistory;
import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.common.repository.page.Page;

/**
 * 查看推送历史消息
 * @Description 概述

 * @version 2015年7月17日 下午6:54:06 by chenlin
 */
public interface IMessagePushHistoryDao extends IEntityDao<MessagePushHistory, Long> {

    Page<MessagePushHistory> findPagePaList(Long doctorId, int pageNo, int pageSize, Date date,Integer type);

    /**
     * 查询最近一条系统通知
     * IMessagePushHistoryDao.getLateMessage()
     * @Author lichaopi
     * @Date 2018年7月26日
     * @since 1.0.0
     * @param doctorId
     * @return
     */
    MessagePushHistory getLateMessage(Long doctorId,Integer type);

}
