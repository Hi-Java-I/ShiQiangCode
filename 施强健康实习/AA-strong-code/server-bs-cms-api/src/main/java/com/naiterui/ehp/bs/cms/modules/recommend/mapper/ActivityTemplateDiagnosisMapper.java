package com.naiterui.ehp.bs.cms.modules.recommend.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bp.domain.activity.ActivityTemplateDiagnosis;
import com.naiterui.ehp.bs.cms.common.constants.DsName;

/**
 * @author huangpeng
 * @description ActivityTemplateDiagnosisMapper
 * @since 2024/8/5
 */
@DS(DsName.EHP)
public interface ActivityTemplateDiagnosisMapper extends BaseMapper<ActivityTemplateDiagnosis> {
}
