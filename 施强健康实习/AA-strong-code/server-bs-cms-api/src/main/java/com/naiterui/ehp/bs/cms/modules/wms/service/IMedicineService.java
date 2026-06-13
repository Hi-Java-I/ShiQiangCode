package com.naiterui.ehp.bs.cms.modules.wms.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.naiterui.ehp.bs.cms.modules.wms.entity.Medicine;
import com.naiterui.ehp.bs.cms.modules.wms.vo.MedicineVO;

public interface IMedicineService extends IService<Medicine> {

    MedicineVO getMedicineById(Long productId);

}
