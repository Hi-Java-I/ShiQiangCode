package com.naiterui.ehp.bs.doctor.dao;

import java.util.List;

import com.naiterui.ehp.bp.domain.MessageTemplate;
import com.naiterui.common.repository.hibernate.IEntityDao;

/**
  * 查看推送消息模板
  * @Description 概述

  * @version 2015年7月17日 下午6:54:06 by chenlin
 */
public interface IMessageTemplateDao extends IEntityDao<MessageTemplate, Long> {
    
    List<MessageTemplate> findAllTemplate();

}
