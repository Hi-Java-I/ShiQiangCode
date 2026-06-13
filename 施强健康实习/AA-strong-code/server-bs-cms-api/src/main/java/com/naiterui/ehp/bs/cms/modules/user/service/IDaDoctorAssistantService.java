package com.naiterui.ehp.bs.cms.modules.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.user.entity.DaDoctorAssistant;
import com.naiterui.ehp.bs.cms.modules.user.vo.SimpleDaDoctorAssistantVO;

import java.util.List;

/**
 * <p>
 * 医生助手信息表 服务类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-12-28
 */
public interface IDaDoctorAssistantService extends IService<DaDoctorAssistant> {
    PageVO<DaDoctorAssistantVO> queryPage(PageParamsVO pageParamsVO, DaDoctorAssistantVO daDoctorAssistantVO);

    List<SimpleDaDoctorAssistantVO> selectAll();
}
