package com.drstrong.health.user.service.ucenter;

import com.baomidou.mybatisplus.extension.service.IService;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.domain.register.Register;
import com.drstrong.health.user.dto.*;
import com.drstrong.health.user.entity.UcUserEntity;
import com.drstrong.health.user.vo.*;

import java.util.List;
import java.util.Map;

/**
 * @author Mars
 * @description
 * @date 2021-08-26 20:02:52
 */
public interface IUcUserService extends IService<UcUserEntity> {

    /**
     * 清空用户表数据
     */
    void realDelAll();

    /**
     * 清空初始化数据
     */
    void clearInitData();

    /**
     * 同步医生数据到用户表中
     */
    void syncDoctorDataToUser(Integer size, boolean isBatch) throws InterruptedException;

    /**
     * 同步患者数据到用户表中
     */
    void syncPatientDataToUser(Integer size, boolean isBatch) throws InterruptedException;

    UcUserEntity selectByMobile(String mobile);

    UcUserEntity selectByUnionId(String unionId);

    UcUserEntity selectByErpId(String erpId);

    String getUserIdByQueryMobile(String mobile);

    String getUserIdByQueryErpId(String erpId);

    String getUserIdByRegisterMobile(String mobile, String name);

    String getUserIdByRegisterWxUnionIdAndMobile(String wxUnionId, String mobile, String name);

    String getUserIdByRegisterAliPayIdAndMobile(String aliPayId, String mobile, String name);

    String getUserIdByRegisterErpId(String erpId, String name);

    boolean existsMutliAccountByMobileAndUnionId(String mobile, String unionId);

    void saveUserAndWeChatInfo(UcUserEntity ucUser, Register register, boolean isRegister);

    /**
     * 初始化微信数据
     */
    void resetWxData();

    /**
     * 初始化微信数据
     * @param isRefresh
     */
    void initWxData();

    Result<Void> cancelAccount(String smsCode);

    Result<String> selectMobileById(Long id);

    Result<Void> checkMobile(String smsCode);

    Result<Void> bindMobile(String mobile, String smsCode);

    /**
     * 注册用户中心用户和环信用户
     * @param ucUser
     * @return
     */
    Result<Void> registerUserAndEM(UcUserEntity ucUser, AccountTypeEnum accountType);

    /**
     * 注册环信
     * @param ucUser
     * @param accountType
     * @return
     */
    Result<Void> registerEM(UcUserEntity ucUser, AccountTypeEnum accountType);

    boolean modifyPassword(String password);

    void bindWx(String code, WxMaUserInfoDto dto);

    void bindUnionId(String openId, String unionId, Long ucUserId);

    Result<Void> bindAliPayUserId(String aliPayId, Long ucUserId);

    Long getUcUserIdByUnionId(String unionId, Integer accountType);

    Map<String, Long> batchGetUserIdByRegisterMobile(List<MobileRegisterDTO> dtoList);

    void processDoctorAndPatientData();

    void updateUcUserIdForBusinessData(String tableName, String field);

    List<String> getDoctorAndBsUserInfoPhoneList();

    Long getPatientInitPendingCount();

    Long getDoctorInitPendingCount();

    Long getBsUserInfoInitPendingCount();

    void batchUpdateDoctorUcUserIdByDrLogin();

    void handleChangeMobile(Long ucUserId, String newMobile, Boolean needUpdateDoctor);

    void handleChangeMobileForCms(String oldMobile, String newMobile, Boolean needUpdateDoctor);

    void handleChangeMobile(Long ucUserId, String newMobile, Boolean needUpdateDoctor, Boolean isPatientLogout);

    void resetUcUserIdForBusinessData(String tableName);

    String bindMobileNotice();

    void checkNewMobile(String mobile);

    void initUnsubscribePatientData(Integer size, boolean isBatch);

    boolean existsByUnionIdAndAccountType(String unionId, Integer accountType);

    UcUserEntity getUserInfo();

    Result<List<SimpleUcUserVO>> getUcUserInfoByIds(List<Long> ids);

    Result<UserUnionIdVO> jsCode2UserInfo(String jsCode);

    UcUserVO selectByUcUserIdAndName(UcUserDTO ucUserDTO);

    List<DoctorInfoVO> getDoctorInfos(DoctorInfosDTO doctorInfosDTO);

    Result checkRegisterTccc(String mobile, String smsCode);

    UserVO getUserByIdAndType(Long id, Integer accountType);

    String getUserNameByAccountTypeAndUcUserId(Long ucUserId, Integer accountType);

    List<UcUserInfoVO> matchingByNames(MatchUserByNameDTO matchUserByNameDTO);

    SimpleUcUserVO getSimpleUcUserInfoByEprId(String erpId);

    List<SimpleUcUserVO> getSimpleUcUserInfoByEprIds(List<String> erpIds);

    UserVO getUserPhoneById(Long id);

    void cancelPatient(String phone);
}

