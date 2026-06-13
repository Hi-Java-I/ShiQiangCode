package com.naiterui.ehp.bs.doctor.service.survey.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.YesNoEnum;
import com.naiterui.ehp.bs.doctor.domain.DrSurveyDoctor;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bs.doctor.mapper.DrSurveyDoctorMapper;
import com.naiterui.ehp.bs.doctor.service.survey.IDrSurveyDoctorService;
import com.drstrong.health.common.vo.doctor.DoctorSurveyVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 问卷关联医生表 服务实现类
 * </p>
 *
 * @author liping
 * @since 2023-07-21
 */
@Service
public class DrSurveyDoctorServiceImpl extends ServiceImpl<DrSurveyDoctorMapper, DrSurveyDoctor> implements IDrSurveyDoctorService {

    @Autowired
    private DrSurveyDoctorMapper drSurveyDoctorMapper;

    @Override
    public Boolean checkDoctorSurveyByDoctorId(Long doctorId) {
        Ensure.that(doctorId).isNotNull().orThrowBusinessException("医生id不能为空");
        LambdaQueryWrapper<DrSurveyDoctor> queryWrapper = new LambdaQueryWrapper<DrSurveyDoctor>()
                .eq(DrSurveyDoctor::getDoctorId, doctorId)
                .eq(DrSurveyDoctor::getDeleteFlag, YesNoEnum.NO.getValue());
        return drSurveyDoctorMapper.selectCount(queryWrapper) > 0;
    }

    @Override
    public List<DoctorSurveyVO> getDoctorSurveyListByDoctorId(Long doctorId,Integer defaultType,Integer defaultValue,Integer onlyFirstCure) {
        Ensure.that(doctorId).isNotNull().orThrowBusinessException("医生id不能为空");
        LambdaQueryWrapper<DrSurveyDoctor> queryWrapper = new LambdaQueryWrapper<DrSurveyDoctor>()
                .eq(DrSurveyDoctor::getDoctorId, doctorId)
                .eq(Objects.nonNull(defaultValue),DrSurveyDoctor::getDefaultValue,defaultValue)
                .eq(Objects.nonNull(onlyFirstCure),DrSurveyDoctor::getOnlyFirstCure,onlyFirstCure)
                .eq(DrSurveyDoctor::getDefaultType,defaultType)
                .eq(DrSurveyDoctor::getDeleteFlag, YesNoEnum.NO.getValue());
        List<DrSurveyDoctor> list = drSurveyDoctorMapper.selectList(queryWrapper);
        List<DoctorSurveyVO> voList = new ArrayList<>();
        if (CollUtil.isNotEmpty(list)) {
            Map<String, List<DrSurveyDoctor>> map = list.stream().collect(Collectors.groupingBy(DrSurveyDoctor::getIllnessName));
            map.keySet().forEach(illnessName -> {
                List<DrSurveyDoctor> drSurveyDoctorList = map.get(illnessName);
                List<Long> surveyIdList = drSurveyDoctorList.stream().map(DrSurveyDoctor::getSurveyId).collect(Collectors.toList());
                DoctorSurveyVO vo = new DoctorSurveyVO();
                vo.setIllnessName(illnessName);
                vo.setSurveyIdList(surveyIdList);
                voList.add(vo);
            });
        }
        return voList;
    }

}
