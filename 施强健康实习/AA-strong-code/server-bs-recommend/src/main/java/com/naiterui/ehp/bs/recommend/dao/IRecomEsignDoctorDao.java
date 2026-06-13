package com.naiterui.ehp.bs.recommend.dao;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.recommend.bean.RecomEsignDoctor;

import java.util.Date;
import java.util.List;

/**
 * @author guoyongxiang
 * @date 2019-07-31 10:57
 * @since 1.0.0
 */
public interface IRecomEsignDoctorDao extends IEntityDao<RecomEsignDoctor, Long> {

    /**
     * 根据医生ID获取医生签名信息
     *
     * @param doctorId
     *
     * @return
     */
    RecomEsignDoctor findByDoctorId(Long doctorId);

    /**
     * 根据日期查询备案通过的医生
     * @param startDate
     * @param endDate
     * @return
     */
    List<RecomEsignDoctor> findByStartAndEndDate(Date startDate, Date endDate);

    /**
     * 查询所有
     *
     * @param
     *
     * @return
     */
    List<RecomEsignDoctor> findDoctorUpdateVersionList();

    /**
     * 查询所有
     *
     * @param
     *
     * @return
     */
    List<RecomEsignDoctor> findDoctorUpdateVersionDoctorIdsList(List<Long> doctorIds);

}
