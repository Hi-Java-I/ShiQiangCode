package com.naiterui.ehp.bs.doctor.dao;

import java.util.List;

import com.naiterui.ehp.bp.domain.DrAccountHistory;
import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.common.repository.page.Page;

public interface IDrAccountHistoryDao extends IEntityDao<DrAccountHistory, Long> {

    /**
     * 账户历史记录分页
     * DrAccountHistoryDaoImpl.getDrAccHistory()
     * @Author guoyongxiang
     * @Date 2016年1月14日
     * @since 2.0.0
     * @param doctorId
     * @param page
     * @param num
     * @return
     */
    Page<DrAccountHistory> getDrAccHistory(Long doctorId, int page, int num);

    /**
     * 根据医生ID和记录ID获取交易详情
     * DrAccountHistoryDaoImpl.getDrAccHistoryById()
     * @Author guoyongxiang
     * @Date 2016年1月14日
     * @since 2.0.0
     * @param doctorId
     * @param id
     * @return
     */
    DrAccountHistory getDrAccHistoryById(Long doctorId, Long id);

    /**
     * 根据医生ID获取指定状态记录
     * DrAccountHistoryDaoImpl.getDrAccHistoryMain()
     * @Author guoyongxiang
     * @Date 2016年1月15日
     * @since 2.0.0
     * @param doctorId
     * @param status
     * @return
     */
    List<DrAccountHistory> getDrAccHistoryMain(Long doctorId, Integer status);

}