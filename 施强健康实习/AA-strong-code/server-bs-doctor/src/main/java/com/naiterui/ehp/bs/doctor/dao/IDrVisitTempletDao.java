package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.ehp.bp.domain.DrVisitTemplet;
import com.naiterui.common.repository.page.Page;

public interface IDrVisitTempletDao {

    /**
     * 根据模板id查询模板信息
     * @param templetId
     * @return
     * @History 2016年11月8日 下午7:05:11 by wangchuan
     */
    DrVisitTemplet getTempletById(Long templetId);

    /**
     * 分页查询模板列表
     * @param doctorId
     * @param pageNo
     * @param pageSize
     * @return
     * @History 2016年11月14日 上午11:37:02 by wangchuan
     */
    Page<DrVisitTemplet> getPagedTempletList(Long doctorId, int pageNo, int pageSize);

    /**
     * 查询系统默认模板
     * @return
     * @History 2016年11月19日 下午1:01:23 by wangchuan
     */
    DrVisitTemplet getSysDefaultTemplet();

}
