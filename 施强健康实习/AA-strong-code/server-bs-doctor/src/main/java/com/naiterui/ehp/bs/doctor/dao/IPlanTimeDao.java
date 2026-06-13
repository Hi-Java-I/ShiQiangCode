package com.naiterui.ehp.bs.doctor.dao;

import java.util.List;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.doctor.domain.PlanTime;

/**
 * <pre>
 * 随访计划DAO
 * </pre>
 *
 * @author fangguanhong
 * @date 2020/6/24 下午7:22
 * @since 1.0.0
 */
public interface IPlanTimeDao extends IEntityDao<PlanTime, Long> {
	
    List<PlanTime> getByPlanId(Long planId);

    List<PlanTime> getByPlanIdList(List<Long> planId);

}
