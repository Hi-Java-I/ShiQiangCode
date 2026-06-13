package com.naiterui.ehp.bs.doctor.service.survey;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.doctor.domain.SurveySendAnswer;

import java.util.List;
import java.util.Map;

/**
 * 量表患者答案
 *
 * @author zws
 */
public interface ISurveySendAnswerService extends IService<SurveySendAnswer> {

    /**
     * 根据量表发送记录获取量表图片
     */
    Map<Long, List<SurveySendAnswer>> getSurveyMapBySurveySendIdList(List<Long> surveySendIdList);
}
