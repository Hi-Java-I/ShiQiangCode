package com.naiterui.ehp.bs.doctor.dao;

import java.util.List;

import com.naiterui.common.repository.page.Page;
import com.naiterui.ehp.bs.doctor.domain.DrCommonPrescription;
import com.naiterui.ehp.bs.doctor.domain.DrCommonPrescriptionDetail;

public interface IDrCommonPrescriptionDao {

    /**
     * 获取医生常用处方信息
     * @param doctorId
     * @param page
     * @param num
     * @param offset
     * @return
     */
    Page<DrCommonPrescription> getDrPageInfo(Long doctorId, int page, int num, int offset);

    /**
     * 根据id删除医生常用处方
     * @param id
     */
    void removeCommonPrescription(Long id);

    /**
     * 获取处方单详情列表
     * @Date 2017年12月19日
     * @since 1.0.0
     * @param prescriptionId
     * @return
     */
    List<DrCommonPrescriptionDetail> getCommonPrescriptionDetailList(Long prescriptionId);

    /**
     * 保存常用处方
     * @Date 2017年12月20日
     * @since 1.0.0
     * @param commonPrescription
     * @return
     */
    Long saveCommonPrescription(DrCommonPrescription commonPrescription);

    /**
     * 常用处方更新
     * IDrCommonPrescriptionDao.update()
     * @Date 2017年12月21日
     * @since 1.0.0
     * @param commonPrescription
     */
    void update(DrCommonPrescription commonPrescription);

    /**
     * 删除常用处方详情
     * @Date 2017年12月21日
     * @since 1.0.0
     * @param id
     */
    void removePresriptionDetail(Long id);

    /**
     * 根据id获取处方单
     * IDrCommonPrescriptionDao.getCommonPrescription()
     * @Author fanwendong
     * @Date 2017年12月21日
     * @since 1.0.0
     * @param id
     * @return
     */
    DrCommonPrescription getCommonPrescription(Long id);

    /**
     * 根据id获取处方单详情
     * IDrCommonPrescriptionDao.getPrescriptionDetailInfo()
     * @Author fanwendong
     * @Date 2017年12月21日
     * @since 1.0.0
     * @param id
     * @return
     */
    DrCommonPrescriptionDetail getPrescriptionDetailInfo(Long id);

    /**
     * 根据处方id删除所有处方详情
     * IDrCommonPrescriptionDao.removeAllPresriptionDetail()
     * @Date 2017年12月26日
     * @since 1.0.0
     * @param id
     */
    void removeAllPresriptionDetail(Long id);

}
