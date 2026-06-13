package com.naiterui.ehp.bs.doctor.controller;

import cn.hutool.core.text.CharSequenceUtil;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.NoticeTypeEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.SendAppNoticeReq;
import com.drstrong.health.uaa.api.LoginFacade;
import com.drstrong.health.user.dto.request.activity.ActivityJoinRequest;
import com.drstrong.health.user.dto.response.activity.ActivityManageInfoResponse;
import com.drstrong.health.user.enums.ActivityEnum;
import com.naiterui.ehp.bp.bo.doctor.LoginParamBO;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.Login;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.utils.biz.NameUtils;
import com.naiterui.ehp.bp.utils.encypt.DESPlus;
import com.naiterui.ehp.bp.utils.encypt.RSAUtil;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.doctor.domain.BsUserInfo;
import com.naiterui.ehp.bs.doctor.dto.activity.ActivityMindBodyDTO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.remote.pro.UcUserFacadePlus;
import com.naiterui.ehp.bs.doctor.service.AppNoticeBoardService;
import com.naiterui.ehp.bs.doctor.service.DrAuthorizeSignService;
import com.naiterui.ehp.bs.doctor.service.IDoctorService;
import com.naiterui.ehp.bs.doctor.service.ILoginService;
import com.naiterui.ehp.bs.doctor.utils.*;
import com.naiterui.ehp.bs.doctor.utils.SMSUtil.Template;
import com.naiterui.ehp.bs.doctor.vo.LoginVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.*;

/**
 * @version 2015年6月21日 上午11:36:54 by chenlin
 * @Description 登陆控制类
 */
