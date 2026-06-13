/**
 *
 */
package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bp.domain.Medication;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.doctor.dao.IMedicationDao;

/**
 * @Description 药品收藏数
 */
@Repository
public class MedicationDaoImpl extends DefaultBaseDaoImpl<Medication, Long> implements IMedicationDao {

    @Override
    public Map<Long, Integer> getMedicationListToMap(List<Long> ids) {
        Map<Long, Integer> map = new HashMap<>();
        if (ids == null || ids.size() <= 2) {
            return map;
        }
        String idsStr = ids.toString();
        if (ids != null && ids.size() > 0) {
            List<Medication> medicationList = this.find("from Medication where id in (" + idsStr.substring(1, idsStr.length() - 1) + ")");
            for (Medication medic : medicationList) {
                map.put(medic.getId(), medic.getAddNum());
            }
        }
        return map;
    }

    @Override
    public void addNum(Long pid) {
        this.executeSQL("update dr_medication set add_num=add_num+1 where id =?", pid);
    }

    @Override
    public void minusNum(Long pid) {
        this.executeSQL("update dr_medication set add_num=add_num-1 where id =?", pid);
    }

    /**
     * <获取收藏数>
     * @param pid
     * @return int <返回值描述>
     * @Throws 异常信息
     * @History 2015-7-31 下午3:05:26 by guoyongxiang
     */
    @Override
    public int getAddNum(Long pid) {
        List<Medication> list = this.find("from Medication where id=?", pid);
        if (list != null && list.size() > 0) {
            return list.get(0).getAddNum();
        } else {
            return 0;
        }
    }

    @Override
    public List<Medication> getMedicationList(List<Long> ids) {
        List<Medication> medicationList = this.find("from Medication where id in (" + StringUtil.convertListToStr(ids) + ")");
        return medicationList;
    }
}
