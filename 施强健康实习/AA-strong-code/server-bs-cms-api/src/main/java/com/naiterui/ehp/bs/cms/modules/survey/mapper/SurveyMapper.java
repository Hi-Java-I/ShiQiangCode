package com.naiterui.ehp.bs.cms.modules.survey.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.oms.vo.OrderVO;
import com.naiterui.ehp.bs.cms.modules.survey.entity.Survey;
import com.naiterui.ehp.bs.cms.modules.survey.vo.SurveyVO;
import org.springframework.transaction.annotation.Transactional;

/**
 * <pre>
 *
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/24 下午2:50
 * @since 1.0.0
 */
@DS(DsName.EHP)
public interface SurveyMapper extends BaseMapper<Survey> {

    Long insertSurvey(@Param("survey") Survey survey);

    @Transactional(readOnly = true)
    Page<SurveyVO> getPage(@Param("page") IPage<OrderVO> page, @Param("ew") Wrapper<SurveyVO> entityWrapper);

    void updateSurvey(@Param("survey") Survey survey);

    @Transactional(readOnly = true)
    Survey findById(@Param("id") Long id);

    @Transactional(readOnly = true)
    Survey findByNameAndNotId(@Param("name") String name, @Param("id") Long id);

    @Transactional(readOnly = true)
    List<Survey> findByName(@Param("name") String name);
}
