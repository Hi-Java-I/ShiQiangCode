package com.drstrong.health.user.service.register.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.enums.IBaseResult;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.uaa.UserMessage;
import com.drstrong.health.user.cache.WeChatCacheManager;
import com.drstrong.health.user.constants.PatientConstant;
import com.drstrong.health.user.domain.erp.ErpStaff;
import com.drstrong.health.user.domain.register.Register;
import com.drstrong.health.user.entity.*;
import com.drstrong.health.user.enums.AccountStatusEnum;
import com.drstrong.health.user.enums.RegisterResultEnum;
import com.drstrong.health.user.enums.ServerErrorCodeEnum;
import com.drstrong.health.user.mq.RegisterProducer;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import com.drstrong.health.user.service.doctorassistant.IDaDoctorAssistantService;
import com.drstrong.health.user.service.doctorassistant.IDaDoctorAssistantTypeService;
import com.drstrong.health.user.service.erp.IErpService;
import com.drstrong.health.user.service.patient.IPatientService;
import com.drstrong.health.user.service.register.IRegisterService;
import com.drstrong.health.user.service.register.RegisterInitDataFactory;
import com.drstrong.health.user.service.ucenter.IUcPatientAccountTypeInfoService;
import com.drstrong.health.user.service.ucenter.IUcUserRoleService;
import com.drstrong.health.user.service.ucenter.IUcUserService;
import com.drstrong.health.user.service.ucenter.IUcUserSourceService;
import com.drstrong.health.user.service.verify.PasswordVerify;
import com.drstrong.health.user.service.verify.PhoneVerify;
import com.drstrong.health.user.service.verify.UsernameVerify;
import com.drstrong.health.user.service.verify.VerifyContainer;
import com.drstrong.health.user.service.wexin.WxApiService;
import com.drstrong.health.user.utils.AccountUtil;
import com.drstrong.health.user.wechat.WeChatUserInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
public class RegisterServiceImpl implements IRegisterService {
    @Autowired
    private IUcUserService ucUserService;

    @Autowired
    private IUcUserRoleService ucUserRoleService;

    @Autowired
    private RegisterInitDataFactory registerInitDataFactory;

    @Resource
    private IDaDoctorAssistantTypeService assistantTypeService;

    @Resource
    private IDaDoctorAssistantService daDoctorAssistantService;

    @Autowired
    private WeChatCacheManager weChatCacheManager;

    @Autowired
    private IPatientService patientService;

    @Autowired
    private WxApiService wxApiService;

    @Autowired
    private IUcUserSourceService ucUserSourceService;

    @Autowired
    private IErpService erpService;

    @Autowired
    private IUcPatientAccountTypeInfoService ucPatientAccountTypeInfoService;

    @Resource
    private RegisterProducer registerProducer;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<UcUserEntity> registerByPassword(Register register) {
        // todo 密码相关的校验后续版本医生集成用户中心完成，目前在doctor服务中处理
        if (AccountTypeEnum.isCooperativeHospital(register.getAccountType())) {
            VerifyContainer verifyContainer = new VerifyContainer();
            verifyContainer.addStrategy(new PhoneVerify(register.getMobile()))
                    .addStrategy(new PasswordVerify(register.getPassword()))
                    .addStrategy(new UsernameVerify(register.getUsername(), register.getAccountType()));
            IBaseResult exec = verifyContainer.exec();
            if (ResultStatus.isFailed(exec)) {
                throw new BusinessException(exec);
            }

        }
        // 用户中心于手机号为唯一标识，因此直接走手机校验即可
        return silentRegisterByMobile(register);
    }

