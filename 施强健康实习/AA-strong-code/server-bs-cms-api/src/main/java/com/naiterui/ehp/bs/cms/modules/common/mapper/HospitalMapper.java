package com.naiterui.ehp.bs.cms.modules.common.mapper;

import java.util.List;
import java.util.Set;

import com.naiterui.ehp.bs.cms.modules.app.vo.HospitalInfoVO;
import com.naiterui.ehp.bs.cms.modules.city.vo.DrHospitalVO;
import com.naiterui.ehp.bs.cms.modules.hospital.vo.HospitalSourceVo;
import com.naiterui.ehp.bs.cms.modules.sys.vo.DoctorVO;
import org.apache.ibatis.annotations.Param;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.common.entity.Hospital;
import org.springframework.transaction.annotation.Transactional;

/**
 * 医院持久层
 */
@DS(DsName.EHP)
public interface HospitalMapper extends BaseMapper<Hospital> {

    @Transactional(readOnly = true)
    List<Hospital> findByIds(@Param("hospitalIds") Set<Long> hospitalIds);

    @Transactional(readOnly = true)
    Hospital queryById(@Param("hospitalId") Long hospitalId);

    /**
     * 获取医院下医生数量
     *
     * @param hospitalIds
     * @return
     */
    @Transactional(readOnly = true)
    List<HospitalInfoVO> countByIds(@Param("hospitalIds") List<Long> hospitalIds);

    @Transactional(readOnly = true)
    List<DrHospitalVO> drHospitalList(@Param("key") String key, @Param("id") Long id);


    @Transactional(readOnly = true)
    List<DoctorVO> doctorList(@Param("key") String key, @Param("id") Long id);


    @Transactional(readOnly = true)
    List<Hospital> listHospitalByIds(@Param("hospitalIds") Set<Long> hospitalIds);

    @Transactional(readOnly = true)
    List<Hospital> queryHospitalConfigByIdsAndType(@Param("hospitalIds") Set<Long> hospitalIds, @Param("type") String type);
}
