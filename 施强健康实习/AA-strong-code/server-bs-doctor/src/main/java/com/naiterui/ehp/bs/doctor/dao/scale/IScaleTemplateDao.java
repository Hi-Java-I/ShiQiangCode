package com.naiterui.ehp.bs.doctor.dao.scale;

import com.naiterui.ehp.bp.domain.scale.ScaleTemplate;
import com.naiterui.common.repository.hibernate.IEntityDao;

/**
 * 量表模板Dao
 * @author mudou
 * @since 2.8.0
 */
public interface IScaleTemplateDao extends IEntityDao<ScaleTemplate, Long> {

    /**
     * 根据类型获取量表模板
     * IScaleTemplateDao.getByType()
     * @Author mudou
     * @Date 2017年6月20日
     * @since 2.8.0
     * @param templateTypeMouthtest
     * @return
     */
    ScaleTemplate getByType(int templateType);

}
