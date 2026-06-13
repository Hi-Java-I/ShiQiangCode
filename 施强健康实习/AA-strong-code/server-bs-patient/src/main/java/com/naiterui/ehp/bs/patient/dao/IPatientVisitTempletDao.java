package com.naiterui.ehp.bs.patient.dao;

import com.naiterui.ehp.bp.domain.DrVisitTemplet;

public interface IPatientVisitTempletDao {

    /**
     * 根据模板id查询模板信息
     * @Description TODO
     * @param templetId
     * @return
     * @History 2016年11月8日 下午7:05:11 by wangchuan
     */
    DrVisitTemplet getTempletById(Long templetId);

}
