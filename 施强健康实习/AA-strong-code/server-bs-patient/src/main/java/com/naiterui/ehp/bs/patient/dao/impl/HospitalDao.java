package com.naiterui.ehp.bs.patient.dao.impl;

import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.Hospital;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bs.patient.dao.IHospitalDao;

/**
 * 医院持久化实现
 * <P>
 * File name : HospitalDao.java
 * </P>
 * <P>
 * Author : NTR.Amber
 * </P>
 * <P>
 * Date : 2015年9月11日
 * </P>
 */
@Repository
public class HospitalDao extends DefaultBaseDaoImpl<Hospital,Integer> implements IHospitalDao {

    @Override
    public List<Hospital> getHospitalList(List<Integer> cityIds, String name) {
        if (!StringUtils.isEmpty(name)) {
            return super.find("from Hospital where hide = 0 and name like '%" + name + "%' order by createdAt desc");
        } else {
            StringBuilder ids = new StringBuilder();
            for (Iterator<Integer> iter = cityIds.iterator(); iter.hasNext();) {
                Integer id = iter.next();
                if (iter.hasNext()) {
                    ids.append(id.toString()).append(",");
                } else {
                    ids.append(id.toString());
                }
            }
            return super.find("from Hospital where hide = 0 and cityId in (" + ids + ") order by createdAt desc");
        }
    }

    /**
     * @Author Gaoll
     * @Date 2016年8月12日
     * @since HZD-1.0.0
     * @param hospitalIds
     * @return
     */
    @Override
    public Map<Integer, Hospital> getHospitalMap(Collection<? extends Number> hospitalIds) {

        Map<Integer, Hospital> resultMap = new HashMap<>();

        String queryStr = StringUtil.convertCollection(hospitalIds);
        if (StringUtils.isNotBlank(queryStr)) {
            String hql = " FROM Hospital WHERE id IN (" + queryStr + ")";
            List<Hospital> hospitalList = super.find(hql, new Object[] {});
            if (null != hospitalList && !hospitalList.isEmpty()) {
                for (Hospital tempHospital : hospitalList) {
                    resultMap.put(tempHospital.getId(), tempHospital);
                }
            }
        }
        return resultMap;
    }

}
