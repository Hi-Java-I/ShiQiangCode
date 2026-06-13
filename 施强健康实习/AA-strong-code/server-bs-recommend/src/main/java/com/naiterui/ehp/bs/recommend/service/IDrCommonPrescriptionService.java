package com.naiterui.ehp.bs.recommend.service;


import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.vo.prescription.WesternCustomPrescriptionQueryVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.bean.CommonPrescriptionGroup;
import com.naiterui.ehp.bs.recommend.vo.HotRecomDetailVO;
import com.naiterui.ehp.bs.recommend.vo.HotRecomInfoVO;
import com.naiterui.ehp.bs.recommend.vo.recom.req.CommonPrescriptonQueryVO;
import com.naiterui.ehp.bs.recommend.vo.recom.res.CmsCommonPrescriptionVO;

import java.util.List;


public interface IDrCommonPrescriptionService {

    /**
     * 获取常用处方
     *
     * @param doctorId 医生id
     * @param num      每页显示多少条记录
     * @param page     当前页
     * @param offset
     *
     * @return
     */
    PageVO<HotRecomInfoVO> getDrCommonPrescriptionInfo(Long doctorId, int page, int num, int offset);

    /**
     * 删除常用处方
     *
     * @param doctorId 医生id
     */
    void delete(Long doctorId);

    /**
     * 新增常用处方
     *
     * @param commonPrescription
     * @param doctorId
     *
     * @throws BusinessException
     * @throws BusinessException
     * @Date 2017年12月20日
     * @since 1.0.0
     */
    void save(HotRecomDetailVO commonPrescription, Long doctorId) throws BusinessException;

    /**
     * 校验诊断在最新的icd-10中是否存在，否则报错
     *
     * @author liuqiuyi
     * @date 2023/5/23 20:13
     */
    void checkDiagonsisIsLatestVersion(List<String> diagonsisList);

    /**
     * 更新常用处方
     * IDrCommonPrescriptionService.update()
     *
     * @param commonPrescription
     *
     * @throws BusinessException
     * @throws BusinessException
     * @Date 2017年12月20日
     * @since 1.0.0
     */
    void update(HotRecomDetailVO commonPrescription, Long doctorId) throws BusinessException;

    /**
     * 常用处方详情
     *
     * @param id
     *
     * @return
     *
     * @throws BusinessException
     */
    HotRecomDetailVO detail(Long id, Long doctorId) throws BusinessException;

    void saveInitDiagnoses();

    /**
     * 获取西药常用处方页
     * @param commonPrescriptonQueryVO
     * @throws BusinessException
     */
    PageVO<CmsCommonPrescriptionVO> pageList(CommonPrescriptonQueryVO commonPrescriptonQueryVO) throws BusinessException;

    /**
     * 新增西药常用方分组
     * @param doctorId
     * @param groupName
     */
    CommonPrescriptionGroup saveGroup(Long doctorId, String groupName) throws BusinessException;


    /**
     * 西药常用方列表
     * @param doctorId
     */
    List<CommonPrescriptionGroup> groupNameList(Long doctorId);


    /**
     * 常用方分组
     * @param doctorId
     * @param page
     * @param num
     * @param offset
     * @return
     */
    List<HotRecomInfoVO> groupList(Long doctorId, int page, int num, int offset,String keyword);

    /**
     * 西药常用方列表
     *
     * @param westernCustomPrescriptionQueryVO
     * @return
     */
    PageResult<com.drstrong.health.common.vo.recom.HotRecomInfoVO> westernCustomPrescription(WesternCustomPrescriptionQueryVO westernCustomPrescriptionQueryVO);

    /**
     * 西药常用方不分页
     *
     * @param westernCustomPrescriptionQueryVO
     * @return
     */
    List<com.drstrong.health.common.vo.recom.HotRecomInfoVO> westernCustomPrescriptionV2(WesternCustomPrescriptionQueryVO westernCustomPrescriptionQueryVO);
}
