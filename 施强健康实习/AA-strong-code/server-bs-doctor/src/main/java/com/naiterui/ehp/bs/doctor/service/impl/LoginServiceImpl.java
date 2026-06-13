package com.naiterui.ehp.bs.doctor.service.impl;

import cn.hutool.extra.pinyin.PinyinUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.PlatformTypeEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.uaa.api.LoginFacade;
import com.drstrong.health.uaa.dto.response.login.InternalLoginResponse;
import com.drstrong.health.user.api.RegisterFacade;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.request.register.PasswordRegisterRequest;
import com.drstrong.health.user.dto.response.UcUserResponse;
import com.naiterui.ehp.bp.bo.doctor.LoginParamBO;
import com.naiterui.ehp.bp.constants.CommonConstant;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.domain.Login;
import com.naiterui.ehp.bp.domain.PatientGroup;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.security.HeaderConstant;
import com.naiterui.ehp.bp.utils.biz.IPSeeker;
import com.naiterui.ehp.bp.utils.context.SpringContextHolder;
import com.naiterui.ehp.bp.utils.encypt.DESPlus;
import com.naiterui.ehp.bp.utils.encypt.GengerCode;
import com.naiterui.ehp.bp.utils.encypt.MD5;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bp.utils.net.IPUtil;
import com.naiterui.ehp.bp.utils.net.RpcHttpUtils;
import com.naiterui.ehp.bp.utils.thread.ThreadPoolUtil;
import com.naiterui.ehp.bs.doctor.dao.*;
import com.naiterui.ehp.bs.doctor.domain.BsUserInfo;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.fegin.IBindingFeignClient;
import com.naiterui.ehp.bs.doctor.fegin.ImFeignClient;
import com.naiterui.ehp.bs.doctor.mapper.DoctorMapper;
import com.naiterui.ehp.bs.doctor.remote.IRemoter;
import com.naiterui.ehp.bs.doctor.service.*;
import com.naiterui.ehp.bs.doctor.utils.PropertyValueConstants;
import com.naiterui.ehp.bs.doctor.utils.RedisUtils;
import com.naiterui.ehp.bs.doctor.vo.DeviceVO;
import com.naiterui.ehp.bs.doctor.vo.DeviceVerifyVO;
import com.naiterui.ehp.bs.doctor.vo.LoginVO;
import com.naiterui.ehp.bs.doctor.vo.TencentFaceAuthStatsuVO;
import com.naiterui.ehp.bs.doctor.vo.TencentFaceIdVO;
import com.naiterui.ehp.bs.doctor.vo.log.SaveLoginVO;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.*;

