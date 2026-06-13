package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.CompatibleBaseDaoImpl;
import com.naiterui.common.repository.page.Page;
import com.naiterui.ehp.bp.domain.MessagePushHistory;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bs.doctor.dao.IMessagePushHistoryDao;

/**
 * 查看推送历史消息
 *
 * @version 2015年7月17日 下午6:54:06 by chenlin
 * @Description 概述
 */
@Repository
public class MessagePushHistoryDaoImpl extends CompatibleBaseDaoImpl<MessagePushHistory, Long> implements IMessagePushHistoryDao {

    @Override
    public Page<MessagePushHistory> findPagePaList(Long doctorId, int pageNo, int pageSize, Date date, Integer type) {
        Page<MessagePushHistory> result = super.pagedQuery(
                "from MessagePushHistory where type=? and doctorId=? and createdAt<=? order by id desc",
                pageNo,
                pageSize,
                type,
                doctorId,
                date);
        if (result != null) {
            List<MessagePushHistory> messages = result.getResult();
            this.repalceSerTel(messages);
        }
        return result;
    }

    @Override
    public MessagePushHistory getLateMessage(Long doctorId, Integer type) {
        String hql = "from MessagePushHistory where type =? and doctorId=? order by id desc";
        List<MessagePushHistory> list = super.findByLimit(hql, 1, type, doctorId);
        if (list != null && !list.isEmpty()) {
            this.repalceSerTel(list);
            return list.get(0);
        }
        return null;
    }

    /**
     * 替换历史数据客服电话
     * 临时方案
     * TODO：考虑系统消息不持久化电话号码，变化的可能性比较大
     *
     * @param messages
     */
    private void repalceSerTel(List<MessagePushHistory> messages) {
        String serTel = ConfigUtil.getString("init.server.phone");
        messages.forEach(message -> {
            String content = message.getContent().replace("4009-717-717", serTel);
            message.setContent(content);
        });
    }

}
