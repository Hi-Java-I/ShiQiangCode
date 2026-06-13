package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.MessageTemplate;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IMessageTemplateDao;

/**
  * 查看推送历史消息
  * @Description 概述

  * @version 2015年7月17日 下午6:54:06 by chenlin
 */
@Repository
public class MessageTemplateDaoImpl extends DefaultBaseDaoImpl<MessageTemplate, Long> implements IMessageTemplateDao {

    @Override
    public List<MessageTemplate> findAllTemplate() {
        return super.loadAll();
    }
    
}
