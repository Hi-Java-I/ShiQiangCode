package com.naiterui.ehp.bs.doctor.dao;

import java.util.List;

import com.naiterui.ehp.bp.domain.Hospital;
import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.ehp.bs.doctor.vo.HospitalVO;

public interface IHospitalDao extends IEntityDao<Hospital, Integer> {

    List<Hospital> getHospitalListByCity(Integer cityId, String name);

    List<Hospital> getHospitalListByCitys(List<Integer> cityIds);

    /**
     * 根据医院id查询医院信息
     * IHospitalDao.getHospitalVo()
     * <p>@Param : hospitalId</p>
     * <p>@Author : linhf</p>
     * <p>@Date : 2016年5月3日 下午5:50:47</p>
     * @return :
     */
    Hospital getHospitalById(Integer hospitalId);

    /**
     * 根据名称模糊查询医院
     * @param name
     * @return
     */
    List<Hospital> findByName(String name);
}