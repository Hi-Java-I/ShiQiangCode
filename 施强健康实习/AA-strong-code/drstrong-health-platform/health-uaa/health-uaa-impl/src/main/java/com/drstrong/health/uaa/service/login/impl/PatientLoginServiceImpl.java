package com.drstrong.health.uaa.service.login.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.MD5;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alipay.api.response.AlipaySystemOauthTokenResponse;
import com.drstrong.health.common.constant.SessionConstants;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.mq.LoginMedicalGuideMqMsg;
import com.drstrong.health.common.request.bd.PatientCommonHandleReq;
import com.drstrong.health.common.vo.AmrRelationPrescriptionVO;
import com.drstrong.health.satoken.at.StpPatientUtil;
import com.drstrong.health.uaa.domain.UcUser;
import com.drstrong.health.uaa.domain.login.Login;
import com.drstrong.health.uaa.domain.login.LoginResult;
import com.drstrong.health.uaa.enumeration.LoginResultEnum;
import com.drstrong.health.uaa.feign.plus.RecomFeignPlus;
import com.drstrong.health.uaa.feign.plus.UcUserSourceFacadePlus;
import com.drstrong.health.uaa.mq.LoginMedicalGuideProducer;
import com.drstrong.health.uaa.mq.handler.MqMessageHandler;
import com.drstrong.health.uaa.service.IUcLoginInfoService;
import com.drstrong.health.uaa.service.IUcUserService;
import com.drstrong.health.uaa.service.alipay.IAliPayApiService;
import com.drstrong.health.uaa.service.login.ILoginService;
import com.drstrong.health.uaa.service.login.base.BaseLoginFactory;
import com.drstrong.health.uaa.service.wechat.IWeChatApiService;
import com.drstrong.health.uaa.utils.AccountUtil;
import com.drstrong.health.uaa.utils.DecryptUtil;
import com.drstrong.health.uaa.wechat.result.BaseResult;
import com.drstrong.health.uaa.wechat.result.Code2Session;
import com.drstrong.health.uaa.wechat.result.WeChatAccessToken;
import com.drstrong.health.uaa.wechat.result.WeChatUserInfo;
import com.drstrong.health.user.api.RegisterFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.api.WeChatFacade;
import com.drstrong.health.user.dto.WeChatUserInfoDTO;
import com.drstrong.health.user.dto.request.register.AliPayRegisterRequest;
import com.drstrong.health.user.dto.request.register.WechatRegisterRequest;
import com.drstrong.health.user.dto.response.UcScanRecordResponse;
import com.drstrong.health.user.dto.response.UcUserResponse;
import com.drstrong.health.user.enums.AccountStatusEnum;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import com.drstrong.health.user.vo.WeChatUserInfoVO;
import com.drstrong.health.user.vo.WxMaJscode2SessionResultVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Slf4j
public class PatientLoginServiceImpl implements ILoginService {
    @Autowired
    private BaseLoginFactory baseLoginFactory;

    @Autowired
    private IUcUserService userService;

    @Resource
    private RegisterFacade registerFacade;

    @Autowired
    private IUcLoginInfoService ucLoginInfoService;

    @Autowired
    private IWeChatApiService weChatApiService;

    @Autowired
    private IAliPayApiService aliPayApiService;

    @Resource
    private UcUserFacade ucUserFacade;

    @Autowired
    private WeChatFacade weChatFacade;

    @Autowired
    private LoginMedicalGuideProducer loginMedicalGuideProducer;

    @Resource
    UcUserSourceFacadePlus ucUserSourceFacadePlus;

    @Resource
    private RecomFeignPlus recomFeignPlus;

    @Value("#{'${uaa.do.not.create.patient.chat.group.list:120,124,125}'.split(',')}")
    private List<String> patientChatGroupList;

