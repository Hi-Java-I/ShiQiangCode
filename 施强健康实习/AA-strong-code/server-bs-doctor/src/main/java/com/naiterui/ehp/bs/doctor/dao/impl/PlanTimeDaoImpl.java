package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.ArrayList;
import java.util.List;

import cn.hutool.core.text.CharSequenceUtil;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import org.springframework.stereotype.Service;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.dao.IPlanTimeDao;
import com.naiterui.ehp.bs.doctor.domain.PlanTime;

/**
 * <pre>
 *
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/24 下午7:56
 * @since 1.0.0
 */
@Service
public class PlanTimeDaoImpl extends DefaultBaseDaoImpl<PlanTime, Long> implements IPlanTimeDao {

    @Override
    public List<PlanTime> getByPlanId(Long planId) {
        String hql = "from PlanTime where planId = ? order by day asc";
        return super.find(hql, planId);
    }

    @Override
    public List<PlanTime> getByPlanIdList(List<Long> planId) {
        String planIdString = StringUtil.convertListToStr(planId);
        if(CharSequenceUtil.isNotBlank(planIdString)){
            String hql = "from PlanTime where planId in (" + planIdString + ") order by day asc";
            return super.find(hql);
        }
        return new ArrayList<>();
    }

}