    /**
     * erp没有手机号
     *
     * @param register
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<UcUserEntity> registerByErp(Register register) {
        ErpStaff staffBaseInfo = erpService.getStaffBaseInfo(register.getErpId());

        if (null == staffBaseInfo) {
            throw new BusinessException(ServerErrorCodeEnum.ERP_ACCOUNT_NOT_EXISTS);
        }

        if (99 == staffBaseInfo.getStuffState()) {
            throw new BusinessException(ServerErrorCodeEnum.ERP_ACCOUNT_STATUS_ERROR);
        }
        fillRegisterByStaff(register, staffBaseInfo);

        UcUserEntity ucUser = ucUserService.selectByErpId(register.getErpId());
        AccountTypeEnum account = AccountTypeEnum.getByValue(register.getAccountType());
        if (null != ucUser) {
            return checkRoleAndBind(ucUser, account);
        } else {
            String userIdStr = ucUserService.getUserIdByQueryErpId(register.getErpId());
            if (CharSequenceUtil.isEmpty(userIdStr)) {
                userIdStr = ucUserService.getUserIdByRegisterErpId(register.getErpId(), CharSequenceUtil.EMPTY);
            } else {
                log.info("ERP_ID：{}，已在用户中台存在，用户ID：{}", register.getErpId(), userIdStr);
            }
            return validateUserCenterRegister(userIdStr, register, account);
        }
    }

    private Register fillRegisterByStaff(Register register, ErpStaff staffBaseInfo) {
        register.setRealName(staffBaseInfo.getTrueName());
        register.setCompanyId(staffBaseInfo.getCompanyId());
        return register;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<UcUserEntity> silentRegisterByMobile(Register register) {
        UcUserEntity ucUser = ucUserService.selectByMobile(register.getMobile());
        AccountTypeEnum account = AccountTypeEnum.getByValue(register.getAccountType());
        // 获取角色
        if (null != ucUser) {
            if (AccountTypeEnum.isCooperativeHospital(account.getValue())) {
                ucUser.setUsername(register.getUsername());
                ucUser.setPassword(register.getPassword());
            }
            return checkRoleAndBind(ucUser, account);
        } else {
            // 调用户中台获取userId
            String userIdStr = ucUserService.getUserIdByQueryMobile(register.getMobile());
            if (CharSequenceUtil.isEmpty(userIdStr)) {
                userIdStr = ucUserService.getUserIdByRegisterMobile(register.getMobile(), CharSequenceUtil.EMPTY);
            } else {
                log.info("手机号：{}，已在用户中台存在，用户ID：{}", register.getMobile(), userIdStr);
            }
            return validateUserCenterRegister(userIdStr, register, account);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<UcUserEntity> silentRegisterByWechat(Register register) {
        // 判断是微信手机过来还是授权注册过来 授权带用户信息，手机登录不带
        WeChatUserInfo wechatUserInfo;
        if (CharSequenceUtil.isNotEmpty(register.getAuthCode())) {
            wechatUserInfo = weChatCacheManager.getWechatUserInfo(register.getAuthCode());
            if (null == wechatUserInfo) {
                log.error("获取微信用户信息失败，mobile:{}", register.getMobile());
                return Result.failed(ServerErrorCodeEnum.FAIL_GET_WECHAT_INFO);
            }
            register.setUnionId(wechatUserInfo.getUnionId());
            register.setOpenId(wechatUserInfo.getOpenId());
            register.setWeChatUserInfo(wechatUserInfo);
        }


        /*
         * 兼容旧数据：判断数据库中是否有两条记录,目前讨论方案为直接报错
         *
         * 客服处理流程：
         * 需要用户提供一个新的手机号更新到用户中心表中。
         *
         * 后续是否直接以手机号登录
         */
        if (ucUserService.existsMutliAccountByMobileAndUnionId(register.getMobile(), register.getUnionId())) {
            log.error("unionId：{}，mobile:{},分别对应两个账号，需要换绑手机错误", register.getUnionId(), register.getMobile());
            return Result.failed(ServerErrorCodeEnum.PHONE_ALREADY_BIND_ERROR);
        } else {
            // 数据库中不存在两条记录, 先搜索微信是否存在
            UcUserEntity ucUser = ucUserService.selectByUnionId(register.getUnionId());
            if (null == ucUser) {
                ucUser = ucUserService.selectByMobile(register.getMobile());
            }

            AccountTypeEnum account = AccountTypeEnum.getByValue(register.getAccountType());

            // 如果系统中已经存在了该用户
            if (null != ucUser) {
                // 如果该微信用户已经绑定手机，需要走手机注册
                if (CharSequenceUtil.isNotBlank(ucUser.getMobile()) && CharSequenceUtil.isNotBlank(ucUser.getUnionId())) {
                    if (!AccountTypeEnum.isPatient(register.getAccountType())) {
                        register.setUnionId(null);
                        register.setOpenId(null);
                        return silentRegisterByMobile(register);
                    } else {
//                           // 如果上述患者账号已经绑定了手机微信，但是新账号的手机或者微信和原账号不匹配
                        if (!ucUser.getMobile().equalsIgnoreCase(register.getMobile())) {
                            log.error("[微信已绑定过手机],用户手机登录手机：{}， 用户登录unionId：{}，用户中心手机：{}，用户中心unionId：{}", register.getMobile(), register.getUnionId(), ucUser.getMobile(), ucUser.getUnionId());
                            String mobile = ucUser.getMobile();
                            throw new BusinessException(String.format("您的微信已绑定过手机，请使用尾号[%s]登录", mobile.substring(mobile.length() - 4)));
                        }

                        if (!ucUser.getUnionId().equalsIgnoreCase(register.getUnionId())) {
                            log.error("[微信已注册过账号],用户手机登录手机：{}， 用户登录unionId：{}，用户中心手机：{}，用户中心unionId：{}", register.getMobile(), register.getUnionId(), ucUser.getMobile(), ucUser.getUnionId());
                            throw new BusinessException(ServerErrorCodeEnum.WECHAT_ALREADY_REGISTER_ERROR);
                        }


                    }
                }
                ucUserService.saveUserAndWeChatInfo(ucUser, register, Boolean.FALSE.equals(isOldUser(ucUser, account)));


                if (AccountTypeEnum.isPatient(account.getValue())) {
                    // 为了兼容旧数据：需要更新之前的空缺的数据
                    updatePatientMobile(ucUser.getId(), ucUser.getMobile());
                }
                return checkRoleAndBind(ucUser, account);
            } else {
                // 调用户中台获取userId
                String userId = ucUserService.getUserIdByQueryMobile(register.getMobile());

                if (CharSequenceUtil.isEmpty(userId)) {
                    userId = ucUserService.getUserIdByRegisterWxUnionIdAndMobile(register.getUnionId(), register.getMobile(), CharSequenceUtil.EMPTY);
                } else {
                    log.info("手机号：{}， unionId：{}，已在用户中台存在，用户ID：{}", register.getMobile(), register.getUnionId(), userId);
                }

                if (CharSequenceUtil.isEmpty(userId)) {
                    return Result.failed(RegisterResultEnum.USER_REGISTER_FAILED);
                }

                ucUser = initUserByRegisterAndId(register, Long.parseLong(userId));
                // 保存用户信息
                ucUserService.saveUserAndWeChatInfo(ucUser, register, true);

                return bindRoleAndInitData(ucUser, account,register.getWorkOrderType(), account.isNeedEmAccount(), null);
            }
        }
    }

    @Override
    @Transactional
    public Result<UcUserEntity> silentRegisterAliPay(Register register) {
        /**
         * 考虑以下几种情况：
         * 1、未注册微信和支付宝时（uc_user表和uc_patient_account_type_info都没有数据） 注册微信和支付宝的情况
         * 2、注册了微信后（uc_user表和uc_patient_account_type_info都一条数据） -- >  注册支付宝
         * 3、注册了支付宝后（uc_user表和uc_patient_account_type_info都一条数据） -- > 注册支付宝
         * 4、注册了微信后（uc_user表和uc_patient_account_type_info都一条数据） -- >  注册微信
         * 5、注册了支付宝后（uc_user表和uc_patient_account_type_info都一条数据） -- > 注册微信
         */
        checkAliPayRegisterParam(register);
        String aliPayUserId = register.getAliPayUserId();
        // 根据支付宝id查询记录  根据手机号查询记录
        UcUserEntity ucUser = ucUserService.selectByMobile(register.getMobile());
        // UcPatientAccountTypeInfoEntity entity = ucPatientAccountTypeInfoService.getOneByAliPayId(aliPayUserId);
        if (!AccountUtil.existsUser(ucUser, AccountTypeEnum.PATIENT.getValue())) {
            /**
             * 处理没有患者账号数据时
             */
            log.info("silentRegisterAliPay 处理没有患者账号数据时 register={}, ucUser={}", register, ucUser);
            Result<UcUserEntity> result = handleNewUser(register, ucUser);
            if (!result.isSuccess()) {
                return result;
            }
            ucUser = result.getData();
            // 1、未注册微信和支付宝时（uc_user表和uc_patient_account_type_info都没有数据） 注册微信和支付宝的情况
            // AssertUtils.notTrue(entity != null, "账号数据异常,缺少患者uc_user表数据, aliPayUserId=" + aliPayUserId);
        } else {
            /**
             * 处理有患者账号数据时
             */
            List<UcPatientAccountTypeInfoEntity> list = ucPatientAccountTypeInfoService.listByUcUserId(ucUser.getId());
            log.info("silentRegisterAliPay 处理有患者账号数据时 register={}, ucPatientAccountTypeInfoList={}", register, list);
            if (CollectionUtil.isEmpty(list)) {
                // 为空时是异常情况：ucUser有数据 uc_patient_account_type_info没有数据 (需要兼容微信未迁移数据  单独处理union不为空的情况)
                AssertUtils.notTrue(StringUtils.isEmpty(ucUser.getUnionId()), "账号数据异常,缺少uc_patient_account_type_info表数据, ucUserId=" + ucUser.getId());

                ucPatientAccountTypeInfoService.saveUcPatientAccountTypeInfo(aliPayUserId, ucUser.getId(), PatientConstant.PATIENT_ACCOUNT_TYPE_ALIPAY);
                log.info("自动修复补充保存微信迁移数据到uc_patient_account_type_info表, ucUserId={}", ucUser.getId());
                ucPatientAccountTypeInfoService.saveUcPatientAccountTypeInfo(ucUser.getUnionId(), ucUser.getId(), PatientConstant.PATIENT_ACCOUNT_TYPE_WECHAT);

            } else {
                /**
                 * 正常情况： ucUser有数据 uc_patient_account_type_info也会有数据
                 */
                // 筛选支付宝的数据：1.大于1时数据异常  2.等于1时（支付宝id匹配不处理 不匹配数据则异常）  3.等于0时插入一条支付宝数据
                List<UcPatientAccountTypeInfoEntity> entities = list.stream()
                        .filter(i -> PatientConstant.PATIENT_ACCOUNT_TYPE_ALIPAY.equals(i.getAccountType()))
                        .collect(Collectors.toList());

                // 处理筛选支付宝数据为空时：插入一条数据
                if (CollectionUtil.isEmpty(entities)) {
                    ucPatientAccountTypeInfoService.saveUcPatientAccountTypeInfo(aliPayUserId, ucUser.getId(), PatientConstant.PATIENT_ACCOUNT_TYPE_ALIPAY);
                }

                // 处理筛选支付宝数据为1时：校验数据: 匹配时不处理  不匹配时抛异常
                AssertUtils.notTrue(entities.size() == 1 && !aliPayUserId.equals(entities.get(0).getPlatformId()),
                        "账号数据异常,已绑定其他支付宝账号, ucUserId=" + ucUser.getId() + ",aliPayUserId=" + aliPayUserId);

                // 处理筛选支付宝数据>1时：数据异常
                AssertUtils.notTrue(entities.size() > 1, "账号数据异常,多条支付宝数据, ucUserId=" + ucUser.getId());
            }
        }
        return Result.success(ucUser);
    }

    private Result<UcUserEntity> handleNewUser(Register register, UcUserEntity ucUser) {
        // ucUser为空时需要插入一条数据， 不为空时需要更新，但是暂时无数据可更新，所以不需要处理
        boolean createFlag = ucUser == null;
        if (createFlag) {
            // 调用户中台获取userId
            String ucUserId = getUcUserId(register.getMobile(), register.getAliPayUserId());
            if (CharSequenceUtil.isEmpty(ucUserId)) {
                return Result.failed(RegisterResultEnum.USER_REGISTER_FAILED);
            }

            ucUser = initUserByRegisterAndId(register, Long.parseLong(ucUserId));
            ucUserService.save(ucUser);
        }
        // 插入患者数据  暂时获取不到支付宝数据 也不需要处理
        ucPatientAccountTypeInfoService.saveUcPatientAccountTypeInfo(register.getAliPayUserId(), ucUser.getId(), PatientConstant.PATIENT_ACCOUNT_TYPE_ALIPAY);

        return bindRoleAndInitData(ucUser, AccountTypeEnum.PATIENT, register.getWorkOrderType(), true, UcUserSourceEnum.ALIPAY_SOURCE);
    }

    private String getUcUserId(String mobile, String aliPayUserId) {
        // 先根据手机号查  查到了返回  查不到注册
        String ucUserId = ucUserService.getUserIdByQueryMobile(mobile);
        if (StringUtils.isEmpty(ucUserId)) {
            ucUserId = ucUserService.getUserIdByRegisterAliPayIdAndMobile(aliPayUserId, mobile, CharSequenceUtil.EMPTY);
        }
        return ucUserId;
    }

    private void checkAliPayRegisterParam(Register register) {
        AssertUtils.notTrue(StringUtils.isEmpty(register.getAliPayUserId()) || StringUtils.isEmpty(register.getMobile()),
                ServerErrorCodeEnum.PARAM_ERROR.getCode(), ServerErrorCodeEnum.PARAM_ERROR.getMessage());
    }

    @Override
    public boolean workOrderType() {
        try {
            List<DaDoctorAssistantEntity>  entities =   daDoctorAssistantService.selectByUcType();
            log.info("批量新增医助工单池历史数据:entities{}",entities);
            if (entities != null && entities.size()>0){
                for (DaDoctorAssistantEntity user:entities){
                    assistantTypeService.saveAssistantType(user);
                }
            }
        }catch (Exception e){
            log.error("批量新增医助工单池历史数据错误：{}",e.getMessage());
            return false;
        }
        return true;
    }

    public Result<UcUserEntity> bindRoleAndInitData(UcUserEntity ucUser, AccountTypeEnum account)  {
      return bindRoleAndInitData(ucUser, account,DaDoctorAssistantTypeEntity.WORK_TYPE_ASS, account.isNeedEmAccount(), null);
    }


    public Result<UcUserEntity> bindRoleAndInitData(UcUserEntity ucUser, AccountTypeEnum account,Integer workOrderType, boolean needRegisterEm, UcUserSourceEnum ucUserSource) {
        // 未生成角色认为是新用户
        ucUser.setNewRoleUser(true);

        // 注册环信
        if (Boolean.TRUE.equals(needRegisterEm)) {
            ucUserService.registerEM(ucUser, account);
        }

        ucUserRoleService.save(UcUserRoleEntity.builder().roleId(account.getLongValue())
                .userId(ucUser.getId())
                .createdBy(GlobalConstant.ADMIN)
                .createdAt(LocalDateTime.now())
                .delFlag(DelFlagEnum.NO.getValue())
                .build());

        // 根据不同账号类型初始化不同的角色信息
        Result<Void> result = registerInitDataFactory.getServiceByAccountType(account.getValue()).initData(ucUser);
        if (result.isSuccess()) {
            // 当前版本只有患者需要记录用户来源
            if (AccountTypeEnum.isPatient(account.getValue())) {
                ucUserSourceService.asyncSaveSourceInfo(ucUser, AccountTypeEnum.PATIENT.getValue(), ucUserSource);
            }
            //医助需要更新工单池状态
            if (AccountTypeEnum.isDoctorAssistant(account.getValue())){
                log.info("医助需要更新工单池状态:{}",account.getValue());
                assistantTypeService.saveAssistantType(ucUser.getId(),workOrderType);
            }

            registerProducer.sendBaseSalesRequest(UserMessage.builder().ucUserId(ucUser.getId()).roleId(account.getValue()).build());

            return Result.success(ucUser);
        } else {
            log.error("用户ID：{}，初始化{}账号失败，失败原因：{}", ucUser.getId(), account.getDescription(), result.getMsg());
            throw new BusinessException(result.getMsg());
        }

    }

    // 兼容旧数据需更新patient表的手机
    private Result<Void> updatePatientMobile(Long ucUserId, String mobile) {
        if (null != ucUserId) {
            List<PatientEntity> list = patientService.selectByUcUserId(ucUserId);
            list.forEach(patient -> {
                patient.setPhone(mobile);
                patientService.saveOrUpdate(patient);
            });
        }
        return Result.success();
    }

    /**
     * 如果角色不存在则绑定初始化数据，反之直接返回
     *
     * @param ucUser
     * @param account
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public Result<UcUserEntity> checkRoleAndBind(UcUserEntity ucUser, AccountTypeEnum account) {
        if (isOldUser(ucUser, account)) {
            return Result.success(ucUser);
        } else {
            return bindRoleAndInitData(ucUser, account,DaDoctorAssistantTypeEntity.WORK_TYPE_ASS, account.isNeedEmAccount(), null);
        }
    }

    private boolean isOldUser(UcUserEntity ucUser, AccountTypeEnum account) {
        List<String> roleList = ucUser.getUcRoleList().stream().map(UcRoleEntity::getRoleName).collect(Collectors.toList());
        return roleList.contains(account.getDescription());
    }


    /**
     * 校验用户中台注册结果，并注册
     *
     * @param userIdStr
     * @param register
     * @param account
     * @return
     */
    public Result<UcUserEntity> validateUserCenterRegister(String userIdStr, Register register, AccountTypeEnum account) {
        if (CharSequenceUtil.isEmpty(userIdStr)) {
            return Result.failed(RegisterResultEnum.USER_REGISTER_FAILED);
        }
        long userId = Long.parseLong(userIdStr);

        UcUserEntity ucUser = initUserByRegisterAndId(register, userId);
        // 用户中心注册和环信注册
        ucUserService.saveOrUpdate(ucUser);
        return bindRoleAndInitData(ucUser, account,register.getWorkOrderType(), account.isNeedEmAccount(), null);
    }

    /**
     * 仅在新用户注册时初始化
     *
     * @param register
     * @return
     */
    private static UcUserEntity initUserByRegisterAndId(Register register, Long userId) {
        return UcUserEntity
                .builder()
                .id(userId)
                .erpId(Optional.ofNullable(register).map(Register::getErpId).orElse(null))
                .mobile(Optional.ofNullable(register).map(Register::getMobile).orElse(null))
                .realName(Optional.ofNullable(register).map(Register::getRealName).orElse(CharSequenceUtil.EMPTY))
                .pwd(Optional.ofNullable(register).map(Register::getPwd).orElse(CharSequenceUtil.EMPTY))
                .salt(Optional.ofNullable(register).map(Register::getSalt).orElse(CharSequenceUtil.EMPTY))
                .unionId(Optional.ofNullable(register).map(Register::getUnionId).orElse(null))
                .accountStatus(AccountStatusEnum.ENABLE.getValue())
                .companyId(Optional.ofNullable(register).map(Register::getCompanyId).orElse(0L))
                .username(Optional.ofNullable(register).map(Register::getUsername).orElse(CharSequenceUtil.EMPTY))
                .password(Optional.ofNullable(register).map(Register::getPassword).orElse(CharSequenceUtil.EMPTY))
                .delFlag(DelFlagEnum.NO.getValue())
                .createdAt(DateUtil.date())
                .createdBy(GlobalConstant.ADMIN.intValue()).build();
    }


}