    private static final List<Integer> SOURCE_LIST = Arrays.asList(UcUserSourceEnum.WECHAT_DOCTOR_CODE.getValue(),
            UcUserSourceEnum.WECHAT_BD_PAYMENT_DOCTOR_CODE.getValue(),
            UcUserSourceEnum.BD_PAYMENT_LINK.getValue(),
            UcUserSourceEnum.PATIENT_MEDICATION_ADVICE_DETAIL_CODE.getValue(),
            UcUserSourceEnum.PATIENT_MEDICATION_ADVICE_LINK.getValue(),
            UcUserSourceEnum.PATIENT_MEDICATION_ADVICE_WEIXIN_SHARE.getValue()
    );

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<LoginResult> byAliPayMobile(Login login) {
        log.info("/uaa/login/alipay/mobile byAliPayMobile 支付宝登录开始：param login={}", login);
        AlipaySystemOauthTokenResponse oauthTokenResponse = aliPayApiService.getOauthToken(login.getCode()).getData();

        if (null == oauthTokenResponse || StringUtils.isEmpty(oauthTokenResponse.getAccessToken())) {
            log.error("获取支付宝accessToken失败:OauthTokenResponse={}", oauthTokenResponse);
            return Result.failed(LoginResultEnum.FAIL_GET_ALIPAY_INFO);
        }

        // 判断是否是支付宝手机
        String encryptedData = login.getEncryptedData();
        if (CharSequenceUtil.isNotEmpty(encryptedData)) {
            // 解密支付宝信息
            Result<String> result = aliPayApiService.decryptMobile(encryptedData);
            if (!result.isSuccess() || StringUtils.isEmpty(result.getData())) {
                return Result.failed(LoginResultEnum.FAIL_DECRYPT);
            }

            login.setMobile(result.getData());
            log.info("用户支付宝手机登录，用户提供手机号：{}", result.getData());
            // 支付宝手机不需要校验验证码
            login.setAliPayPhone(true);
        }

        // 校验手机号合规
        Result<Void> baseResult = baseLoginFactory.getServiceByLoginType(login.getLoginType()).process(login);
        if (!baseResult.isSuccess()) {
            return Result.failed(baseResult.getMsg());
        }

        UcUser ucUser = userService.selectByMobile(login.getMobile());
        // 如果用户不存在就注册
        if (Boolean.FALSE.equals(AccountUtil.existsUser(ucUser, login.getAccountType()))) {
            AliPayRegisterRequest aliPayRegisterRequest = new AliPayRegisterRequest();
            aliPayRegisterRequest.setMobile(login.getMobile());
            aliPayRegisterRequest.setAccountType(login.getAccountType());
            aliPayRegisterRequest.setPlatformType(login.getPlatformType());
            aliPayRegisterRequest.setAliPayUserId(oauthTokenResponse.getUserId());
            Result<UcUserResponse> registerResult = registerFacade.alipay(aliPayRegisterRequest);

            if (registerResult.isSuccess()) {
                ucUser = BeanUtil.toBean(registerResult.getData(), UcUser.class);
            } else {
                return Result.failed(registerResult.getMsg());
            }
        }
        bindAliPayUserId(oauthTokenResponse.getUserId(), ucUser);
        return login(ucUser, login, oauthTokenResponse.getUserId(), SessionConstants.CURRENT_ALIPAY_ID);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<LoginResult> byWeChatMobile(Login login) {
        Code2Session data = weChatApiService.getWeChatAppletAuthorizeAccessToken(login.getCode()).getData();

        if (null == data || CharSequenceUtil.isEmpty(data.getOpenId())) {
            log.error("获取微信信息失败:{}", Optional.ofNullable(data).map(BaseResult::getErrmsg).orElse(CharSequenceUtil.EMPTY));
            return Result.failed(LoginResultEnum.FAIL_GET_WECHAT_INFO);
        }

        // 判断是否是微信手机
        if (CharSequenceUtil.isNotEmpty(login.getEncryptedData())) {
            // 解密微信信息
            log.info("微信手机解密参数：EncryptedDate：{}， SessionKey：{}， Iv：{}", login.getEncryptedData(), data.getSessionKey(), login.getIv());
            String decryptWXAppletInfo = DecryptUtil.decryptData(login.getEncryptedData(), data.getSessionKey(), login.getIv());
            String phoneNumber = JSON.parseObject(decryptWXAppletInfo).get("phoneNumber").toString();
            login.setMobile(phoneNumber);

            log.info("用户微信手机登录，用户提供手机号：{},用户当前unionId:{},用户当前openId：{}", phoneNumber, data.getUnionid(), data.getOpenId());
            // 微信手机不需要校验验证码
            login.setWechatPhone(true);
        }

        Result<Void> baseResult = baseLoginFactory.getServiceByLoginType(login.getLoginType()).process(login);
        if (!baseResult.isSuccess()) {
            return Result.failed(baseResult.getMsg());
        }

        UcUser ucUser = userService.selectByMobile(login.getMobile());

        Boolean newUser = Objects.isNull(ucUser);

        // 如果用户不存在就注册
        if (Boolean.FALSE.equals(AccountUtil.existsUser(ucUser, login.getAccountType()))) {
            WechatRegisterRequest wechatRegisterRequest = new WechatRegisterRequest();
            wechatRegisterRequest.setUnionId(data.getUnionid());
            wechatRegisterRequest.setMobile(login.getMobile());
            wechatRegisterRequest.setAccountType(login.getAccountType());
            wechatRegisterRequest.setPlatformType(login.getPlatformType());
            wechatRegisterRequest.setOpenId(data.getOpenId());
            Result<UcUserResponse> registerResult = registerFacade.wechat(wechatRegisterRequest);

            if (registerResult.isSuccess()) {
                ucUser = BeanUtil.toBean(registerResult.getData(), UcUser.class);
            } else {
                return Result.failed(registerResult.getMsg());
            }
        }

        // 职业女性项目扫码来源的新患者,不能生成导诊工单,其余扫码来源的走之前的老逻辑,发送 MQ 导诊处理
        List<Integer> patientChatGroupIdList = patientChatGroupList.stream().filter(Objects::nonNull).map(String::trim).filter(s -> !s.isEmpty()).map(Integer::valueOf).collect(Collectors.toList());
        UcScanRecordResponse ucScanRecordResponse = ucUserSourceFacadePlus.queryLastScanListRecord(data.getUnionid(), patientChatGroupIdList);
        if (Objects.nonNull(ucScanRecordResponse) && Objects.nonNull(ucScanRecordResponse.getUserSource()) && patientChatGroupList.contains(ucScanRecordResponse.getUserSource().toString())) {
            log.info("当前患者通过职业女性项目或更年期等项目扫码注册登录,不触发导诊处理,当前患者的unionId为:{},手机号为:{} patientChatGroupList：{} userSource:{}", data.getUnionid(), login.getMobile(), patientChatGroupList, ucScanRecordResponse.getUserSource());
        } else {
            //发送MQ导诊处理
            loginMedicalGuideProducer.send(LoginMedicalGuideMqMsg.builder().ucPatientId(ucUser.getId()).build());
        }

        //陪诊处理
        accompanyDeal(login, data, ucUser, newUser);

        bindUnionId(data.getOpenId(), data.getUnionid(), ucUser);
        return login(ucUser, login, data.getOpenId(), SessionConstants.CURRENT_OPEN_ID);
    }

    private void accompanyDeal(Login login, Code2Session data, UcUser ucUser, Boolean newUser) {

        //陪诊处理
        bindAccompanyDeal(login, data, ucUser);

        //查询扫码记录走认领逻辑
//        receiveDeal(login, data, ucUser);

        //特殊场景处理 新患者扫描患者端医生二维码,老患者在微信回调的时候已经处理
        specialDeal(login, data, ucUser, newUser);
    }

    private void specialDeal(Login login, Code2Session data, UcUser ucUser, Boolean newUser) {
        if (Boolean.TRUE.equals(newUser)) {
            List<UcScanRecordResponse> ucScanRecordResponses = ucUserSourceFacadePlus.queryTodayScanRecord(data.getUnionid());
            UcScanRecordResponse ucScanRecordResponse = ucScanRecordResponses.stream()
                    .filter(r -> Objects.equals(r.getUserSource(), UcUserSourceEnum.WECHAT_PATIENT_DOCTOR_CODE.getValue()))
                    .findFirst()
                    .orElse(null);
            log.info("新患者扫码记录,特殊场景处理:{}", JSONObject.toJSON(ucScanRecordResponse));
            if (Objects.nonNull(ucScanRecordResponse)) {
                //bd陪诊来源 公共处理
                PatientCommonHandleReq req = new PatientCommonHandleReq();
                req.setPhone(login.getMobile());
                req.setPatientUcUserId(ucUser.getId());
                req.setScanTime(ucScanRecordResponse.getScanTime());
                req.setSource(ucScanRecordResponse.getUserSource());
                req.setDoctorUcId(ucScanRecordResponse.getDoctorUcId());
                ucUserSourceFacadePlus.patientCommonHandle(req);
            }
        }
    }

    private void receiveDeal(Login login, Code2Session data, UcUser ucUser) {
        log.info("查询患者接收的扫码来源的参数为unionid:{},sourceList:{}", data.getUnionid(), SOURCE_LIST);
        List<UcScanRecordResponse> scanRecordResponses = ucUserSourceFacadePlus.queryReceiveScanRecordList(data.getUnionid(), SOURCE_LIST);
        if (CollUtil.isNotEmpty(scanRecordResponses)) {
            List<String> prescriptionSns = scanRecordResponses.stream()
                    .map(UcScanRecordResponse::getRemarks)
                    .filter(StrUtil::isNotEmpty)
                    .collect(Collectors.toList());
            List<AmrRelationPrescriptionVO> amrListByPrescriptionSns = recomFeignPlus.getAmrListByPrescriptionSns(prescriptionSns);
            //过滤掉已认领的
            List<String> noReceivePrescriptionSns = amrListByPrescriptionSns.stream()
                    .filter(i -> Objects.nonNull(i.getReceiveState()))
                    .filter(i -> i.getReceiveState() == 0)
                    .map(AmrRelationPrescriptionVO::getPrescriptionSn)
                    .collect(Collectors.toList());
            //只处理未认领处方
            log.info("当前扫码来源处方未认领的处方sn为:{}", noReceivePrescriptionSns);
            scanRecordResponses.stream()
                    .filter(record -> noReceivePrescriptionSns.contains(record.getRemarks()))
                    .forEach(record -> {
                        PatientCommonHandleReq req = new PatientCommonHandleReq();
                        req.setPhone(login.getMobile());
                        req.setPatientUcUserId(ucUser.getId());
                        req.setScanTime(record.getScanTime());
                        req.setSource(record.getUserSource());
                        req.setDoctorUcId(record.getDoctorUcId());
                        req.setPrescriptionSn(record.getRemarks());
                        ucUserSourceFacadePlus.patientCommonHandle(req);
                    });
        }
    }

    private void bindAccompanyDeal(Login login, Code2Session data, UcUser ucUser) {
        UcScanRecordResponse lastScanRecord = ucUserSourceFacadePlus.queryLastScanRecord(data.getUnionid(), null);
        log.info("查询患者扫码来源,lastScanRecord:{}", JSONObject.toJSONString(lastScanRecord));
        if (Objects.nonNull(lastScanRecord) &&
                (Objects.equals(lastScanRecord.getUserSource(), UcUserSourceEnum.WECHAT_BD_ACCOMPANY_DOCTOR_CODE.getValue()) ||
                        Objects.equals(lastScanRecord.getUserSource(), UcUserSourceEnum.BD_SMS_REGISTER_LINK.getValue()) ||
                        Objects.equals(lastScanRecord.getUserSource(), UcUserSourceEnum.WECHAT_DOCTOR_CODE.getValue()) ||
                        Objects.equals(lastScanRecord.getUserSource(), UcUserSourceEnum.WECHAT_PATIENT_DOCTOR_CODE.getValue())
                )) {
            //bd陪诊来源 公共处理
            PatientCommonHandleReq req = new PatientCommonHandleReq();
            req.setPhone(login.getMobile());
            req.setPatientUcUserId(ucUser.getId());
            req.setScanTime(lastScanRecord.getScanTime());
            req.setSource(lastScanRecord.getUserSource());
            req.setDoctorUcId(lastScanRecord.getDoctorUcId());
            ucUserSourceFacadePlus.patientCommonHandle(req);
        }
    }

    /**
     * 由于当前版本医生的二维码为公众号的二维码，关注医生的唯一途径是扫微信公众号的码，因此小程序的账号必须强制绑定微信
     *
     * @param login
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<LoginResult> byMobile(Login login) {
        Result<Void> baseResult = baseLoginFactory.getServiceByLoginType(login.getLoginType()).process(login);
        WxMaJscode2SessionResultVO data = weChatFacade.code2session(login.getCode()).getData();
        if (baseResult.isSuccess()) {
            UcUser ucUser = userService.selectByMobile(login.getMobile());

            // 如果不存在则注册
            if (Boolean.FALSE.equals(AccountUtil.existsUser(ucUser, login.getAccountType()))) {
//                MobileRegisterRequest request = new MobileRegisterRequest();
//                request.setMobile(login.getMobile());
//                request.setAccountType(login.getAccountType());
//                request.setPlatformType(login.getPlatformType());
//                request.setCode(login.getCode());
//                Result<UcUserResponse> registerResult = registerFacade.mobile(request);

                WechatRegisterRequest wechatRegisterRequest = new WechatRegisterRequest();
                wechatRegisterRequest.setUnionId(data.getUnionid());
                wechatRegisterRequest.setMobile(login.getMobile());
                wechatRegisterRequest.setAccountType(login.getAccountType());
                wechatRegisterRequest.setPlatformType(login.getPlatformType());
                wechatRegisterRequest.setOpenId(data.getOpenid());
                Result<UcUserResponse> registerResult = registerFacade.wechat(wechatRegisterRequest);


                if (registerResult.isSuccess()) {
                    ucUser = BeanUtil.toBean(registerResult.getData(), UcUser.class);
                } else {
                    return Result.failed(registerResult.getMsg());
                }
            }

            // 校验是否绑定了unionId
            bindUnionId(data.getOpenid(), data.getUnionid(), ucUser);
            return login(ucUser, login, data.getOpenid(), SessionConstants.CURRENT_OPEN_ID);
        } else {
            return Result.failed(baseResult.getMsg());
        }
    }

    public void bindUnionId(String openId, String unionId, UcUser ucUser) {
        if (CharSequenceUtil.isEmpty(ucUser.getUnionId())) {
            Result<Void> result = ucUserFacade.bindUnionId(openId, unionId, ucUser.getId());
            if (Boolean.FALSE.equals(result.isSuccess())) {
                throw new BusinessException(result.getCode(), result.getMsg());
            }
        }
    }

    private void bindAliPayUserId(String userId, UcUser ucUser) {
        // 远程接口需要做幂等性处理 绑定过的不需要再绑定
        Result<Void> result = ucUserFacade.bindAliPayUserId(userId, ucUser.getId());
        if (Boolean.FALSE.equals(result.isSuccess())) {
            throw new BusinessException(result.getCode(), result.getMsg());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<LoginResult> byWeChatAuth(Login login) {
        Result<WeChatAccessToken> appAuthorizeAccessToken = weChatApiService.getAppAuthorizeAccessToken(login.getCode());

        WeChatAccessToken accessToken = appAuthorizeAccessToken.getData();

        if (appAuthorizeAccessToken.isSuccess() && null != accessToken) {
            String unionId = appAuthorizeAccessToken.getData().getUnionid();

            Result<WeChatUserInfo> appUserInfo = weChatApiService.getAppUserInfo(accessToken.getAccessToken(), accessToken.getOpenId());
            WeChatUserInfo data = appUserInfo.getData();
            String md5code = MD5.create().digestHex(login.getCode());

            WeChatUserInfoDTO weChatUserInfoDTO = BeanUtil.toBean(data, WeChatUserInfoDTO.class);
            weChatUserInfoDTO.setAuthCode(md5code);
            ucUserFacade.setWechatUserInfo(weChatUserInfoDTO);

            UcUser ucUser = userService.selectByUnionId(unionId);
            // 如果用户存在 todo
            if (AccountUtil.existsUser(ucUser, login.getAccountType()) && CharSequenceUtil.isNotEmpty(ucUser.getMobile())) {
                // 且用户已经绑定了手机
                return login(ucUser, login, accessToken.getOpenId(), SessionConstants.CURRENT_OPEN_ID);
            }
            return Result.failed(new LoginResult(CharSequenceUtil.EMPTY
                    , CharSequenceUtil.isEmpty(Optional.ofNullable(ucUser).map(UcUser::getPwd).orElse(CharSequenceUtil.EMPTY))
                    , CharSequenceUtil.isEmpty(Optional.ofNullable(ucUser).map(UcUser::getMobile).orElse(CharSequenceUtil.EMPTY))
                    , md5code, null));
        } else {
            return Result.failed(appAuthorizeAccessToken.getMsg());
        }
    }

    @Override
    public Result<LoginResult> byWeChatBind(Login login) {
        // 首先校验手机验证码是否正确
        Result<Void> result = baseLoginFactory.getServiceByLoginType(login.getLoginType()).process(login);

        // 成功的话根据code获取用户信息
        if (result.isSuccess()) {
            Result<WeChatUserInfoVO> wechatUserInfoVO = ucUserFacade.getWechatUserInfo(login.getAuthCode());
            WeChatUserInfoVO wechatUserInfo = wechatUserInfoVO.getData();
            if (null == wechatUserInfo) {
                return Result.failed(LoginResultEnum.FAIL_GET_WECHAT_INFO);
            }

            UcUser ucUser = userService.selectByMobileAndUnion(login.getMobile(), wechatUserInfo.getUnionId());
            // 如果用户已经存在且已经绑定了手机号
            if (Boolean.FALSE.equals(AccountUtil.existsUser(ucUser, login.getAccountType()))) {
                // 如果用户不存在，构建注册对象
                WechatRegisterRequest wechatRegisterRequest = new WechatRegisterRequest();
                wechatRegisterRequest.setMobile(login.getMobile());
                wechatRegisterRequest.setAccountType(login.getAccountType());
                wechatRegisterRequest.setPlatformType(login.getPlatformType());
                wechatRegisterRequest.setAuthCode(login.getAuthCode());
                Result<UcUserResponse> registerResult = registerFacade.wechat(wechatRegisterRequest);

                if (registerResult.isSuccess()) {
                    ucUser = BeanUtil.toBean(registerResult.getData(), UcUser.class);
                } else {
                    return Result.failed(registerResult.getMsg());
                }
            }
            return login(ucUser, login, wechatUserInfo.getOpenId(), SessionConstants.CURRENT_OPEN_ID);
        } else {
            return Result.failed(result.getMsg());
        }
    }

    @Override
    public Result<Void> logout() {
        StpPatientUtil.logout();
        return Result.success();
    }

    @Override
    public Result<Void> logoutByLoginId(Long ucUserId) {
        Ensure.that(ucUserId).isNotNull().orThrowParameterException("ucUserId不能为空");
        StpPatientUtil.logoutByLoginId(ucUserId);
        return Result.success();
    }

    @Override
    public Result<Void> batchLogoutByLoginId(List<Long> ucUserIds) {
        if (CollUtil.isNotEmpty(ucUserIds)) {
            ucUserIds.forEach(StpPatientUtil::logoutByLoginId);
        }
        return Result.success();
    }

    private Result<LoginResult> login(UcUser ucUser, Login login, String openId, String sessionType) {
        if (AccountStatusEnum.isDisable(ucUser.getAccountStatus())) {
            return Result.failed(LoginResultEnum.ACCOUNT_DISABLED);
        }

        if (DelFlagEnum.isYes(ucUser.getDelFlag())) {
            return Result.failed(LoginResultEnum.ACCOUNT_NOT_EXISTS);
        }

        // 异步保存登录信息
        ucLoginInfoService.asyncSave(ucUser.getId(), login);

        // 异步保存用户协议结果
        userService.asyncSaveUserAgreementResult(ucUser.getId(), AccountTypeEnum.PATIENT.getValue());

        return Result.success(new LoginResult(tokenGenerator(ucUser.getId(), openId, sessionType),
                CharSequenceUtil.isEmpty(ucUser.getPwd()),
                CharSequenceUtil.isEmpty(ucUser.getMobile()),
                ucUser.getId(),
                ucUser.isNewRoleUser()));
    }

    private String tokenGenerator(Long userId, String sessionValue, String sessionType) {
        // 生成token
        StpPatientUtil.login(userId);

        if (StringUtils.isEmpty(sessionType)) {
            sessionType = SessionConstants.CURRENT_OPEN_ID;
        }
        StpPatientUtil.getSession().set(sessionType, sessionValue);
        // setSession(sessionType, sessionValue);
        return StpPatientUtil.getTokenValue();
    }
}
