package com.naiterui.ehp.bs.doctor.mapper;


import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.doctor.domain.SurveySendAnswer;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author zws
 */
@Mapper
@TableName("dr_survey_send_answer")
public interface SurveySendAnswerMapper extends BaseMapper<SurveySendAnswer> {
}
