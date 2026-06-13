package com.naiterui.ehp.bs.doctor.dao.user;

import java.util.List;

import com.naiterui.ehp.bp.domain.record.RecordAgency;

/**
 * 备案机构实体
 * @author 王泽浩
 * @since 1.0.0
 */
public interface IRecordAgencyDao {

    RecordAgency get(int id);

    /**
     * 通过ID获取优先显示的备案机构
     * @return 需要展示的备案机构
     */
    RecordAgency getRecordAgencyMaxLevel(List<Integer> ids);

    /**
     * 获取全部备案机构，按优先级排序
     * IRecordAgencyDao.findAllAgencys()
     * @Author Amber
     * @Date 2017年8月4日
     * @since 1.0.0
     */
    List<RecordAgency> findAllAgencysSorted();

}
