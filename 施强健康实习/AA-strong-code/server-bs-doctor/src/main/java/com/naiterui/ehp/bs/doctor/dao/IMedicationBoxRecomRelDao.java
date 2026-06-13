package com.naiterui.ehp.bs.doctor.dao;

import java.util.List;
import java.util.Set;

import com.naiterui.ehp.bp.domain.MedicationBoxRecomRel;
import com.naiterui.common.repository.hibernate.IEntityDao;

public interface IMedicationBoxRecomRelDao extends IEntityDao<MedicationBoxRecomRel, Long> {

    /**
     * 根据推荐药品id获取列表
     * @param doctorId
     * @param recomPid
     * @return
     * @History 2016年10月25日 下午4:55:13 by wangchuan
     */
    List<MedicationBoxRecomRel> getBoxRecomRelByRecomId(Long doctorId, Long recomPid);

    /**
     * 根据医生id查询其所有的推荐药
     * @param doctorId
     * @return
     * @History 2016年10月25日 下午3:59:18 by wangchuan
     */
    List<MedicationBoxRecomRel> getBoxRecomByDrId(Long doctorId);

    /**
     * 根据商品id列表，删除'目标-高毛'关系存储
     * @Description
     * @param doctorId 医生id
     * @param pids 高毛药id列表
     * @Throws 异常信息
     * @History 2017年5月10日 by wangchuan
     */
    void deleteByPIds(Long doctorId, Set<Long> pids);

    /**
     * 根据常用药id,查询对应的高毛药
     * IMedicationBoxRecomRelDao.getRecomListByPids()
     * @Author lichaopi
     * @Date 2017年12月20日
     * @since 1.0.0
     * @param doctorId
     * @param pidList
     * @return
     */
    List<MedicationBoxRecomRel> getRecomListByPids(Long doctorId, List<Long> pidList);

    /**
     * 根据id列表删除数据
     * IMedicationBoxRecomRelDao.deleteByIds()
     * @Author lichaopi
     * @Date 2017年12月20日
     * @since 1.0.0
     * @param ids
     */
    void deleteByIds(Set<Long> ids);
}
