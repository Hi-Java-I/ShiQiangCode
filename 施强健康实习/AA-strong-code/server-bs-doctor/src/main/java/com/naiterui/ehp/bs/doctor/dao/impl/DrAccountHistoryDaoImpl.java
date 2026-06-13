/**
 *
 */
package com.naiterui.ehp.bs.doctor.dao.impl;

import java.util.List;

import org.springframework.stereotype.Repository;

import com.naiterui.ehp.bp.domain.DrAccountHistory;
import com.naiterui.common.repository.hibernate.DefaultBaseDaoImpl;
import com.naiterui.common.repository.page.Page;
import com.naiterui.ehp.bs.doctor.utils.PropertyValueConstants;
import com.naiterui.ehp.bs.doctor.dao.IDrAccountHistoryDao;

/**
 * 账户历史记录
 *
 * @author guoyongxiang
 * @since 2.0.0
 */
@Repository
public class DrAccountHistoryDaoImpl extends DefaultBaseDaoImpl<DrAccountHistory, Long>
        implements IDrAccountHistoryDao {

    /**
     * @param doctorId
     * @param page
     * @param num
     *
     * @return
     *
     * @Author guoyongxiang
     * @Date 2016年1月14日
     * @see IDrAccountHistoryDao#getDrAccHistory(java.lang.Long,
     * int, int)
     * @since 2.0.0
     */
    @Override
    public Page<DrAccountHistory> getDrAccHistory(Long doctorId, int page, int num) {
        String hql = "from DrAccountHistory where doctorId=? order by createdAt desc";
        return super.pagedQuery(hql, page, num, doctorId);
    }

    /**
     * 根据医生ID和记录ID获取交易详情
     * DrAccountHistoryDaoImpl.getDrAccHistoryById()
     *
     * @param doctorId
     * @param id
     *
     * @return
     *
     * @Author guoyongxiang
     * @Date 2016年1月14日
     * @since 2.0.0
     */
    @Override
    public DrAccountHistory getDrAccHistoryById(Long doctorId, Long id) {
        String hql = "from DrAccountHistory where doctorId=? and id=?";
        List<DrAccountHistory> list = super.find(hql, doctorId, id);
        if (list.size() > 0) {
            return list.get(0);
        }
        return null;
    }

    /**
     * 根据医生ID获取指定状态记录
     * DrAccountHistoryDaoImpl.getDrAccHistoryMain()
     *
     * @param doctorId
     * @param status
     * @return
     *
     * @Author guoyongxiang
     * @Date 2016年1月15日
     * @since 2.0.0
     */
    @Override
    public List<DrAccountHistory> getDrAccHistoryMain(Long doctorId, Integer status) {
        String hql = "from DrAccountHistory where doctorId=? and status=? and changeCategory=? order by createdAt asc";
        return super.find(hql, doctorId, status, PropertyValueConstants.ACC_CHANGE_CATE_MAIN);
    }

}
