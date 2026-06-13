package com.naiterui.ehp.bs.patient.dao;

import java.util.Map;

import com.naiterui.ehp.bp.domain.Reward;
import com.naiterui.common.repository.hibernate.IEntityDao;

/**
 * 打赏物品信息持久化接口
 * @Description 提供持久化服务接口
 * @see IEntityDao

 * @version 2016年6月15日 上午14:37:32 by kumu
 */
public interface IRewardDao extends IEntityDao<Reward,Long> {

    /**
     * 根据医生id查询打赏信息，并按照打赏时间倒序排序
     * IRewardDao.getRewardListByDoctorId()
     * @Author xuchong
     * @Date 2016年6月15日
     * @since 1.0.0
     * @param doctorId
     * @return
     * @History 2016年6月15日 下午14:39:35 by kumu
     */
    Map<String, Object> getRewardListByDoctorId(Long doctorId, Integer page, Integer num);

    /**
     * 根据评价id查询打赏信息
     * IRewardDao.getRewardByCommentId()
     * @Author xuchong
     * @Date 2016年6月15日
     * @since 1.0.0
     * @param commentId
     * @param consultSessionId
     * @return
     */
    Reward getRewardByCommentAndConsultSession(Long commentId, Long consultSessionId);
}
