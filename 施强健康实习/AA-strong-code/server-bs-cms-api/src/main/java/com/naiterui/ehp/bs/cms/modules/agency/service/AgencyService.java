package com.naiterui.ehp.bs.cms.modules.agency.service;

import java.util.List;
import java.util.Set;

import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.agency.param.RelatedPharmacyParam;
import com.naiterui.ehp.bs.cms.modules.agency.vo.AgencyVO;
import com.naiterui.ehp.bs.cms.modules.agency.vo.HospitalPharmacyVO;
import com.naiterui.ehp.bs.cms.modules.agency.vo.PharmacySkuVO;
import com.naiterui.ehp.bs.cms.modules.agency.vo.WarehousePharmacyVO;

public interface AgencyService  {

    /**
     * 互联网医院列表
     */
    PageVO<AgencyVO> agencyList(PageParamsVO pageParamsVO);

    /**
     * 关联药房/药店列表
     */
    WarehousePharmacyVO warehousePharmacy(Long id);

    /**
     * 关联药店
     */
    ResponseEntity<Boolean> relatedPharmacy(RelatedPharmacyParam param);

    /**
     * 互联网医院药店列表
     */
    PageVO<HospitalPharmacyVO> pharmacyList(PageParamsVO pageParamsVO, Long id);

    /**
     * 互联网医院药店屏蔽商品列表
     */
    PageVO<PharmacySkuVO> pharmacyOffGoodsList(PageParamsVO pageParamsVO, Long id, Long pharmacyId);

    PageVO<PharmacySkuVO> pharmacyGoodsSearch(PageParamsVO pageParamsVO, Long pharmacyId, String keyword);

    /**
     * 互联网医院药店屏蔽商品保存
     */
    void pharmacyOffGoodsSave(Long agencyId, Long pharmacyId, Set<Long> skuIdList, String userName);

    /**
     * 互联网医院基础信息返回,仅返回 id 和名称
     *
     * @author liuqiuyi
     * @date 2023/7/24 10:17
     */
	List<AgencyVO> agencyListQuery();
}
