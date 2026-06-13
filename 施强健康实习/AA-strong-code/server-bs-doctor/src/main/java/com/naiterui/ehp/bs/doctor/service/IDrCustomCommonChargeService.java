package com.naiterui.ehp.bs.doctor.service;

import com.naiterui.ehp.bs.doctor.vo.DrCustomCommonChargeVO;

public interface IDrCustomCommonChargeService {

    /**
     * 保存为常用
     * @param drCustomCommonCharge
     */
    String save(DrCustomCommonChargeVO drCustomCommonCharge);

    /**
     * 删除常用服务
     * @param id
     * @return
     */
    String delete(Long id);

}
