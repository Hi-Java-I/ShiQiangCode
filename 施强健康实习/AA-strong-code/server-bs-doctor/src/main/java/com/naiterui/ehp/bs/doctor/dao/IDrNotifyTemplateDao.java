package com.naiterui.ehp.bs.doctor.dao;

import java.util.List;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.doctor.domain.DrNotifyTemplate;

/**
 * @author erchou
 * @date 2018/11/15 16:45
 * @since 1.0.0
 */
public interface IDrNotifyTemplateDao extends IEntityDao<DrNotifyTemplate, Long> {

    /**
     * 通过消息类型获取跳转模板
     *
     * @param notifyType 消息分类
     *
     * @return
     */
    List<DrNotifyTemplate> getByNotifyType(Integer notifyType);
}