@Service
public class LoginServiceImpl implements ILoginService {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoginServiceImpl.class);
    private static final String NOTICE_SEARCH_RELATION = ConfigUtil.getString("notice.search.relation");
    private static final String DEFAULT_CONSULTATION_TIME = "{\"1\":[0,0,0],\"2\":[0,0,0],\"3\":[0,0,0],\"4\":[0,0,0],\"5\":[0,0,0],\"6\":[0,0,0],\"7\":[0,0,0]}";

    @Autowired
    private ILoginDao loginDao;
    @Autowired
    private IDoctorDao doctorDao;
    @Autowired
    private DoctorMapper doctorMapper;
    @Autowired
    private IQuickReplyDao quickReplyDao;
    @Autowired
    private IDrBayConsultDao bayConsultDao;
    @Autowired
    private IPatientGroupDao patientGroupDao;
    @Autowired
    private IBusinessDeputyDao businessDeputyDao;
    @Autowired
    private ReDoctorDao reDoctorDao;
    @Autowired
    private IBsUserInfoDao bsUserInfoDao;
    @Autowired
    private IPartnerDao partnerDao;
    @Autowired
    private IDoctorService doctorService;
    @Autowired
    private IInvterLogService invterlogService;
    @Autowired
    private IDrSerItemsService drChargeItemsService;
    @Autowired
    private IRemoter remoter;
    @Autowired
    private IBeforePasswordService beforePasswordService;
    @Autowired
    private ITencentDetectService tencentDetectService;
    @Autowired
    private ImFeignClient imFeignClient;
    @Resource
    private RegisterFacade registerFacade;
    @Resource
    private LoginFacade loginFacade;
    @Resource
    private UcUserFacade ucUserFacade;
    @Autowired
    private IBindingFeignClient iBindingFeignClient;
    @Autowired
    private ILoginMybatisService LoginMybatisService;

    @Value("#{'${save.init.doctor.quick.reply:不能随便停药，会影响整体治疗效果的，要及时到我门诊复查。|要按医嘱吃药，准时到我门诊复查，这对病情很重要。|这个问题在这里说不清楚，你最好还是来门诊一下吧。|你可以发张图片来看看吗？|照片看得不是很清楚，你最好到我门诊来一下，以免耽误病情。|可以提供上次住院的出院小结给我吗？}'.split('\\|')}")
    private List<String> saveInitDoctorQuickReply;


    @Override
    public boolean findCountByPhoneNum(String phoneNum) {
        return LoginMybatisService.findCountByPhoneNum(phoneNum);
//        return loginDao.findCountByPhoneNum(phoneNum);
    }

    private SaveLoginVO saveLoginInfo(Login login, String name) throws BusinessException {
        if (login == null) {
            LOGGER.warn("login对象为空");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        login.setLastPwdModify(new Date());

//        // 组织合作方(公司)id
//        Long partnerId = null;
//        if (null != login && PropertyValueConstants.INVTEE_TYPE_BUSINESS == login.getType() && null != login.getRelationId()) {
//            BusinessDeputy business = businessDeputyDao.get(login.getRelationId());
//            partnerId = business.getPartnerId();
//        }
//        // TODO 缓存处理,添加更新处理
//        if (null == partnerId) {
//            BsPartner partner = partnerDao.getDefaultPartner();
//            partnerId = null == partner ? 0L : partner.getId();
//        }

        // 创建登陆对象
//        Long loginId = loginDao.saveLogin(login);
        LoginMybatisService.save(login);
        Long loginId = login.getId();
        Doctor doctor = new Doctor();
        // 设置用户id
        if (name != null) {
            doctor.setName(name.trim());
        } else {
            doctor.setName("互联网医院");
        }
        doctor.setUserId(login.getId());
        doctor.setPhone(login.getPhoneNum());
        doctor.setRecommCode(login.getRecommCode());
        doctor.setPartnerId(0L);
        doctor.setStatus(Doctor.AUTH_STATUS_UNCOMMITTED);
        doctor.setAccountStatus(0);
        doctor.setLabelType(Doctor.DOCTOR_LABLE_NOMAL);
        doctor.setCreatedAt(new Date());
        doctor.setType(PropertyValueConstants.DOCTOR_TYPE_NOMAL);
        doctor.setRecordStatus(Doctor.RECORD_STATUS_NOT_APPLY);
        //设置默认出诊时间（默认不出诊）
        doctor.setConsultationTime(DEFAULT_CONSULTATION_TIME);

        // 向用户中心注册用户，并保存用户中心的ID
        try {
            Result<UcUserResponse> result = registerFacade.password(initPasswordRegisterByLoginAndName(login, name));
            if (result.isSuccess() && null != result.getData()) {
                doctor.setUcUserId(result.getData().getId());
            } else {
                LOGGER.error("向用户中心注册用户失败，手机号：{}, 姓名：{}, 失败原因：{}", login.getPhoneNum(), name,result.getMsg());
                throw new BusinessException(BaseExceptionCodes.FAILED);
            }
        } catch (Exception e) {
            LOGGER.error("向用户中心注册用户失败，手机号：{}, 姓名：{}, 失败原因：{}", login.getPhoneNum(), name, e);
            throw new BusinessException(BaseExceptionCodes.FAILED);
        }

        //如果没有名字，默认赋值医生+ucUserId
        if (StringUtils.isBlank(name)) {
            doctor.setName(AccountTypeEnum.DOCTOR.getDescription() + doctor.getUcUserId());
        }

        doctor.setFirstNamePinyin(PinyinUtil.getFirstLetter(doctor.getName(),"").toUpperCase());
        doctor.setFullNamePinyin(PinyinUtil.getPinyin(doctor.getName(), ""));
        doctorMapper.insert(doctor);
        Long doctorId = doctorMapper.selectOne(Wrappers.<Doctor>lambdaQuery().eq(Doctor::getUserId, loginId)).getId();
//        Long doctorId = doctorDao.save(doctor);

        // 初始化用户积分总表
        //this.drIntegralService.saveInitPoint(doctorId);

        // 初始化已开启收费项目
        drChargeItemsService.saveInitServiceItems(doctor);

        SaveLoginVO saveLoginVO = new SaveLoginVO();
        saveLoginVO.setDoctorId(doctorId);
        saveLoginVO.setName(doctor.getName());
        return saveLoginVO;
    }

    private PasswordRegisterRequest initPasswordRegisterByLoginAndName(Login login, String name) {
        PasswordRegisterRequest registerRequest = new PasswordRegisterRequest();
        registerRequest.setMobile(login.getPhoneNum());
        registerRequest.setSalt(login.getSalt());
        registerRequest.setPwd(login.getPassword());
        registerRequest.setRealName(Optional.ofNullable(name).map(String::trim).orElse(StringUtils.EMPTY));
        registerRequest.setAccountType(AccountTypeEnum.DOCTOR.getValue());
        registerRequest.setPlatformType(PlatformTypeEnum.APP.getValue());
        return registerRequest;
    }

    @Override
    public void updateLogin(Login login) {
        LoginMybatisService.updateById(login);
//        loginDao.updateLogin(login);
    }

    @Override
    @Transactional
    public Login findLoginByPhoneNum(String phoneNum) {
        return LoginMybatisService.findLoginByPhoneNum(phoneNum);
//        return loginDao.findLoginByPhoneNum(phoneNum);
    }

    @Override
    public Login findLoginById(Long loginId) {
        return LoginMybatisService.getById(loginId);
//        return loginDao.get(loginId);
    }

    private boolean findExsitSaltRecomm(String salt, String recommCode) {
        return loginDao.findExsitSaltRecomm(salt, recommCode);
    }

    @Override
    public void saveInitDoctor(Long doctorId) {

        // 初始化快捷回复模板信息
        List<String> replyList = saveInitDoctorQuickReply;
        quickReplyDao.saveBatch(replyList, doctorId);

        // 初始化医生工作时间
        String week = ConfigUtil.getString("naiterui.week");
        String everyTime = ConfigUtil.getString("naiterui.every.time");
        bayConsultDao.saveBatch(doctorId, week, everyTime);

        // 添加默认分组
        String groupNames = ConfigUtil.getString("naiterui.group.name");
        if (groupNames != null) {
            String[] names = groupNames.split(",");
            for (String name : names) {
                // 创建新分组
                PatientGroup group = new PatientGroup();
                group.setName(name);
                group.setDoctorId(doctorId);
                group.setCreatedAt(new Date());
                patientGroupDao.save(group);
            }
        }

    }

    @Override
    public void savePassword(Long doctorId, Login login, String pwd) throws BusinessException {
        login.setPassword(MD5.md5(pwd + login.getSalt()));
        login.setChangedAt(new Date(System.currentTimeMillis()));
        login.setLastPwdModify(new Date());

        // 校验曾用密码
        Integer norepetTimes = ConfigUtil.getInt("dr.password.norepet.times");

        if (norepetTimes != null && norepetTimes > 0) {

            // 校验曾用密码
            boolean repet = beforePasswordService.verifyRepetBeforePassword(login.getId(), pwd, login.getSalt(), norepetTimes);
            if (repet) {
                LOGGER.warn("当前密码近期使用过，请重新设置密码 userId:{}", login.getId());
                throw new BusinessException(ExceptionCodes.PWD_NOREPET);
            }
            // 保存最近密码
            beforePasswordService.saveBeforePassword(login.getId(), pwd, login.getSalt());
        }

        // 更新用户中心的密码
        ucUserFacade.modifyPassword(login.getPassword());
        this.updateLogin(login);
    }

    /**
     * 更新登录信息
     * LoginServiceImpl.updateDeviceSN()
     *
     * @param deviceSN
     * @param doctorId
     * @param _p
     * @param _model
     * @throws BusinessException
     * @Author guoyongxiang
     * @Date 2016年1月11日
     * @since 1.0.0
     */
    @Override
    public DeviceVO updateDeviceSN(String platform, String version, String model, String deviceSN, Long doctorId, String loginAddr, String origin)
            throws BusinessException {
        DeviceVO device = null;
        boolean verify = PublicService.paramsHasNull(deviceSN, model);
        if (!verify) {
            device = new DeviceVO(deviceSN, model, loginAddr);
            RedisUtils.set(PropertyValueConstants.DR_DSN + doctorId, device);
        } else {
            LOGGER.info("设备号或机型为空，医生id:" + doctorId + ",deviceSN:" + deviceSN + ",_model:" + model + ",_v:" + version);
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        return device;

    }

    /**
     * 获取校验信息
     * LoginServiceImpl.getVerifyInfo()
     *
     * @param doctorId
     * @param deviceSN
     * @return
     * @throws BusinessException
     * @Author guoyongxiang
     * @Date 2016年1月11日
     * @since 1.0.0
     */
    @Override
    @Transactional
    public DeviceVerifyVO getVerifyInfo(Long doctorId, String deviceSN) throws BusinessException {
        DeviceVerifyVO verify = new DeviceVerifyVO();
        DeviceVO vo = (DeviceVO) RedisUtils.get(PropertyValueConstants.DR_DSN + doctorId);
        if (vo == null) {
            Doctor doctor = doctorMapper.selectById(doctorId);
//            Doctor doctor = doctorDao.get(doctorId);
            if (doctor == null) {
                throw new BusinessException(ExceptionCodes.DOCTOR_NOT_EXIST);
            }
            Login login = LoginMybatisService.getById(doctor.getUserId());
//            Login login = loginDao.get(doctor.getUserId());
            if (login != null) {
                vo = new DeviceVO(login.getDeviceSN(), login.getModel(), login.getLoginAddr());
                RedisUtils.set(PropertyValueConstants.DR_DSN + doctorId, vo);
            } else {
                throw new BusinessException(ExceptionCodes.DOCTOR_NOT_EXIST);
            }
        }
        if (vo != null) {
            if (deviceSN.equals(vo.getDeviceSN())) {
                verify = new DeviceVerifyVO(false, vo.getCreatedAt(), vo.getModel(), vo.getLoginAddr());
            } else {
                verify = new DeviceVerifyVO(true, vo.getCreatedAt(), vo.getModel(), vo.getLoginAddr());
            }
        }
        return verify;
    }

    // 判断手机号是否已经注册
    private void validExistsPhone(String phoneNum) throws BusinessException {
        // 电话是已经存在
        boolean exsit = this.findCountByPhoneNum(phoneNum);
        if (exsit) {
            throw new BusinessException(ExceptionCodes.REGIST_EXSIT);
        }
    }

    // 封装登录用户信息
    private Login validLogin(String phoneNum, String pwd, Integer relationType, Long relationId, String salt, String recommCode,
                             Integer registSource) {

        Login login = new Login();
        login.setPhoneNum(phoneNum);
        login.setPassword(MD5.md5(pwd + salt));
        login.setType(relationType);
        login.setRelationId(relationId);
        login.setSalt(salt);
        login.setRecommCode(recommCode);
        login.setRegType(registSource);
        login.setCreatedAt(new Date(System.currentTimeMillis()));
        login.setLastPwdModify(new Date());
        return login;
    }

    @Override
    public LoginVO saveLoginInfoById(Long loginId, String loginKey, String password, String version, String platform, String deviceSN,
                                     HttpServletRequest request) throws BusinessException {
        // 1.根据医生loginId获取登录信息
        Login login = this.findLoginById(loginId);

        // 兼容IOSBUG
        if (null == login) {
            Doctor doctor = doctorService.getDoctorById(loginId);
            login = this.findLoginById(doctor.getUserId());
            loginId = login.getId();
        }

        if (login == null) {
            LOGGER.error("登陆获取医生数据异常,loginId={}", loginId);
            throw new BusinessException(ExceptionCodes.LOGIN_NOT_EXSIT);
        }



        String loginFailKey = PropertyValueConstants.getLoginFailKey(loginId);
        String loginFailValue = RedisUtils.getString(loginFailKey);
        if (StringUtils.isNotBlank(loginFailValue) && Integer.valueOf(loginFailValue) >= PropertyValueConstants.LOGIN_FAIL_COUNT) {
            throw new BusinessException(ExceptionCodes.LOGIN_FAIL_EXCEED_COUNT);
        }
        // 2.验证登陆key
        try {
            String cacheLoginKey = PropertyValueConstants.DOCTOR_LOGIN_KEY + String.valueOf(loginId);
            String cacheValue = (String) RedisUtils.get(cacheLoginKey);
            if (cacheValue == null || !cacheValue.equals(loginKey)) {
                LOGGER.error("登陆验证登陆key错误，客户端加密key=" + loginKey + "后台缓存加密后为:" + cacheValue + ",loginId=" + loginId);
                throw new BusinessException(ExceptionCodes.LOGIN_FAIL_COUNT);
            }
        } catch (Exception e) {
            LOGGER.error("向redis中缓存获取用户登陆token失败,loginId={}", loginId, e);
            throw new BusinessException(ExceptionCodes.LOGIN_FAIL_COUNT, e);
        }

        password = MD5.md5(password.trim() + login.getSalt());
        if (!password.equals(login.getPassword())) {
            RedisUtils.incre(loginFailKey);
            RedisUtils.expire(loginFailKey, PropertyValueConstants.LOGIN_FAIL_LOCK_TIME);
            if (Integer.valueOf(RedisUtils.getString(loginFailKey)) >= PropertyValueConstants.LOGIN_FAIL_COUNT) {
                throw new BusinessException(ExceptionCodes.LOGIN_FAIL_EXCEED_COUNT);
            }
            throw new BusinessException(ExceptionCodes.LOGIN_FAIL_COUNT);
        } else {
            RedisUtils.delete(loginFailKey);
        }

        // 3.如果医生信息存在，则走登录流程进行登录
        LoginVO loginVO = this.handleLogin(login, version, platform, deviceSN, request);
        return loginVO;
    }

    @Override
    public LoginVO saveLoginInfoByPhone(String phoneNum, String version, String platform, String deviceSN, HttpServletRequest request)
            throws BusinessException {

        // 1.根据医生手机号获取登录信息
        Login login = this.findLoginByPhoneNum(phoneNum);

        // 2.当医生手机号不存在时，走注册流程，cache中记录验证成功，验证码存放10分钟,并提示用户未注册
        if (login == null) {
            String cacheKey = PropertyValueConstants.PHONE_VALID_REGIST_KEY + phoneNum;
            RedisUtils.set(cacheKey, "", PropertyValueConstants.SAVE_VERIFY_CODE);
            throw new BusinessException(ExceptionCodes.LOGIN_NOT_EXSIT);
        }

        // 3.如果医生信息存在，则走登录流程进行登录
        return this.handleLogin(login, version, platform, deviceSN, request);
    }

    // 处理登录逻辑，并返回用户相关信息
    private LoginVO handleLogin(Login login, String version, String platform, String deviceSN, HttpServletRequest request) throws BusinessException {

        // 上次用户登录设备信息
        String lastLoginDeviceSN = login.getDeviceSN();

        // 读取主库
        Doctor doctor = doctorService.findDoctorByUserId(login.getId());
        if (doctor == null) {
            LOGGER.error("登陆获取数据异常,登陆id为loginId=" + login.getId());
            throw new BusinessException(ExceptionCodes.USER_NOT_EXIST);
        }
        if (doctor.getAccountStatus() != null && doctor.getAccountStatus() != 0) {
            throw new BusinessException(ExceptionCodes.DOCTOR_ACCOUNT_NOT_NOMAL);
        }

        LoginVO loginVO = new LoginVO();

        // 拦截已备案医生进行人脸实名验证
        if (tencentDetectService.getSwitch()) {
            LOGGER.warn("开始人脸识别 doctorId:{}", doctor.getId());
            if (Doctor.RECORD_STATUS_SUCCESS == doctor.getRecordStatus()) {
                // 查询实名认证结果，如未查询到，则提示实名
                TencentFaceAuthStatsuVO statusVO = tencentDetectService.getFaceSync(doctor.getId());
                if (!statusVO.getStatus()) {
                    LOGGER.warn("当前账户已完成备案，登录需进行实名认证 doctorId:{}", doctor.getId());
                    TencentFaceIdVO faceIdVO = tencentDetectService.getFaceId(doctor.getId());
                    loginVO.setTencentFaceAuth(faceIdVO);
                    throw new BusinessException(ExceptionCodes.LOGIN_NEED_VERIFY_AUTH, statusVO.getMsg(), loginVO);
                }
            }
        }

        Long doctorId = doctor.getId();
        loginVO.setDoctorId(doctorId);

        // 添加医生状态返回
        Integer status = doctor.getStatus();
        loginVO.setStatus(status == null ? Doctor.AUTH_STATUS_UNCOMMITTED : status);

        // 3.数据库回写token和最后登陆时间
        Date now = new Date();
        String token = DESPlus.gengerateLoginToken(login.getPhoneNum());
        login.setToken(token);

        // 4.处理最后登录时间
        // 2.2.0处理首登初始化系统公告类型 change by Gaoll 2016-3-10
        Integer firstFlag = LoginVO.FIRST_FLAG_NORMAL;
        if (null == login.getLastLoginTime()) {
            firstFlag = LoginVO.FIRST_FLAG_NEW_USER;
            // 首次登陆保存未认证redis（72小时后短信、push提醒）
            // RedisUtils.hset(PropertyValueConstants.DOCTOR_AUDIT_REMIND_CACHE, doctorId.toString(), now.getTime() + "");
        } else {
            // firstFlag = this.paService.pushValuableNotice(version, login);
        }
        login.setLastLoginTime(now);

        String model = request.getHeader(HeaderConstant.HEADER_MODEL);
        String ip = IPUtil.getIp(request);
        String loginAddr = IPSeeker.getInstance().getCountry(ip);

        String origin = request.getHeader(HeaderConstant.HEADER_ORIGIN);
        DeviceVO device = this.updateDeviceSN(platform, version, model, deviceSN, doctor.getId(), loginAddr, origin);
        if (device != null) {
            login.setIp(ip);
            login.setLoginAddr(loginAddr);
            login.setDeviceSN(deviceSN);
            login.setModel(model);
        }
        this.updateLogin(login);
        LOGGER.info("[userLogin]loginId=" + login.getId() + ",doctorId=" + doctorId + ",ip=" + ip + ",loginAddr=" + loginAddr + ",model=" + model
                + ",deviceSN=" + deviceSN);

        try {
            String cacheKey = PropertyValueConstants.DOCTOR_LOGIN_TOKEN_KEY + doctorId;
            Integer expireTime = ConfigUtil.getInt(PropertyValueConstants.CONFIG_KEY_DOCTOR_LOGIN_TOKEN_EXPIRE_TIME);
            RedisUtils.set(cacheKey, token, expireTime);
        } catch (Exception e) {
            LOGGER.error("向redis中缓存用户登陆token失败,doctorId={}", doctorId, e);
            throw new BusinessException(ExceptionCodes.SMS_PHONE_VALID_FAIL, e);
        }

        loginVO.setToken(token);
        loginVO.setFirstFlag(firstFlag);

        //判断当前登录设备是否和上次登录设备相同
//        boolean isSameDevice = StringUtils.isNotBlank(lastLoginDeviceSN) && lastLoginDeviceSN.equals(deviceSN);
//        loginVO.setDeviceFlag(isSameDevice ? 1 : 0);
//        if (!isSameDevice) {
//            imFeignClient.resetOfflineMessage(doctorId);
//        }

        /*
         * 新用户第一次登录
         */
        if (LoginVO.FIRST_FLAG_NEW_USER.equals(firstFlag)) {
            // 发送问卷调查
            // this.sendQuestionnaire(doctorId, login.getPhoneNum(), now);

            // CDSS被邀请用户登录，获得使用权
            // this.saveCDSSAccount(doctorId, login.getPhoneNum());
        }

        /*
            登录成功的话需要返回用户中心的ID
         */

        if (null != doctor.getUcUserId()) {
            Result<InternalLoginResponse> loginResult = loginFacade.internal(AccountTypeEnum.DOCTOR.getValue(), doctor.getUcUserId());
            InternalLoginResponse loginData = loginResult.getData();
            if (loginResult.isSuccess() && null != loginData) {
                // 因小程序版本和V2.1.9环信同账号问题解决，ios已经提审，规定这礼拜上线，因此在不改动IOS代码的前提下，后端尽量兼容客户端。。。。。因此环信ID和用户中心ID取名会有歧义。。
                loginVO.setUcUserId(loginData.getEmUserId());
                loginVO.setUcToken(loginData.getToken());
            } else {
                LOGGER.error("doctorId:{}, 向用户中心登录获取token失败, msg:{}", doctorId, loginResult.getMsg());
                throw new BusinessException(BaseExceptionCodes.DATA_ERR);
            }
        } else {
            LOGGER.error("doctorId:{}, 不存在用户中心ID，无法绑定环信账号", doctorId);
            throw new BusinessException(BaseExceptionCodes.DATA_ERR);
        }
        return loginVO;
    }


    /**
     * 算验证错误次数并判断redisKey对应的错误验证码验证次数是否在规定时间内超过规定值，
     * 如果超过验证次数，则返回true,否则返回false.
     *
     * @param cacheKey
     * @return
     */
    @Override
    public boolean validUserOperator(String cacheKey) {
        // 根据业务cacheKey，计算出验证validCacheKey和validCacheKey
        String validCacheCountKey = PropertyValueConstants.getSmsValidUserOperatorKey(cacheKey);
        String validCacheTimeKey = cacheKey + "|time";
        // 缓存中获取验证次数记录周期
        Object avlTimeObj = RedisUtils.hget(PropertyValueConstants.VALID_KEY, PropertyValueConstants.VALID_TIME_FIELD);
        Integer avlTime = Integer.parseInt(avlTimeObj == null ? "0" : String.valueOf(avlTimeObj));
        if (avlTime == 0) {
            avlTime = PropertyValueConstants.DEFAULT_TIME_FIELD;
        }
        // validCacheTimeKey用于记录验证用户操作的周期
        // validCacheKey用于记录验证用户操作的次数
        if (!RedisUtils.existsKey(validCacheTimeKey)) {
            RedisUtils.set(validCacheTimeKey, "", avlTime);
            RedisUtils.delete(validCacheCountKey);
        }
        // 缓存中获取验证次数
        long validCount = RedisUtils.incre(validCacheCountKey);
        // 缓存中获取可操作次数
        Object avlCountObj = RedisUtils.hget(PropertyValueConstants.VALID_KEY, PropertyValueConstants.VALID_COUNT_FIELD);
        Integer avlCount = Integer.parseInt(avlCountObj == null ? "0" : String.valueOf(avlCountObj));
        if (avlCount == 0) {
            avlCount = PropertyValueConstants.DEFAULT_COUNT_FIELD;
        }
        LOGGER.info("短信验证码使用验证key：" + cacheKey + "验证错误次数：" + validCount + ",最大可输入的验证错误次数：" + avlCount);
        return validCount > avlCount;
    }

    /**
     * 判断redisKey对应的错误验证码验证次数是否在规定时间内超过规定值，如果超过验证次数，则返回true,否则返回false.
     */
    @Override
    public boolean validUserOperatorFlag(String cacheKey) {
        // 根据业务cacheKey，计算出验证validCacheKey和validCacheKey
        String validCacheTimeKey = cacheKey + "|time";
        // 错误次数的记录已经过期，则直接返回false
        if (!RedisUtils.existsKey(validCacheTimeKey)) {
            return false;
        }
        // 缓存中获取验证次数
        String validCacheCountKey = PropertyValueConstants.getSmsValidUserOperatorKey(cacheKey);
        String validCountStr = RedisUtils.getString(validCacheCountKey);
        long validCount = 0;
        if (StringUtils.isNotEmpty(validCountStr)) {
            validCount = Long.parseLong(validCountStr);
        }
        // 缓存中获取可操作次数
        Object avlCountObj = RedisUtils.hget(PropertyValueConstants.VALID_KEY, PropertyValueConstants.VALID_COUNT_FIELD);
        Integer avlCount = Integer.parseInt(avlCountObj == null ? "0" : String.valueOf(avlCountObj));
        if (avlCount == 0) {
            avlCount = PropertyValueConstants.DEFAULT_COUNT_FIELD;
        }
        LOGGER.info("短信验证码发送查询验证key：" + cacheKey + "验证错误次数：" + validCount + ",最大可输入的验证错误次数：" + avlCount);
        return validCount > avlCount;
    }


    @Override
    @Transactional
    public void initRegist(Long doctorId, String phoneNum) {
        // 异步保存医生基础信息
        try {
            long docId = doctorId;
            ThreadPoolUtil.execute(() -> SpringContextHolder.getBean(ILoginService.class).saveInitDoctor(docId));
        } catch (Exception e) {
            e.printStackTrace();
            LOGGER.error("保存医生大白出诊时间数据异常，phoneNum=" + phoneNum);
        }
    }

    /**
     * 抽离公用注册流程
     *
     * @param paramBO
     * @return
     * @throws BusinessException
     */
    @Override
    @Transactional
    public Long saveLogin(LoginParamBO paramBO) throws BusinessException {

        // TODO paramBO 增加参数校验
        String phoneNum = paramBO.getPhone();
        String pwd = paramBO.getPwd();
        Integer relationType = paramBO.getRelationType();
        Long relationId = paramBO.getRelationId();
        String name = paramBO.getName();
        boolean registH5Flag = paramBO.isScan();
        String platform = paramBO.getPlatform();

        // 1. 验证手机是否存在
        this.validExistsPhone(phoneNum);

        // 2.生成唯一的盐和邀请码
        String salt = null;
        String recommCode = null;
        do {
            salt = GengerCode.generateSaltCode();
            recommCode = GengerCode.generateDocCode();
        } while (this.findExsitSaltRecomm(salt, recommCode));

        // 3.判断注册渠道,并封装用户的注册信息
        Login login = this.validLogin(phoneNum, pwd, relationType, relationId, salt, recommCode, paramBO.getRegistSouce());
        // 4.保存医生注册信息
        Long doctorId = null;
        try {
            SaveLoginVO saveLoginVO = this.saveLoginInfo(login, name);
            doctorId = Objects.nonNull(saveLoginVO.getDoctorId()) ? saveLoginVO.getDoctorId() : doctorId;
            if (StringUtils.isNotBlank(saveLoginVO.getName())) {
                name = saveLoginVO.getName();
                paramBO.setName(name);
            }

        } catch (Exception e) {

            LOGGER.error("保存医生注册数据异常，phoneNum=" + phoneNum, e);
            throw new BusinessException(ExceptionCodes.FAILED);
        }

        // 5.扫码注册时，需要维护关联上级关系
        if (registH5Flag) {
            LOGGER.info("医生通过h5扫码完成注册，医生手机号phoneNum=" + phoneNum + ",医生id=" + doctorId + ",关联上级id=" + relationId + ",关联上级类型type="
                    + (relationType == 0 ? "商务代表" : "医生") + ",注册平台_p=" + platform);
            try {
                invterlogService.saveInvterLog(doctorId, name, relationType, relationId, recommCode);

            } catch (Exception e) {

                LOGGER.error("注册医生关系维护异常，phoneNum=" + phoneNum, e);
                throw new BusinessException(ExceptionCodes.FAILED);
            }
        } else {
            LOGGER.info("医生通过app注册，医生手机号phoneNum=" + phoneNum + ",医生id=" + doctorId + ",注册平台_p=" + platform);
        }

        // 通知搜索服务，修改医生和代表的关系
        // 特定辉瑞代表二维码注册，自动标识辉瑞医生
        try {
            Map<String, String> params = new HashMap<>();
            params.put("doctorId", String.valueOf(doctorId));

            /**【去除业务域名】
             * 未配置远程地址，防止报错，暂时注释此调用
             */
//            RpcHttpUtils.asyncCallPost(NOTICE_SEARCH_RELATION, params);

            String pfizerBusinessId = ConfigUtil.getString(CommonConstant.PFIZER_BUSINESS_ID);
            if (CommonConstant.DOCTOR_SPREAD_TYPE_BUSINESS == relationType && StringUtils.equals(pfizerBusinessId, relationId.toString())) {
                RedisUtils.sadd(CommonConstant.LEGAL_PFIZER_DOCTOR_CACHE, doctorId.toString());
                LOGGER.info("[医生扫码注册] related by pfizer business ; doctorId={},pfizerBusinessId={}", doctorId, pfizerBusinessId);
            }
        } catch (Exception e) {

        }

        return doctorId;
    }

    @Override
    public void addDoctorLabel(LoginParamBO login, Long doctorId) {
        LOGGER.info("调用CMS服务给医生添加默认标签：doctorId = [{}], login=[{}]", doctorId, login.toString());
        // 医生注册辉瑞特殊代表标签处理
        String pfizerBusinessId = ConfigUtil.getString(CommonConstant.PFIZER_BUSINESS_ID);
        if (CommonConstant.DOCTOR_SPREAD_TYPE_BUSINESS == login.getRelationType() && StringUtils.equals(pfizerBusinessId,
                login.getRelationId().toString())) {
            StringBuilder labelTypes = new StringBuilder();
            labelTypes.append(",").append(Doctor.DOCTOR_LABEL_PFIZER);
            LOGGER.info("调用CMS服务给医生添加标签：doctorId = [{}], labelTypes=[{}]", doctorId, labelTypes);
            try {
                remoter.addDoctorLabel(doctorId, labelTypes.toString());
            } catch (BusinessException e) {
                LOGGER.error("调用添加医生默认标签服务异常：doctorId={}", doctorId);
            }
        }
    }

    @Override
    public void docRepRelation(Long doctorId, Long repId) {
        try {
            reDoctorDao.saveReDoctor(doctorId, repId);
            BsUserInfo bsUserInfo = bsUserInfoDao.get(repId);
            if (bsUserInfo != null) {
                LOGGER.info("调用CRM接口绑定员工与医生 员工id={}，医生id={}", bsUserInfo.getId(), doctorId);
                cn.strong.common.base.Result result = iBindingFeignClient.addDoctor(doctorId.intValue(), repId.intValue(), repId.intValue(), bsUserInfo.getErpId());
                if (result.getCode() != 200) {
                    throw new BusinessException(ExceptionCodes.DATA_ERR);
                }
            } else {
                throw new BusinessException(ExceptionCodes.DATA_ERR);
            }
        } catch (Exception e) {
            LOGGER.error("绑定医代关系出错 doctorId={},repId={},e={}", doctorId, repId, e);
        }
    }

    @Override
    // TODO 晨康， 入参可以基础校验下
    public BsUserInfo getBsUserInfoById(Long repId) {
        try {
            BsUserInfo bsUserInfo = bsUserInfoDao.get(repId);
            if (Objects.isNull(bsUserInfo)) {
                LOGGER.error("获取bd信息失败 repId={}", repId);
                return null;
            }
            return bsUserInfo;
        } catch (Exception e) {
            LOGGER.error("获取bd信息失败 repId={},e={}", repId, e);
            return null;
        }
    }

}
