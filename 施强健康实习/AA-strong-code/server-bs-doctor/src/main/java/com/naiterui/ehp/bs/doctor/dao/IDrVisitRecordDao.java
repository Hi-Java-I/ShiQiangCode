package com.naiterui.ehp.bs.doctor.dao;

import com.naiterui.ehp.bp.domain.DrVisitRecord;
import com.naiterui.common.repository.page.Page;

public interface IDrVisitRecordDao {

    /**
     * 获取随访记录
     * @param doctorId
     * @param pageNo
     * @param pageSize
     * @return
     * @History 2016年11月8日 下午4:41:45 by wangchuan
     */
    Page<DrVisitRecord> getVisitList(Long doctorId, int pageNo, int pageSize);

    /**
     * 根据随访id，查询随访详情
     * @param visitId
     * @return
     * @History 2016年11月9日 上午11:41:12 by wangchuan
     */
    DrVisitRecord getVisitDetailsById(Long visitId);

    /**
     * 保存随访记录
     * @param record
     * @History 2016年11月14日 下午4:13:39 by wangchuan
     */
    Long saveVisitRecord(DrVisitRecord record);

    /**
     * 根据医生和订单id获取随访记录
     * @param doctorId
     * @param orderId
     * @return
     * @History 2016年11月14日 下午5:02:50 by wangchuan
     */
    Long getVisitRecordCount(Long doctorId, Long orderId);

    /**
     * 根据医生id、订单id获取随访记录
     * IDrVisitRecordDao.getByDoctorPointId()
     * @Author mudou
     * @Date 2016年11月20日
     * @since 2.6.5
     * @param doctorId
     * @param orderId
     * @return
     */
    DrVisitRecord getByDoctorPointId(Long doctorId, Long orderId);
}
