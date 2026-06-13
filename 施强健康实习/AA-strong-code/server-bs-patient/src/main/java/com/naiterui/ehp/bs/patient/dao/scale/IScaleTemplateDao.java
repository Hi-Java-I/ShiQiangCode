package com.naiterui.ehp.bs.patient.dao.scale;

import java.util.Map;

import com.naiterui.ehp.bp.domain.scale.ScaleTemplate;
import com.naiterui.common.repository.hibernate.IEntityDao;

/**
 * 量表模板Dao
 * @author mudou
 * @since 2.8.0
 */
public interface IScaleTemplateDao extends IEntityDao<ScaleTemplate,Long> {

    /**
     * 根据类型获取量表模板
     * IScaleTemplateDao.getByType()
     * @param templateType 量表类型
     * @since 2.8.0
     * @return
     */
    ScaleTemplate getByType(int templateType);

    /**
     * 获取所有量表模板
     * @return
     */
    Map<Long, ScaleTemplate> getTemplateMap();

    /**
     * 获取所有类型量表模板
     * @return
     */
    Map<Integer, ScaleTemplate> getAllTypeTemplateMap();
}
