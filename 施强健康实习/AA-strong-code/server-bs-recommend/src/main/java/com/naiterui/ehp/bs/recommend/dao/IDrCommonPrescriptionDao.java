package com.naiterui.ehp.bs.recommend.dao;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.naiterui.common.repository.page.Page;
import com.naiterui.ehp.bs.recommend.bean.DrCommonPrescription;
import com.naiterui.ehp.bs.recommend.bean.DrCommonPrescriptionDetail;
import com.naiterui.ehp.bs.recommend.bean.DrCommonPrescriptionDiagnosis;
import com.naiterui.ehp.bs.recommend.vo.recom.req.CommonPrescriptonQueryVO;

public interface IDrCommonPrescriptionDao {

    /**
     * 获取医生常用处方信息
     *
     * @param doctorId
     * @param page
     * @param num
     * @param offset
     *
     * @return
     */
    Page<DrCommonPrescription> getDrPageInfo(Long doctorId, int page, int num, int offset);


    /**
     * 获取医生常用方不分页
     * @param doctorId
     * @param page
     * @param num
     * @param offset
     * @return
     */
    List<DrCommonPrescription> getDr(Long doctorId, int page, int num, int offset);



    Page<DrCommonPrescription> getPage(int pageNo, int pageSize);

    Long getCount();

    /**
     * 根据id删除医生常用处方
     *
     * @param id
     */
    void removeCommonPrescription(Long id);

    /**
     * 获取处方单详情列表
     *
     * @param prescriptionId
     *
     * @return
     *
     * @Date 2017年12月19日
     * @since 1.0.0
     */
    List<DrCommonPrescriptionDetail> getCommonPrescriptionDetailList(Long prescriptionId);

    /**
     * 获取处方单诊断列表
     * @param prescriptionId
     * @return
     */
    List<DrCommonPrescriptionDiagnosis> getCommonPrescriptionDiagnosisList(Long prescriptionId);

    /**
     * 保存常用处方
     *
     * @param commonPrescription
     *
     * @return
     *
     * @Date 2017年12月20日
     * @since 1.0.0
     */
    Long saveCommonPrescription(DrCommonPrescription commonPrescription);

    /**
     * 常用处方更新
     * IDrCommonPrescriptionDao.update()
     *
     * @param commonPrescription
     *
     * @Date 2017年12月21日
     * @since 1.0.0
     */
    void update(DrCommonPrescription commonPrescription);

    /**
     * 删除常用处方详情
     *
     * @param id
     *
     * @Date 2017年12月21日
     * @since 1.0.0
     */
    void removePresriptionDetail(Long id);

    /**
     * 根据id获取处方单
     * IDrCommonPrescriptionDao.getCommonPrescription()
     *
     * @param id
     *
     * @return
     *
     * @Author fanwendong
     * @Date 2017年12月21日
     * @since 1.0.0
     */
    DrCommonPrescription getCommonPrescription(Long id);

    /**
     * 根据id获取处方单详情
     * IDrCommonPrescriptionDao.getPrescriptionDetailInfo()
     *
     * @param id
     *
     * @return
     *
     * @Author fanwendong
     * @Date 2017年12月21日
     * @since 1.0.0
     */
    DrCommonPrescriptionDetail getPrescriptionDetailInfo(Long id);

    /**
     * 根据处方id删除所有处方详情
     * IDrCommonPrescriptionDao.removeAllPresriptionDetail()
     *
     * @param id
     *
     * @Date 2017年12月26日
     * @since 1.0.0
     */
    void removeAllPresriptionDetail(Long id);

    /**
     * 根据处方id删除所有处方诊断
     * @param id
     */
    void removeAllPresriptionDiagnosis(Long id);

    List<DrCommonPrescription> getAll();

    /**
     * 西药常用方条件分页查询
     * @param commonPrescriptonQueryVO
     * @return
     */
    IPage<DrCommonPrescription> getPageList(CommonPrescriptonQueryVO commonPrescriptonQueryVO);
}
