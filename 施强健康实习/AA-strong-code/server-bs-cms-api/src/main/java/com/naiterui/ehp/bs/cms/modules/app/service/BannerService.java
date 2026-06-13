package com.naiterui.ehp.bs.cms.modules.app.service;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.response.BannerInfoResponse;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.app.vo.BannerInfoVO;

import java.util.List;

public interface BannerService {

      PageVO<BannerInfoVO> queryPage(PageParamsVO pageParamsVO, BannerInfoVO bannerInfoVO);

      BannerInfoVO detail(Long id);

    Long saveOrUpdate(BannerInfoVO modifyBanner, String operator) throws BusinessException;

    void pollingStatus();

    List<BannerInfoResponse> listByIds(List<Long> ids);
}
