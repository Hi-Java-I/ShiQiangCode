package com.naiterui.ehp.bs.doctor.service;

import com.drstrong.health.common.model.PageResult;
import com.naiterui.ehp.bs.doctor.bo.cooperation.hospital.ConfigHospitalBO;
import com.naiterui.ehp.bs.doctor.dto.HospitalListDTO;
import com.naiterui.ehp.bs.doctor.vo.HospitalSimpleInfoVO;
import com.naiterui.ehp.bs.doctor.vo.HospitalVO;

import java.util.List;

public interface IHospitalService {

    /**
     * <根据城市ID获取医院列表>
     * @param cityId
     * @return List<HospitalVO> <返回值描述>
     * @Throws 异常信息
     * @History 2015-6-21 上午10:57:22 by guoyongxiang
     */
    List<HospitalVO> getHopitalList(Integer cityId, String name);

    /**
     * 根据医院id查询医院信息
     * IHospitalService.getHospitalById()
     * <p>@Param : hospitalId </p>
     * <p>@Author : linhf</p>
     * <p>@Date : 2016年5月3日 下午5:57:16</p>
     * @return :
     */
    HospitalVO getHospitalById(Integer hospitalId);

    /**
     * 根据名称模糊查询医院
     * @param name
     * @return
     */
    List<ConfigHospitalBO> findByName(String name);

    /**
     * 医院列表分页查询
     * @param request
     * @return
     */
    PageResult<HospitalSimpleInfoVO> hospitalListPage(HospitalListDTO request);

    HospitalVO getOtherOrg();

}