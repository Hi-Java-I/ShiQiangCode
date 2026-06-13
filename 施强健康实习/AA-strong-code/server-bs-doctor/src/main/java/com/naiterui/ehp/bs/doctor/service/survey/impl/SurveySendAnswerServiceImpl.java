package com.naiterui.ehp.bs.doctor.service.survey.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bs.doctor.domain.SurveySendAnswer;
import com.naiterui.ehp.bs.doctor.mapper.SurveySendAnswerMapper;
import com.naiterui.ehp.bs.doctor.service.survey.ISurveySendAnswerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author zws
 * 量表答案
 */
@Service
@Slf4j
public class SurveySendAnswerServiceImpl extends ServiceImpl<SurveySendAnswerMapper, SurveySendAnswer> implements ISurveySendAnswerService {
    @Override
    public Map<Long, List<SurveySendAnswer>> getSurveyMapBySurveySendIdList(List<Long> surveySendIdList) {
        if (CollUtil.isEmpty(surveySendIdList)) {
            log.info("量表发送记录id集合为空");
            return new HashMap<>();
        }
        LambdaQueryWrapper<SurveySendAnswer> surveySendAnswerWrapper = Wrappers.<SurveySendAnswer>lambdaQuery()
                .in(SurveySendAnswer::getSurveySendId, surveySendIdList)
                .orderByAsc(SurveySendAnswer::getAnswerOrder);
        List<SurveySendAnswer> surveySendAnswerList = this.list(surveySendAnswerWrapper);
        log.info("surveySendAnswerList:{}", surveySendAnswerList);
        Map<Long, List<SurveySendAnswer>> listMap = surveySendAnswerList.stream()
                .collect(Collectors.groupingBy(SurveySendAnswer::getSurveySendId));
        log.info("患者量表答案:{}", listMap);
        return listMap;
    }
}
