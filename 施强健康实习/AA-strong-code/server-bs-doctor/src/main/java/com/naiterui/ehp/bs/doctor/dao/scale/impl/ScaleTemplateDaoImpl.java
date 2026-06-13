package com.naiterui.ehp.bs.doctor.dao.scale.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.scale.ScaleTemplate;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.scale.IScaleTemplateDao;

/**
 * @author mudou
 * @since 2.8.0
 */
@Repository
public class ScaleTemplateDaoImpl extends DefaultBaseDaoImpl<ScaleTemplate, Long> implements IScaleTemplateDao {

    @Override
    public ScaleTemplate getByType(int templateType) {

        String hql = "FROM ScaleTemplate WHERE type = ? ";
        List<ScaleTemplate> resultList = super.find(hql, templateType);
        if (null != resultList && resultList.size() > 0) {
            return resultList.get(0);
        }
        return null;
    }

}
