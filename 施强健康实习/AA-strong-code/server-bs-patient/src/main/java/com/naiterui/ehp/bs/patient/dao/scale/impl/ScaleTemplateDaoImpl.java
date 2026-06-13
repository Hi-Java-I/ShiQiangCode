package com.naiterui.ehp.bs.patient.dao.scale.impl;

import java.util.HashMap;

import java.util.List;
import java.util.Map;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.scale.ScaleTemplate;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.scale.IScaleTemplateDao;

/**
 * @author mudou
 * @since 2.8.0
 */
@Repository
public class ScaleTemplateDaoImpl extends DefaultBaseDaoImpl<ScaleTemplate,Long> implements IScaleTemplateDao {

    @Override
    public ScaleTemplate getByType(int templateType) {

        String hql = "FROM ScaleTemplate WHERE type = ? ";
        List<ScaleTemplate> resultList = super.find(hql, new Object[] { templateType });
        if (CollectionUtils.isNotEmpty(resultList)) {
            return resultList.get(0);
        }
        return null;
    }

    /**
     * 获取所有量表模板
     */
    @Override
    public Map<Long, ScaleTemplate> getTemplateMap() {

        Map<Long, ScaleTemplate> resultMap = new HashMap<>();
        String hql = "FROM ScaleTemplate ";
        List<ScaleTemplate> resultList = super.find(hql, new Object[] {});
        if (CollectionUtils.isNotEmpty(resultList)) {
            for (ScaleTemplate template : resultList) {
                resultMap.put(template.getId(), template);
            }
        }
        return resultMap;
    }

    /**
     * 获取所有类型量表模板
     */
    @Override
    public Map<Integer, ScaleTemplate> getAllTypeTemplateMap() {

        Map<Integer, ScaleTemplate> resultMap = new HashMap<>();
        String hql = "FROM ScaleTemplate GROUP BY type";
        List<ScaleTemplate> resultList = super.find(hql, new Object[] {});
        if (CollectionUtils.isNotEmpty(resultList)) {
            for (ScaleTemplate template : resultList) {
                resultMap.put(template.getType(), template);
            }
        }
        return resultMap;
    }
}
