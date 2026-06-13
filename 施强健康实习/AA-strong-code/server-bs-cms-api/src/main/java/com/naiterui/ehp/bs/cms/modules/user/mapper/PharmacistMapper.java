package com.naiterui.ehp.bs.cms.modules.user.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.naiterui.ehp.bs.cms.common.constants.DsName;
import com.naiterui.ehp.bs.cms.modules.user.entity.Pharmacist;
import com.naiterui.ehp.bs.cms.modules.user.vo.PharmacistVO;
import com.naiterui.ehp.bs.cms.modules.user.vo.SelectPharmacistVO;
import org.springframework.transaction.annotation.Transactional;

@DS(DsName.EHP)
public interface PharmacistMapper extends BaseMapper<Pharmacist> {
    @Transactional(readOnly = true)
    List<SelectPharmacistVO> getAllSelect();

    @Transactional(readOnly = true)
    Page<PharmacistVO> getPage(@Param("page") IPage<PharmacistVO> page, @Param("ew") Wrapper<PharmacistVO> entityWrapper);

}
