package com.naiterui.ehp.bs.doctor.dao.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.google.common.collect.Maps;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.ISurveyDepartmentDao;
import com.naiterui.ehp.bs.doctor.domain.SurveyDepartment;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <pre>
 *
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/30 下午12:02
 * @since 1.0.0
 */
@Repository
public class SurveyDepartmentDaoImpl extends DefaultBaseDaoImpl<SurveyDepartment, Long> implements ISurveyDepartmentDao {

    /**
     * 根据量表ID查询关联科室IDList
     */
    @Override
    public Map<Long, List<Integer>> findSurveyDepartmentMap(List<Long> surveyIdList) {
        if (CollectionUtil.isEmpty(surveyIdList)) {
            return Maps.newHashMap();
        }

        String idStr = StringUtil.convertCollection(surveyIdList);

        String hql = "SELECT sd FROM SurveyDepartment sd WHERE sd.surveyId IN (" + idStr + ") ORDER BY sd.surveyId";

        List<SurveyDepartment> results = super.find(hql);

        Map<Long, List<Integer>> resultMap = new HashMap<>();

        for (SurveyDepartment surveyDepartment : results) {
            Long surveyId = surveyDepartment.getSurveyId();
            Integer departmentId = surveyDepartment.getDepartmentId();

            resultMap.computeIfAbsent(surveyId, k -> new ArrayList<>()).add(departmentId);
        }
        return resultMap;
    }

    @Override
    public List<Integer> findAllSurveyDepartmentIds() {
        String hql = "SELECT sd FROM SurveyDepartment sd ORDER BY sd.departmentId";
        List<SurveyDepartment> surveyDepartmentList = super.find(hql);
        return surveyDepartmentList.stream().map(SurveyDepartment::getDepartmentId).distinct().collect(Collectors.toList());
    }
}
