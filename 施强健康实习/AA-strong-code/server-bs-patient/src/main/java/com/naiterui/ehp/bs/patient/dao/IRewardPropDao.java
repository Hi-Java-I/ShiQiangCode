package com.naiterui.ehp.bs.patient.dao;

import java.util.List;

import com.naiterui.ehp.bp.domain.RewardProp;
import com.naiterui.common.repository.hibernate.IEntityDao;

/**
 * 打赏物品基础信息持久化接口
 * @Description 提供持久化服务接口
 * @see IEntityDao

 * @version 2016年6月15日 上午14:27:25 by kumu
 */
public interface IRewardPropDao extends IEntityDao<RewardProp,Long> {

    /**
     * 获取所有的打赏物品，按照价格升序返回
     * IRewardPropDao.getAllRewardProp()
     * @Author xuchong
     * @Date 2016年6月15日
     * @since 1.0.0
     * @return
     * @History 2016年6月15日 下午14:33:18 by kumu
     */
    List<RewardProp> getAllRewardProp();

    /**
     * 根据打赏物品id列表,查询打赏物品信息
     * IRewardPropDao.getRewardByIds()
     * @Author chenlin
     * @Date 2016年6月23日
     * @since 1.0.0
     * @param ids
     * @return
     */
    List<RewardProp> getRewardByIds(String ids);
}
