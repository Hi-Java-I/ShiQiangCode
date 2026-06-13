package com.naiterui.ehp.bs.recommend.dao.impl;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.recommend.bean.MessagePushHistory;
import com.naiterui.ehp.bs.recommend.dao.IMessagePushHistoryDao;
import org.springframework.stereotype.Repository;

/**
 * @author huangpeng
 * @description IMessagePushHistoryDaoImpl
 * @since 2024/5/7
 */
@Repository
public class IMessagePushHistoryDaoImpl extends DefaultBaseDaoImpl<MessagePushHistory, Long> implements IMessagePushHistoryDao {

}
