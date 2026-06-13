package com.naiterui.ehp.bs.recommend.service;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.bean.RecomEsignPharmacist;
import com.naiterui.ehp.bs.recommend.vo.ModifyDoctorAgencyListSeal;
import com.naiterui.ehp.bs.recommend.vo.ModifyDoctorAgencySeal;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * 电子签名-爱签业务层接口
 *
 * @author guoyongxiang
 * @date 2019-07-23 16:06
 * @since 1.0.0
 */
public interface IESignAcSignService {

    /**
     * 创建签名医生
     *
     * @param doctorId
     */
    void addSignUser(Long doctorId,Integer agencyId) throws BusinessException, IOException;

    /**
     * 创建签名用户-药师
     *
     * @param user
     */
    void addSignUserForPharmacist(RecomEsignPharmacist user) throws IOException, BusinessException;

    /**
     * 发起预签署-医师
     *
     * @param doctorId
     * @param recomId
     * @param filePath
     * @param authorizeSign
     *
     * @return 签署页链接地址
     */
    String preSign(Long doctorId, Long recomId, String filePath, Integer authorizeSign, Integer agencyId) throws BusinessException;

    /**
     * 发起预签署-药师(临时使用, 后续不需要重新上传文件)
     *
     * @param recomId
     * @param doctorId
     * @param phId
     * @param phIdNo
     * @param phName
     *
     * @return
     *
     * @throws BusinessException
     */
    String preSignForPharmacist(Long recomId, Long doctorId, Long phId, String phIdNo, String phName) throws BusinessException;

    /**
     * 发起预签署-药师(临时使用, 后续不需要重新上传文件)
     *
     * @param pharmacistId
     * @param idNo
     * @param name
     * @param recomId
     * @param filePath
     *
     * @return
     *
     * @throws BusinessException
     */
    String preSignForPharmacist(Long pharmacistId, String idNo, String name, Long recomId, String filePath) throws BusinessException;

    /**
     * 药师签署
     *
     * @param recomId
     * @param pharmacistId
     * @param idCard
     * @param name
     * @param signPwd
     */
    void signForPharmacist(Long recomId, Long pharmacistId, String idCard, String name, String signPwd) throws BusinessException;

    /**
     * 获取修改签署密码页地址
     *
     * @param doctorId
     *
     * @return 签署密码修改页地址(有效期30分钟)
     */
    String getModifyPasswordLink(Long doctorId) throws BusinessException;

    /**
     * 下载签名文件
     *
     * @param contractNo 签署文档编号
     *
     * @return
     */
    String downloadSignFile(String contractNo) throws BusinessException;

    /**
     * 下载org文件用于更新
     * @param contractNo
     * @param filePathNew
     */
    void downloadSignFileOrg(String contractNo, String filePathNew);

    /**
     * 修改医生电子签名绑定手机号
     *
     * @param doctorId
     * @param phone
     */
    void modifyPhoneForDr(Long doctorId, String phone) throws BusinessException;

    /**
     * 获取公司盖章签名文件编号(运行环境字母+用户类别数字+用户ID+处方编号，例： D0_1000_12345)
     *
     * @param doctorId
     * @param recomId
     *
     * @return
     */
    String getOrgSignContractNo(Long doctorId, Long recomId);

    /**
     * 获取医生签名文件编号(运行环境字母+用户类别数字+用户ID+处方编号，例： D0_1000_12345)
     *
     * @param recomId
     *
     * @return
     */
    String getDrSignContractNo(Long doctorId, Long recomId);

    /**
     * 获取药师签名文件编号
     *
     * @param recomId
     *
     * @return
     */
    String getPharmacistSignContractNo(Long pharmacistId, Long recomId);

    /**
     * 签署结果回调
     *
     * @param contractNo
     * @param status
     * @param timestamp
     */
    void signResult(String contractNo, Integer status, String timestamp) throws BusinessException;

    /**
     * 获取医生签署结果
     *
     * @param doctorId
     * @param recomId
     *
     * @return
     *
     * @throws BusinessException
     */
    Integer getDrSignResult(Long doctorId, Long recomId) throws BusinessException;

    /**
     * 获取药师签署结果
     *
     * @param pharmacistId
     * @param recomId
     *
     * @return
     *
     * @throws BusinessException
     */
    Integer getPhSignResult(Long pharmacistId, Long recomId) throws BusinessException;

    /**
     * 创建医生新签章图片
     *
     * @param doctorId
     *
     * @throws BusinessException
     * @throws IOException
     */
    void addDrSeal(Long doctorId,Integer agencyId) throws BusinessException, IOException;


    /**
     * 修改医生签章图片
     * @param doctorId
     * @param agencyId
     * @param doctorName
     * @throws BusinessException
     * @throws IOException
     */
    void modifyDrSeal(Long doctorId,Integer agencyId, String doctorName) throws BusinessException, IOException;

    /**
     * 批量更新医生签名章、药师签名章
     */
    void updateDoctorAndRecomDrug(ModifyDoctorAgencyListSeal modifyDoctorAgencyListSeal);

    /**
     * 创建药师签章图片
     *
     * @param pharmacistId
     *
     * @throws BusinessException
     * @throws IOException
     */
    void addPhSeal(Long pharmacistId,Integer agencyId) throws BusinessException, IOException;

    /**
     * 批量创建医生签章图片
     * @param modifyDoctorAgencySeal
     */
    void modifyDoctorAgencySeal(ModifyDoctorAgencySeal modifyDoctorAgencySeal);

    /**
     * 根据时间获取已备案医生id集合
     * @param localDate
     * @return
     */
    List<Long> getNewDoctorIdListByLocalDate(LocalDate localDate);

    void handleOrgSign(MedicationRecom recom, String filePath);


}