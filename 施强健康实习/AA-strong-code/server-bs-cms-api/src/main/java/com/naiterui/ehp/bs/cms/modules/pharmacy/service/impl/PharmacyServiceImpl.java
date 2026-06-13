package com.naiterui.ehp.bs.cms.modules.pharmacy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.entity.Pharmacy;
import com.naiterui.ehp.bs.cms.modules.pharmacy.mapper.PharmacyMapper;
import com.naiterui.ehp.bs.cms.modules.pharmacy.service.IPharmacyService;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.PharmacyVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

@Service
public class PharmacyServiceImpl extends ServiceImpl<PharmacyMapper, Pharmacy> implements IPharmacyService {


    @Override
    public PageVO<PharmacyVO> queryPage(PageParamsVO pageParamsVO, PharmacyVO pharmacy) {
        QueryWrapper<PharmacyVO> entityWrapper = this.buildEntityWrapper(pageParamsVO, pharmacy);
        IPage<PharmacyVO> page = this.baseMapper.getPage(pageParamsVO.getPage(), entityWrapper);
        return PageVO.toPageVo(page);
    }

    private QueryWrapper<PharmacyVO> buildEntityWrapper(PageParamsVO pageParamsVO, PharmacyVO pharmacy) {
        QueryWrapper<PharmacyVO> entityWrapper = pageParamsVO.getEntityWrapper("t");
        String code = pharmacy.getCode();
        entityWrapper.eq(StringUtils.isNotBlank(code), "t.code", code);
        String name = pharmacy.getName();
        entityWrapper.like(StringUtils.isNotBlank(name), "t.name", name);
        return entityWrapper;
    }


    @Override
    public PharmacyVO getPharmacyById(Long id) {
        return this.baseMapper.getPharmacyById(id);
    }

}
