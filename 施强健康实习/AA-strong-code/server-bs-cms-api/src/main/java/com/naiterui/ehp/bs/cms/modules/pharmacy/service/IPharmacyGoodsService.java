package com.naiterui.ehp.bs.cms.modules.pharmacy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.entity.PharmacyGoods;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.PharmacyGoodsVO;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Set;

public interface IPharmacyGoodsService extends IService<PharmacyGoods> {

    PageVO<PharmacyGoodsVO> queryPage(PageParamsVO pageParamsVO, PharmacyGoodsVO pharmacyGoodsVO);

    List<PharmacyGoods> queryBySkuIdsAndPharmacyId(Set<Long> skuIds, Long pharmacyId);

    void exportList(PageParamsVO pageParamsVO, PharmacyGoodsVO pharmacyGoodsVO, HttpServletRequest request, HttpServletResponse response) throws IOException, BusinessException;
}
