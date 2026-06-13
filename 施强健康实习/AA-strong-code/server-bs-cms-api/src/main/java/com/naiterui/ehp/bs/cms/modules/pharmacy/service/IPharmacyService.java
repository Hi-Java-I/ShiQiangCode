package com.naiterui.ehp.bs.cms.modules.pharmacy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.entity.Pharmacy;
import com.naiterui.ehp.bs.cms.modules.pharmacy.entity.Warehouse;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.PharmacyVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.WarehouseSelectVO;
import com.naiterui.ehp.bs.cms.modules.pharmacy.vo.WarehouseVO;

import java.util.List;

public interface IPharmacyService extends IService<Pharmacy> {

    PageVO<PharmacyVO> queryPage(PageParamsVO pageParamsVO, PharmacyVO pharmacy);

    /**
     * 获取商家信息，包括互联网医院名称
     * @return
     */
    PharmacyVO getPharmacyById(Long id);

}
