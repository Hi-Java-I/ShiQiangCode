package com.naiterui.ehp.bs.doctor.dao;

import java.util.List;
import java.util.Map;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.doctor.domain.DrNoticeInfo;

public interface IDrNoticeInfoDao extends IEntityDao<DrNoticeInfo, Long> {
    /**
     * 根据id列表获取map映射对象
     * IDrNoticeInfoDao.getDrNoticeInfoByList()
     * @Author lichaopi
     * @Date 2018年4月21日
     * @since 1.0.0
     * @param idList
     * @return
     */
    Map<Long, DrNoticeInfo> getDrNoticeInfoByList(List<Long> idList);

    /**
     * 获取新注册医生公告消息
     * IDrNoticeInfoDao.getNewDoctorNotice()
     * @Author lichaopi
     * @Date 2018年4月23日
     * @since 1.0.0
     * @param doctorId
     * @param msgScene
     * @return
     */
    DrNoticeInfo getNewDoctorNotice(Long doctorId, Integer msgScene);
}
