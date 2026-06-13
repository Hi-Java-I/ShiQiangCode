/**
* 
*/
package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.ArrayList;
import java.util.List;

import com.naiterui.ehp.bs.doctor.vo.HospitalVO;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.ehp.bp.constants.CommonConstant;
import com.naiterui.ehp.bp.domain.Hospital;
import com.naiterui.ehp.bs.doctor.dao.IHospitalDao;

/**
 * @Description 医院持久层实现类
 */
@Repository
public class HospitalDaoImpl extends DefaultBaseDaoImpl<Hospital, Integer> implements IHospitalDao {

    @Override
    public List<Hospital> getHospitalListByCity(Integer cityId, String name) {
        if (!StringUtils.isEmpty(name)) {
            return super.find("from Hospital where name like ? and hide = ? order by createdAt desc", "%" + name + "%",
                              CommonConstant.HOSPITAL_DISPLAY_SHOW);
        } else {
            return super.find("from Hospital where cityId = ? and hide = ? order by createdAt desc", cityId, CommonConstant.HOSPITAL_DISPLAY_SHOW);
        }
    }

    /**
     * 根据城市列表查询医院
     * @Author guoyongxiang
     * @Date 2015年12月2日
     * @since 1.5.0
     * @param cityIds
     * @return
     * @see IHospitalDao#getHospitalListByCitys(java.util.List)
     */
    @Override
    public List<Hospital> getHospitalListByCitys(List<Integer> cityIds) {
        List<Hospital> hospitals = new ArrayList<>();
        if (cityIds.size() > 0) {
            String cityStr = cityIds.toString();
            hospitals = super.find("from Hospital where cityId in (" + cityStr.substring(1, cityStr.length() - 1)
                    + ") and hide = ? order by createdAt desc", CommonConstant.HOSPITAL_DISPLAY_SHOW);
        }
        return hospitals;
    }

    /**
     * 根据医院id查询医院信息
     * HospitalDaoImpl.getHospitalVo()
     * <p>@Param : hospitalId</p>
     * <p>@Author : linhf</p>
     * <p>@Date : 2016年5月3日 下午5:50:40</p>
     * @return :
     */
    @Override
    public Hospital getHospitalById(Integer hospitalId) {
        String hql = "from Hospital where id = ?";
        List<Hospital> hospitals = super.find(hql, hospitalId);
        if (hospitals.size() > 0) {
            return hospitals.get(0);
        }
        return null;
    }

    @Override
    public List<Hospital> findByName(String name) {
        if (!StringUtils.isEmpty(name)) {
            return super.find("from Hospital where name like ? and hide = ?", "%" + name + "%",
                    CommonConstant.HOSPITAL_DISPLAY_SHOW);
        } else {
            return super.find("from Hospital where hide = ? ",CommonConstant.HOSPITAL_DISPLAY_SHOW);
        }
    }
}
