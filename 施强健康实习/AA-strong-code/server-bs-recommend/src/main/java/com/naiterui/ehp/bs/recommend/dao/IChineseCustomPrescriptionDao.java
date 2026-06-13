/**
 * 
 */
package com.naiterui.ehp.bs.recommend.dao;

import com.naiterui.common.repository.hibernate.IEntityDao;
import com.naiterui.common.repository.page.Page;
import com.naiterui.ehp.bs.recommend.bean.ChineseCustomPrescription;
import com.naiterui.ehp.bs.recommend.vo.recom.req.CommonPrescriptonQueryVO;

import java.util.List;

/**
 * 中药常用方表数据操作
 */
public interface IChineseCustomPrescriptionDao extends IEntityDao<ChineseCustomPrescription,Long> {

    /**
     * 根据医生ID和name查询中药常用方分组
     * @param doctorId
     * @param name
     * @return
     */
    ChineseCustomPrescription findByDoctorIdAndName(Long doctorId, String name);

    /**
     * 中药常用方列表搜索
     * @param doctorId
     * @param keyword
     * @return
     */
    List<ChineseCustomPrescription> list(Long doctorId,String keyword);

    /**
     * 中药常用方分页列表查询
     * @param commonPrescriptonQueryVO
     * @return
     */
    Page<ChineseCustomPrescription> pagedQuery(CommonPrescriptonQueryVO commonPrescriptonQueryVO);

    Page<ChineseCustomPrescription> getPage(int pageNo, int pageSize);


}
