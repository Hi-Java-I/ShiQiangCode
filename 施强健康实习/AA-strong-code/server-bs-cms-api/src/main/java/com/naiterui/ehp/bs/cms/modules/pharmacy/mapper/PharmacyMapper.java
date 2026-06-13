package com.naiterui.ehp.bs.cms.modules.pharmacy.mapper;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.pharmacy.entity.Pharmacy;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.PharmacyVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@DS(DsName.EHP)
public interface PharmacyMapper extends BaseMapper<Pharmacy> {
    @Transactional(readOnly = true)
    Page<PharmacyVO> getPage(@Param("page") IPage<PharmacyVO> page, @Param("ew") Wrapper<PharmacyVO> entityWrapper);

    @Transactional(readOnly = true)
    List<PharmacyVO> getAllPharmacy(@Param("status") Integer status);

    @Transactional(readOnly = true)
    PharmacyVO getPharmacyById(Long id);
}
