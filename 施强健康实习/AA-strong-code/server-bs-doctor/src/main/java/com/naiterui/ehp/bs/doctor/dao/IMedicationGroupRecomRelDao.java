package com.naiterui.ehp.bs.doctor.dao;

import java.util.List;

import com.naiterui.ehp.bp.domain.MedicationGroupRecomRel;
import com.naiterui.common.repository.hibernate.IEntityDao;

public interface IMedicationGroupRecomRelDao extends IEntityDao<MedicationGroupRecomRel, Long> {

    /**
     * 根据推荐药品id，获取目标药品与推荐药品关系
     * @param groupId 处方单分组id
     * @param replacePid 替换药品id
     * @param recomPid 推荐药品id
     * @return
     * @History 2016年10月19日16:09:03 by wangchuan
     */
    MedicationGroupRecomRel getGroupRecomRelByInfo(Long groupId, Long replacePid, Long recomPid);

    /**
     * 根据推荐药id获取推荐药列表
     * @param groupId
     * @param recomPid
     * @return
     * @History 2016年10月26日 下午3:52:02 by wangchuan
     */
    List<MedicationGroupRecomRel> getGroupRecomRelListByRecomId(Long groupId, Long recomPid);

    /**
     * 根据分组id，获取该分组下所有的推荐药
     * @param groupId
     * @return
     * @History 2016年10月27日 下午3:58:58 by wangchuan
     */
    List<MedicationGroupRecomRel> getBoxRecomByGroupId(Long groupId);

}