@Controller
@RequestMapping(value = "/login")
@Api(value = "医生登陆相关接口", description = "医生登陆相关接口[by:王泽浩]")
public class LoginController extends BaseController {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoginController.class);

    @Autowired
    private ILoginService loginService;
    @Autowired
    private IDoctorService doctorService;
    @Autowired
    private LoginFacade loginFacade;

    @Autowired
    private UcUserFacadePlus ucUserFacadePlus;
    @Autowired
    private DrAuthorizeSignService drAuthorizeSignService;

    @Value("${working.women.projectId:4980}")
    private Long workingWomenProjectId;

    @Resource
    private AppNoticeBoardService appNoticeBoardService;


    /**
     * 验证手机号根式和非空
     * LoginController.validPhone()
     *
     * @param phoneNum
     *
     * @throws BusinessException
     * @Author chenlin
     * @Date 2016年3月25日
     * @since 1.0.0
     */
    private void validPhone(String phoneNum) throws BusinessException {
        if (phoneNum == null || "".equals(phoneNum)) {
            throw new BusinessException(ExceptionCodes.SMS_PHONE_NULL);
        }
        if (!StringUtil.isMobileNum(phoneNum)) {
            throw new BusinessException(ExceptionCodes.SMS_PHONE_ERROR);
        }
    }

    /**
     * 验证手机号获取验证码是否正确
     * LoginController.validCode()
     *
     * @param verifyCode
     * @param redisKey
     *
     * @throws BusinessException
     * @Author chenlin
     * @Date 2016年3月25日
     * @since 1.0.0
     */
    private void validCode(String verifyCode, String redisKey) throws BusinessException {
        if (verifyCode == null || "".equals(verifyCode)) {
            throw new BusinessException(ExceptionCodes.SMS_PHONE_VALID_NULL);
        }
        String cacheVerifyCode = (String) RedisUtils.get(redisKey);
        if (StringUtils.isEmpty(cacheVerifyCode)) {
            throw new BusinessException(ExceptionCodes.SMS_PHONE_VALID_ERROR);
        }
        try {
            if (!verifyCode.trim().equalsIgnoreCase(cacheVerifyCode)) {
                // 连续输入错误次数控制
                if (this.loginService.validUserOperator(redisKey)) {
                    RedisUtils.delete(redisKey);
                    throw new BusinessException(ExceptionCodes.SMS_PHONE_VALID_ERROR);
                }
                throw new BusinessException(ExceptionCodes.SMS_PHONE_VALID_ERROR);
            }
            // RedisUtils.delete(redisKey);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("从redis获取医生验证码失败,redisKey=" + redisKey);
            throw new BusinessException(ExceptionCodes.FAILED);
        }
    }

    /**
     * 验证密码非空，解密，根式正确
     * LoginController.validPwd()
     *
     * @param password
     *
     * @throws BusinessException
     * @Author chenlin
     * @Date 2016年3月25日
     * @since 1.0.0
     */
    private String validPwd(String phoneNum, String password) throws BusinessException {

        // 1.密码非空判断
        if (StringUtils.isEmpty(password)) {
            LOGGER.error("密码空，phoneNum=" + phoneNum + ",password=" + password);
            throw new BusinessException(ExceptionCodes.REGIST_PWD_NULL);
        }

        // 2.密码解密
        String pwd;
        try {
            password = password.replaceAll(" ", "+");
            pwd = RSAUtil.decryptByPrivateKey(password);
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("密码解密异常，phoneNum=" + phoneNum);
            throw new BusinessException(ExceptionCodes.FAILED);
        }

        // 3.解密后密码是否为空
        if (pwd == null || "".equals(pwd)) {
            throw new BusinessException(ExceptionCodes.REGIST_PWD_NULL);
        }

        pwd = pwd.trim();
        if (!LimitValueConfig.validateLimit(LimitValueConfig.LIMIT_PASSWORD, pwd)) {
            throw new BusinessException(ExceptionCodes.PASSWORD_UNQUALIFIED);
        }

        if (!ChackPasswordUtils.validatePassword(pwd)) {
            throw new BusinessException(ExceptionCodes.PASSWORD_UNQUALIFIED);
        }
        return pwd;
    }


    /**
     * 医生注册验证
     *
     * @param phoneNum   医生输入手机号码
     * @param verifyCode 验证码
     *
     * @return
     */
    @RequestMapping(value = "/validateRegist")
    @ResponseBody
    public String validateRegist(String phoneNum, String verifyCode) {

        try {
            // 1.判断手机号的非空和格式
            this.validPhone(phoneNum);
            // 2.判断短信验证码的非空和正确性
            String redisKey = PropertyValueConstants.PHONE_REGIST_KEY + phoneNum;
            this.validCode(verifyCode, redisKey);
            // 3. cache中记录验证成功，验证码存放10分钟
            String cacheKey = PropertyValueConstants.PHONE_VALID_REGIST_KEY + phoneNum;
            RedisUtils.set(cacheKey, "", PropertyValueConstants.SAVE_VERIFY_CODE);
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("向redis存放医生注册验证码验证通过失败,phoneNum=" + phoneNum);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
        return PublicService.returnValue(ExceptionCodes.SUCCESS);
    }

    /**
     * 医生注册
     *
     * @param phoneNum
     * @param password
     * @param invitationCode
     * @param regSource      0:渠道-非邀请注册,1:渠道-邀请注册
     *
     * @return
     */
    @RequestMapping(value = "/regist")
    @ResponseBody
    public String regist(String phoneNum, String password, String invitationCode, Integer regSource, @RequestHeader(required = false) String _p,
                         @RequestParam(required = false) String name,
                         Long repId,
                         @RequestParam(required = false) String projectCode) {
        // 1.判断手机号的非空和格式
        try {
            this.validPhone(phoneNum);
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("注册医生失败,phoneNum=" + phoneNum);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }

        // 2. 2.2.0 版本姓名格式要求 change by Gaoll 2016年3月7日
        boolean nameVerify = LimitValueConfig.validateLimit(LimitValueConfig.LIMIT_REALNAME, name);
        if (!nameVerify &&
                !(Objects.equals(projectCode, ActivityEnum.MIND_BODY.getCode())
                        || Objects.equals(projectCode, ActivityEnum.CLIMACTERIC.getCode()))) {
            LOGGER.error(" doctor login regist ERROR ; name length not allowed : name {}", name);
            return PublicService.returnValue(ExceptionCodes.INVALID_CONTENT_LENGTH);
        }
        if (StringUtils.isNotEmpty(name) && !name.trim().matches(NameUtils.VALIDATE_REGEX_NAME)) {
            LOGGER.error(" doctor login regist ERROR ; name format not allowed : name {}", name);
            return PublicService.returnValue(ExceptionCodes.EMOJI_ERROR);
        }

        // 3.判断密码的非空和格式
        String pwd = null;
        try {
            pwd = this.validPwd(phoneNum, password);
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("注册医生失败,phoneNum=" + phoneNum);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }

        // 4.判断注册验证手机是否超时
        try {
            // 注册验证通过验证判断
            String cacheKey = PropertyValueConstants.PHONE_VALID_REGIST_KEY + phoneNum;
            if (!RedisUtils.existsKey(cacheKey)) {
                return PublicService.returnValue(ExceptionCodes.SMS_PHONE_VALID_FAIL);
            }
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("从redis获取注册医生验证码失败,phoneNum=" + phoneNum);
            return PublicService.returnValue(ExceptionCodes.SMS_PHONE_VALID_FAIL);
        }

        // 5.如果请求参数含邀请码，判断邀请码的合法性，并找到关联关系
        if (regSource == null) {
            LOGGER.error("注册渠道为空,phoneNum=" + phoneNum);
            return PublicService.returnValue(ExceptionCodes.REGIST_SOURCE_FAIL);
        }
        try {
            // 6.系统注册判断
            boolean registH5Flag = false;
            // 关联id为0
            Long relationId = 0L;
            LoginParamBO loginParamBO = new LoginParamBO(phoneNum, name, pwd, LoginParamBO.RELATION_TYPE_PERSONAL, relationId, regSource,
                    registH5Flag);
            //医助邀请注册
            if(repId != null){
                loginParamBO.setRelationType(LoginParamBO.RELATION_TYPE_BS);
            }
            loginParamBO.setPlatform(_p);
            Long doctorId = this.loginService.saveLogin(loginParamBO);

            //给医生添加默认标签
            this.loginService.addDoctorLabel(loginParamBO, doctorId);
            // 7. 初始化医生信息
            this.loginService.initRegist(doctorId, phoneNum);
            //如果医生是扫码代表绑定的，需要绑定医生和代表
            if(repId != null && doctorId != null){
                this.loginService.docRepRelation(doctorId,repId);
            }
            // 记录医生来源
            if (Objects.nonNull(repId) && repId > 0L) {
                if ((workingWomenProjectId.equals(repId) && StringUtils.isEmpty(projectCode)) || StringUtils.isNotBlank(projectCode)) {
                    Doctor doctor = doctorService.getDoctorById(doctorId);
                    ucUserFacadePlus.saveUserSourceInfo(repId, doctor.getUcUserId(), StringUtils.isEmpty(projectCode) ? ActivityEnum.WORK_WOMEN.getCode() : projectCode);
                }
            }
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("注册医生失败,phoneNum=" + phoneNum);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
        RedisUtils.delete(PropertyValueConstants.PHONE_REGIST_KEY + phoneNum);
        return PublicService.returnValue(ExceptionCodes.SUCCESS);
    }

    @RequestMapping(value = "/getPublicKey")
    @ResponseBody
    public String getRSAPublicKey() {
        String key = "";
        try {
            key = RSAUtil.getPublicKeyStr();
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("获取密码加密公钥失败");
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }

        Map<String, String> map = new HashMap<>();
        map.put("publicKey", key);

        return PublicService.returnValue(ExceptionCodes.SUCCESS, map);
    }

    /**
     * 登陆获取loginKey
     *
     * @param phoneNum
     *
     * @return
     */
    @RequestMapping(value = "/genLoginKey")
    @ResponseBody
    public String genLoginKey(String phoneNum) {
        // 1.判断手机号是否合法
        if (phoneNum == null || "".equals(phoneNum)) {
            return PublicService.returnValue(ExceptionCodes.SMS_PHONE_NULL);
        }
        if (!StringUtil.isMobileNum(phoneNum)) {
            return PublicService.returnValue(ExceptionCodes.SMS_PHONE_ERROR);
        }

        // 2.根据手机查询用户信息
        Login login = null;
        try {
            login = this.loginService.findLoginByPhoneNum(phoneNum);
        } catch (Exception e) {
            LOGGER.error("失败",e);
            LOGGER.error("获取登陆密钥失败，phoneNum=" + phoneNum);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
        if (login == null) {
            return PublicService.returnValue(ExceptionCodes.LOGIN_NOT_EXSIT);
        }

        // 3.获取用户id和盐
        long doctorId = login.getId();
        String salt = login.getSalt();
        Map<String, String> map = new HashMap<>();
        map.put("doctorId", String.valueOf(doctorId));
        String loginKey = DESPlus.gengerateLoginKey(doctorId, salt);
        map.put("loginKey", loginKey);

        try {
            String cacheKey = PropertyValueConstants.DOCTOR_LOGIN_KEY + String.valueOf(doctorId);
            RedisUtils.set(cacheKey, loginKey, PropertyValueConstants.SAVE_VERIFY_CODE);
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("向redis中缓存用户登陆loginKey失败,Login表id=" + doctorId);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
        return PublicService.returnValue(ExceptionCodes.SUCCESS, map);
    }

    /**
     * 用户登录
     */
    @ResponseBody
    @RequestMapping
    @ApiOperation(value = "根据医生ID获取详细信息", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "loginKey", value = "登录key", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "password", value = "医生登陆密码", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "deviceSN", value = "设备sn", required = true, dataType = "String", paramType = "query") })
    public ResponseVO<LoginVO> login(@RequestParam(value = "doctorId", required = false) Long loginId, String loginKey, String password,
                                     String deviceSN, @RequestHeader String _p, @RequestHeader String _v, HttpServletRequest request) throws BusinessException {
        LOGGER.info("用户登陆接口 请求参数：loginId = [{}], loginKey = [{}], password = [{}], deviceSN = [{}], _p = [{}], _v = [{}]", loginId, loginKey,
                password, deviceSN, _p, _v);

        // 1.登录参数校验
        if (loginId == null || loginKey == null) {
            LOGGER.info("参数异常，医生id:{},loginKey:{}", loginId, loginKey);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        if (StringUtils.isEmpty(password)) {
            LOGGER.info("密码空，医生id:{}，password:{}", loginId, password);
            throw new BusinessException(ExceptionCodes.REGIST_PWD_NULL);
        }
        try {
            password = password.replaceAll(" ", "+");
            password = RSAUtil.decryptByPrivateKey(password);
        } catch (Exception e) {
            LOGGER.error("密码解密异常，loginId={}", loginId, e);
            throw new BusinessException(ExceptionCodes.FAILED);
        }

        if (StringUtils.isEmpty(password)) {
            throw new BusinessException(ExceptionCodes.REGIST_PWD_NULL);
        }
        password = password.trim();

        // 2.根据loginId判断用户信息，并返回登录信息
        LoginVO loginVO = this.loginService.saveLoginInfoById(loginId, loginKey, password, _v, _p, deviceSN, request);

        return PublicService.returnResponseVO(loginVO);
    }

    /**
     * 忘记密码，验证手机
     *
     * @param phoneNum
     * @param verifyCode
     *
     * @return
     */
    @RequestMapping(value = "/validateForgetPwd")
    @ResponseBody
    public String validateForgetPwd(String phoneNum, String verifyCode) {
        if (phoneNum == null || "".equals(phoneNum)) {
            return PublicService.returnValue(ExceptionCodes.SMS_PHONE_NULL);
        }
        if (!StringUtil.isMobileNum(phoneNum)) {
            return PublicService.returnValue(ExceptionCodes.SMS_PHONE_ERROR);
        }

        // if (verifyCode == null || "".equals(verifyCode)) {
        // return PublicService.returnValue(ExceptionCodes.SMS_PHONE_VALID_NULL);
        // }
        // try {
        // String cacheVerifyCode = (String) RedisUtils.get(PropertyValueConstants.PHONE_FORGET_KEY
        // + phoneNum);
        // if (!verifyCode.trim().equalsIgnoreCase(cacheVerifyCode)) {
        // return PublicService.returnValue(ExceptionCodes.SMS_PHONE_VALID_ERROR);
        // }
        // } catch (Exception e) {
        // e.printStackTrace();
        // LOGGER.error("忘记密码验证码获取失败");
        // return PublicService.returnValue(ExceptionCodes.FAILED);
        // }
        try {
            String redisKey = PropertyValueConstants.PHONE_FORGET_KEY + phoneNum;
            this.validCode(verifyCode, redisKey);
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode());
        }

        try {
            // 3.电话是已经存在
            if (!this.loginService.findCountByPhoneNum(phoneNum)) {
                return PublicService.returnValue(ExceptionCodes.LOGIN_NOT_EXSIT);
            }

        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("忘记密码进行验证密码，获取用户信息异常");
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }

        // cache中记录验证成功，验证码存放10分钟
        String cacheKey = PropertyValueConstants.PHONE_VALID_FORGET_KEY + phoneNum;
        try {
            RedisUtils.set(cacheKey, "", PropertyValueConstants.SAVE_VERIFY_CODE);
        } catch (Exception e) {
            LOGGER.error("向redis存放医生注册验证码验证通过失败,phoneNum={}", phoneNum, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }

        return PublicService.returnValue(ExceptionCodes.SUCCESS);
    }

    /**
     * 忘记密码设置手机
     *
     * @param phoneNum
     * @param password
     *
     * @return
     */
    @RequestMapping(value = "/setForgetPwd")
    @ResponseBody
    public String setForgetPwd(String phoneNum, String password) throws BusinessException {

        // 1.电话是否正确
        if (phoneNum == null || "".equals(phoneNum)) {
            return PublicService.returnValue(ExceptionCodes.SMS_PHONE_NULL);
        }
        if (!StringUtil.isMobileNum(phoneNum)) {
            return PublicService.returnValue(ExceptionCodes.SMS_PHONE_ERROR);
        }

        password = this.validPwd(phoneNum, password);

        // 4.根据手机查询用户信息
        Login login = this.loginService.findLoginByPhoneNum(phoneNum);

        if (login == null) {
            return PublicService.returnValue(ExceptionCodes.REGIST_EXSIT);
        }

        // 5.判断忘记密码验证手机是否超时
        String cacheKey = PropertyValueConstants.PHONE_VALID_FORGET_KEY + phoneNum;
        try {
            if (!RedisUtils.existsKey(cacheKey)) {
                return PublicService.returnValue(ExceptionCodes.SMS_PHONE_VALID_FAIL);
            }
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("向redis获取忘记密码验证通过消息失败,phoneNum=" + phoneNum);
            return PublicService.returnValue(ExceptionCodes.SMS_PHONE_VALID_FAIL);
        }

        // 6.保存密码
        Doctor doctor = doctorService.findDoctorByUserId(login.getId());
        this.loginService.savePassword(doctor.getId(), login, password);
        RedisUtils.delete(PropertyValueConstants.PHONE_FORGET_KEY + phoneNum);
        RedisUtils.delete(cacheKey);
        return PublicService.returnValue(ExceptionCodes.SUCCESS);
    }


    /**
     * 处方作废，验证手机
     * @param phoneNum
     * @param verifyCode
     * @return
     */
    @RequestMapping(value = "/validateCancelRecom")
    @ResponseBody
    public String validateCancelRecom(String phoneNum, String verifyCode) {
        if (phoneNum == null || "".equals(phoneNum)) {
            return PublicService.returnValue(ExceptionCodes.SMS_PHONE_NULL);
        }
        if (!StringUtil.isMobileNum(phoneNum)) {
            return PublicService.returnValue(ExceptionCodes.SMS_PHONE_ERROR);
        }
        try {
            if (!this.loginService.findCountByPhoneNum(phoneNum)) {
                return PublicService.returnValue(ExceptionCodes.LOGIN_NOT_EXSIT);
            }
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("处方作废进行验证密码，获取用户信息异常");
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
        try {
            String redisKey = PropertyValueConstants.PHONE_INVALID_RECOM_KEY + phoneNum;
            this.validCode(verifyCode, redisKey);
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode());
        }
        return PublicService.returnValue(ExceptionCodes.SUCCESS);
    }

    /**
     * 授权免密签名，验证手机
     * @param phoneNum
     * @param verifyCode
     * @return
     */
    @RequestMapping(value = "/validateAuthorizeFree")
    @ResponseBody
    public String validateAuthorizeFree(String phoneNum, String verifyCode, Long doctorId) throws BusinessException{
        if (phoneNum == null || "".equals(phoneNum)) {
            return PublicService.returnValue(ExceptionCodes.SMS_PHONE_NULL);
        }
        if (!StringUtil.isMobileNum(phoneNum)) {
            return PublicService.returnValue(ExceptionCodes.SMS_PHONE_ERROR);
        }
        try {
            if (!this.loginService.findCountByPhoneNum(phoneNum)) {
                return PublicService.returnValue(ExceptionCodes.LOGIN_NOT_EXSIT);
            }
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("授权免密签名进行验证密码，获取用户信息异常");
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
        try {
            String redisKey = PropertyValueConstants.PHONE_AUTHORIZE_FREE_KEY + phoneNum;
            this.validCode(verifyCode, redisKey);
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode());
        }
        return PublicService.returnValue(ExceptionCodes.SUCCESS, drAuthorizeSignService.openAuthorizeSign(doctorId));
    }

    /**
     * 校验收入验证码
     * @param doctorId
     * @param verifyCode
     * @return
     */
    @GetMapping(value = "/validateReadIncome")
    @ResponseBody
    public Result<Void> validateReadIncome(@RequestParam("doctorId") Long doctorId, @RequestParam("verifyCode") String verifyCode) {
        String phoneNum = Optional.ofNullable(doctorService.get(doctorId)).map(Doctor::getPhone).orElse(CharSequenceUtil.EMPTY);
        if (CharSequenceUtil.isEmpty(phoneNum)) {
            return Result.failed("账号异常");
        }
        try {
            String redisKey = PropertyValueConstants.PHONE_READ_INCOME_KEY + phoneNum;
            this.validCode(verifyCode, redisKey);
        } catch (BusinessException e) {
            return Result.failed("请输入正确的验证码");
        }
        return Result.success();
    }

    /**
     * 登陆重置密码
     *
     * @param doctorId
     * @param phoneNum
     * @param verifyCode
     * @param newPwd
     *
     * @return
     */
    @RequestMapping(value = "/setDoctorPwd")
    @ResponseBody
    public String setDoctorPwd(Long doctorId, String phoneNum, String verifyCode, String newPwd) throws BusinessException {

        if (doctorId == null) {
            LOGGER.info("参数异常，医生id:" + doctorId);
            return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
        }

        // 1.密码解密
        try {
            newPwd = newPwd.replaceAll(" ", "+");
            newPwd = RSAUtil.decryptByPrivateKey(newPwd);
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("密码解密异常，phoneNum=" + phoneNum);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }

        // 2.密码是否符合规则
        if (newPwd == null || "".equals(newPwd)) {
            return PublicService.returnValue(ExceptionCodes.REGIST_PWD_NULL);
        }

        newPwd = newPwd.trim();
        if (!LimitValueConfig.validateLimit(LimitValueConfig.LIMIT_PASSWORD, newPwd)) {
            return PublicService.returnValue(ExceptionCodes.REGIST_PWD_ERROR);
        }
        if (!ChackPasswordUtils.validatePassword(newPwd)) {
            throw new BusinessException(ExceptionCodes.PASSWORD_UNQUALIFIED);
        }

        // 3.验证手机验证码
        // if (verifyCode == null || "".equals(verifyCode)) {
        // return PublicService.returnValue(ExceptionCodes.SMS_PHONE_VALID_NULL);
        // }
        //
        // String cacheVerifyCode = (String)
        // RedisUtils.get(PropertyValueConstants.PHONE_MODIFY_PWD_KEY + phoneNum);
        // if (!verifyCode.trim().equalsIgnoreCase(cacheVerifyCode)) {
        // return PublicService.returnValue(ExceptionCodes.SMS_PHONE_VALID_ERROR);
        // }
        String redisKey = PropertyValueConstants.PHONE_MODIFY_PWD_KEY + phoneNum;
        try {
            this.validCode(verifyCode, redisKey);
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode());
        }

        // 4.根据用户id，查询用户信息
        Doctor doctor = null;
        try {
            doctor = this.doctorService.getDoctorById(doctorId);
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("获取医生信息异常");
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }

        if (doctor == null) {
            LOGGER.error("获取医生信息异常");
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }

        // 5.获取登陆信息
        Login login = null;

        try {

            login = this.loginService.findLoginById(doctor.getUserId());

        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("查询用户信息出现异常");
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }

        if (login == null) {
            return PublicService.returnValue(ExceptionCodes.REGIST_EXSIT);
        }

        // 6.验证手机
        if (phoneNum == null || "".equals(phoneNum)) {
            return PublicService.returnValue(ExceptionCodes.SMS_PHONE_NULL);
        }
        String srcPhone = login.getPhoneNum();
        if (!phoneNum.equals(srcPhone)) {
            return PublicService.returnValue(ExceptionCodes.LOGIN_PWD_PHONE_FAIL);
        }

        // 7.保存密码
        this.loginService.savePassword(doctorId, login, newPwd);


        RedisUtils.delete(PropertyValueConstants.PHONE_REGIST_KEY + phoneNum);
        RedisUtils.delete(redisKey);
        return PublicService.returnValue(ExceptionCodes.SUCCESS);
    }

    /**
     * <登出，清除token信息>
     * <详细描述>
     *
     * @param doctorId
     * @param token
     *
     * @return String <返回值描述>
     *
     * @Throws 异常信息
     * @History 2015年6月21日 下午8:40:52 by chenlin
     */
    @RequestMapping(value = "/logout")
    @ResponseBody
    public String logout(Long doctorId, String token) {

        // 1.根据医生id，查询登陆id
        Doctor doctor = null;
        try {
            doctor = this.doctorService.getDoctorById(doctorId);
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("获取医生信息异常");
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }

        if (doctor == null) {
            LOGGER.warn("医生信息不存在！doctorId:{}", doctorId);
            return PublicService.returnValue(ExceptionCodes.USER_NOT_EXIST);
        }

        try {

            // 2.获取登陆信息，退出
            Login login = this.loginService.findLoginById(doctor.getUserId());

            String dbToken = login.getToken();
            if (dbToken == null || "".equals(dbToken)) {
                return PublicService.returnValue(ExceptionCodes.SUCCESS);
            }

            // 3.验证id和token
            if (!dbToken.equals(token)) {
                return PublicService.returnValue(ExceptionCodes.FAILED);
            }

            // 4.清除数据库中token
            // login.setToken(null);
            login.setChangedAt(new Date(System.currentTimeMillis()));
            this.loginService.updateLogin(login);
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("医生登陆退出异常");
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
        // 5.清除redis缓存中token
        String cacheKey = PropertyValueConstants.DOCTOR_LOGIN_TOKEN_KEY + doctorId;
        RedisUtils.delete(cacheKey);

        // 6.清除认证中心的token
        loginFacade.logoutById(AccountTypeEnum.DOCTOR.getValue(), doctor.getUcUserId());
        return PublicService.returnValue(ExceptionCodes.SUCCESS);
    }

    /**
     * 短信验证码验证登录
     * LoginController.validPhoneCodeLogin()
     *
     * @param phoneNum
     * @param verifyCode
     * @param deviceSN
     * @param _p
     * @param _v
     * @param request
     *
     * @return
     *
     * @Author chenlin
     * @Date 2016年3月28日
     * @since 1.0.0
     */
    @RequestMapping("validLogin")
    @ResponseBody
    public ResponseVO<LoginVO> validPhoneCodeLogin(String phoneNum, String verifyCode, String deviceSN, @RequestHeader String _p,
                                                   @RequestHeader String _v, HttpServletRequest request) throws BusinessException {

        // 1.判断手机号是否合法
        this.validPhone(phoneNum);

        // 2.判断短信验证码的非空和正确性
        String redisKey = PropertyValueConstants.PHONE_LOGIN_PWD_KEY + phoneNum;
        this.validCode(verifyCode, redisKey);

        // 3.判断医生是否注册，注册直接登录，未注册进行注册。
        LoginVO loginVO = this.loginService.saveLoginInfoByPhone(phoneNum, _v, _p, deviceSN, request);
        RedisUtils.delete(redisKey);
        return PublicService.returnResponseVO(loginVO);
    }

    // 发送注册提醒短信(扫码注册时)
    private void sendRegistMessage(String phoneNum, String name) {
        Template template = SMSUtil.Template.REG;
        // 发送短信
        SMSUtil.sendSMS(phoneNum, template, name);
    }

    /**
     * 向redis中设置验证限制规则
     *
     * @param sign        操作sign
     * @param validType   验证类型:1-自然日;2-指定时间
     * @param validExp    验证次数
     * @param validPeriod 验证周期(单位秒)
     *
     * @return
     */
    @RequestMapping("setValidExp")
    @ResponseBody
    public String setValidExp(String sign, Long validType, Long validCount, Long validPeriod) {

        if (StringUtils.isEmpty(sign) || validType <= 0 || validCount <= 0) {
            LOGGER.info("set validExp param is valid, sign {} validType {} validCount {} ", sign, validType, validCount);
            return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
        }
        if (!"poiuytrewq098765421".equals(sign)) {
            LOGGER.info("set validExp is valid,sign {} ", sign);
            return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
        }
        if (2L == validType && validPeriod <= 0) {
            LOGGER.info("set validExp is valid, validPeriod {} ", validPeriod);
            return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
        }
        this.saveValidExp(validType, validCount, validPeriod);
        return PublicService.returnValue(ExceptionCodes.SUCCESS, this.getValidExp());
    }

    /**
     * 删除用户redis中验证数据
     *
     * @param sign     操作sign
     * @param doctorId 医生id
     *
     * @return
     */
    @RequestMapping("delDoctorValid")
    @ResponseBody
    public String delDoctorValid(String sign, String phoneNum, Integer actionType) {

        if (StringUtils.isEmpty(sign) || !"1qaz2wsxcde3".equals(sign)) {
            LOGGER.info("delDoctorValid param is not right, sign {} ", sign);
            return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
        }
        String cacheKey = this.getDelDoctorValidKey(phoneNum, actionType);
        RedisUtils.delete(PropertyValueConstants.getSmsValidUserOperatorKey(cacheKey));
        return PublicService.returnValue(ExceptionCodes.SUCCESS);
    }

    public String getDelDoctorValidKey(String phoneNum, Integer actionType) {
        String cacheKey = "";
        switch (actionType) {
            case 1:
                cacheKey = PropertyValueConstants.PHONE_REGIST_KEY + phoneNum;
                break;
            case 2:
                cacheKey = PropertyValueConstants.PHONE_FORGET_KEY + phoneNum;
                break;
            case 3:
                cacheKey = PropertyValueConstants.PHONE_MODIFY_PHONE_KEY + phoneNum;
                break;
            case 4:
                cacheKey = PropertyValueConstants.PHONE_MODIFY_PWD_KEY + phoneNum;
                break;
            case 5:
                cacheKey = PropertyValueConstants.PHONE_LOGIN_PWD_KEY + phoneNum;
                break;
            case 6:
                cacheKey = PropertyValueConstants.PHONE_LOGIN_PWD_KEY + phoneNum;
                break;
            default:
                LOGGER.error(" {}发送短信验证码不正确", actionType);
                return PublicService.returnValue(ExceptionCodes.SMS_PHONE_ACT_ERROR);
        }
        return cacheKey;
    }

    /**
     * 查询redis中设置验证限制规则
     *
     * @return
     */
    @RequestMapping("findValidExp")
    @ResponseBody
    public String findValidExp() {
        return PublicService.returnValue(ExceptionCodes.SUCCESS, this.getValidExp());
    }

    private void saveValidExp(Long validType, Long validCount, Long validPeriod) {
        // 采用默认自然日方式
        if (1 == validType) {
            RedisUtils.hdel(PropertyValueConstants.VALID_KEY, PropertyValueConstants.VALID_TIME_FIELD);
        } else if (2 == validType) {
            RedisUtils.hset(PropertyValueConstants.VALID_KEY, PropertyValueConstants.VALID_TIME_FIELD, String.valueOf(validPeriod));
        } else {
            RedisUtils.hdel(PropertyValueConstants.VALID_KEY, PropertyValueConstants.VALID_TIME_FIELD);
        }
        RedisUtils.hset(PropertyValueConstants.VALID_KEY, PropertyValueConstants.VALID_COUNT_FIELD, String.valueOf(validCount));
    }

    private Map<String, String> getValidExp() {
        return RedisUtils.hgetAll(PropertyValueConstants.VALID_KEY);
    }
}
