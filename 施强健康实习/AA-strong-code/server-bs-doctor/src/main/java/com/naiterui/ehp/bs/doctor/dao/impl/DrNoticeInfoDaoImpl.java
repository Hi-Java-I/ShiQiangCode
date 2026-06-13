package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.doctor.domain.DrNoticeInfo;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.doctor.dao.IDrNoticeInfoDao;

@Repository
public class DrNoticeInfoDaoImpl extends DefaultBaseDaoImpl<DrNoticeInfo, Long> implements IDrNoticeInfoDao {

    @Override
    public Map<Long, DrNoticeInfo> getDrNoticeInfoByList(List<Long> idList) {
        Map<Long, DrNoticeInfo> map = new HashMap<>();
        if (idList != null && !idList.isEmpty()) {
            String idStr = StringUtil.convertCollection(idList);
            List<DrNoticeInfo> list = super.find(" From DrNoticeInfo where id in (" + idStr + ")");
            if (list != null && !list.isEmpty()) {
                for (DrNoticeInfo info : list) {
                    map.put(info.getId(), info);
                }
            }
        }
        return map;
    }

    @Override
    public DrNoticeInfo getNewDoctorNotice(Long doctorId, Integer msgScene) {
        String hql = " From DrNoticeInfo where doctor_id=? and msg_scene=?";
        List<DrNoticeInfo> list = super.find(hql, doctorId, msgScene);
        if (list != null && !list.isEmpty()) {
            return list.get(0);
        }
        return null;
    }

}
