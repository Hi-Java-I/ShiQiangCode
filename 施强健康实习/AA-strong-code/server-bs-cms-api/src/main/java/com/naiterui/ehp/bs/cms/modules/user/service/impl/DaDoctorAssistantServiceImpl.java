package com.naiterui.ehp.bs.cms.modules.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.user.entity.DaDoctorAssistant;
import com.naiterui.ehp.bs.cms.modules.user.mapper.DaDoctorAssistantMapper;
import com.naiterui.ehp.bs.cms.modules.user.service.IDaDoctorAssistantService;
import com.naiterui.ehp.bs.cms.modules.user.vo.SimpleDaDoctorAssistantVO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DaDoctorAssistantServiceImpl extends ServiceImpl<DaDoctorAssistantMapper, DaDoctorAssistant> implements IDaDoctorAssistantService {

    @Override
    public PageVO<DaDoctorAssistantVO> queryPage(PageParamsVO pageParamsVO, DaDoctorAssistantVO daDoctorAssistantVO) {
        QueryWrapper<DaDoctorAssistantVO> entityWrapper = this.buildEntityWrapper(daDoctorAssistantVO);
        Page<DaDoctorAssistantVO> page = getBaseMapper().getPage(pageParamsVO.getPage(), entityWrapper);
        return PageVO.toPageVo(page);
    }

    @Override
    public List<SimpleDaDoctorAssistantVO> selectAll() {
        return getBaseMapper().selectAll();
    }

    private QueryWrapper<DaDoctorAssistantVO> buildEntityWrapper(DaDoctorAssistantVO daDoctorAssistantVO) {
        QueryWrapper<DaDoctorAssistantVO> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(StringUtils.isNotBlank(daDoctorAssistantVO.getErpId()), "da.erp_id", daDoctorAssistantVO.getErpId());
        queryWrapper.like(StringUtils.isNotBlank(daDoctorAssistantVO.getRealName()), "da.real_name", daDoctorAssistantVO.getRealName());
        queryWrapper.eq(null != daDoctorAssistantVO.getAccountStatus(), "da.account_status", daDoctorAssistantVO.getAccountStatus());
        queryWrapper.eq(null != daDoctorAssistantVO.getShiftStatus(), "da.shift_status", daDoctorAssistantVO.getShiftStatus());
        queryWrapper.eq(null != daDoctorAssistantVO.getWorkOrderType(), "dt.work_order_type", daDoctorAssistantVO.getWorkOrderType());
        queryWrapper.eq("da.del_flag", YesNoEnum.NO.getValue());
        return queryWrapper;
    }
}
