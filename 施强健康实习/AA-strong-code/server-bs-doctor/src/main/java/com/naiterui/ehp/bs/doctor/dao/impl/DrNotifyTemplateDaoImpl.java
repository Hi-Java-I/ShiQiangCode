package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.domain.DrNotifyTemplate;
import com.naiterui.ehp.bs.doctor.dao.IDrNotifyTemplateDao;

/**
 * @author heichou
 * @date 2018/11/15 16:50
 * @since 1.0.0
 */
@Repository
public class DrNotifyTemplateDaoImpl extends DefaultBaseDaoImpl<DrNotifyTemplate, Long> implements IDrNotifyTemplateDao {
    /**
     * 通过消息类型获取跳转模板
     *
     * @param notifyType 消息分类
     *
     * @return
     */
    @Override
    public List<DrNotifyTemplate> getByNotifyType(Integer notifyType) {
        String hql = "from DrNotifyTemplate where notifyType = ?";
        return super.find(hql, notifyType);
    }
}
