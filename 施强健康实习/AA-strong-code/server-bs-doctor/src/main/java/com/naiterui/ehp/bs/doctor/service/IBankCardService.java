package com.naiterui.ehp.bs.doctor.service;

import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.doctor.request.BankCardRequest;
import com.naiterui.ehp.bs.doctor.vo.BankCardInfoH5VO;
import com.naiterui.ehp.bs.doctor.vo.BankCardInfoVO;
import com.naiterui.ehp.bs.doctor.vo.BankCardVO;
import com.naiterui.ehp.bs.doctor.vo.BankVO;

import java.util.List;

/**
 * @author gaoliangliang
 * @date 2020/6/11 10:55 上午
 * @since 1.0.0
 */
public interface IBankCardService {
    /**
     * 获取支持的银行列表
     *
     * @return
     */
    List<BankVO> bankList();

    /**
     * 医生添加银行卡
     *
     * @param doctorId 医生ID
     * @param bankId 银行ID
     * @param branch 银行分行名
     * @param bankNum 银行卡号
     * @param name 银行卡姓名
     * @param idcard 身份证号
     */
    void addBankcard(Long doctorId, Long bankId, String branch, String bankNum, String name, String idcard, Integer cardType) throws BusinessException;

    /**
     * 医生移除银行卡
     *
     * @param doctorId
     * @param bankCardId
     */
    void removeBankcard(Long doctorId, Long bankCardId);

    /**
     * 获取医生银行卡列表
     *
     * @param doctorId
     *
     * @return
     */
    List<BankCardVO> bankcardList(Long doctorId) throws BusinessException;


    /**
     * 银行卡前置校验
     * @param doctorId
     * @return
     */
    Integer bankcardPreCheck(Long doctorId);

    /**
     * 获取银行卡信息
     * @param doctorId
     * @return
     */
    BankCardInfoVO bankcardInfo(Long bankCardId, Long doctorId);

    void saveBankCard(BankCardRequest bankCardRequest);

    void saveBankCardForCms(BankCardRequest bankCardRequest);

    BankCardInfoH5VO bankcardInfoH5(Long ucDoctorId);

    void initRelativityCard(Integer batchSize);

    BankCardVO bankcardDoctorDetail(Long doctorId);
}
