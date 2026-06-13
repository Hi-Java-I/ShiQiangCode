package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.common.repository.page.Page;
import com.naiterui.ehp.bs.doctor.domain.DrCustomCommonCharge;

/**
 * 医生自定义常用服务
 */
public interface IDrCustomCommonChargeDao extends IEntityDao<DrCustomCommonCharge, Long> {

    /**
     * 删除常用服务
     * @param id ID
     */
    void delete(Long id);

    /**
     * 医生获取自定义服务分页列表
     * @Date 2017年12月19日
     * @since 1.0.0
     * @param doctorId
     * @param page
     * @param num
     * @param offset
     * @return
     */
    Page<DrCustomCommonCharge> getCommonChargePage(Long doctorId, int page, int num, int offset);

}
