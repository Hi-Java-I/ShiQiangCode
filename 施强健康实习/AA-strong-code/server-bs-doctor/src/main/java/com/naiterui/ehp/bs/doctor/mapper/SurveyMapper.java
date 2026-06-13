package com.naiterui.ehp.bs.doctor.mapper;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.doctor.domain.Survey;
import com.naiterui.ehp.bs.doctor.vo.survey.SurveyVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface SurveyMapper extends BaseMapper<Survey> {


    List<SurveyVO> getSurveyByDepartmentAndKeyword(Integer departmentId, String keyword);
}
