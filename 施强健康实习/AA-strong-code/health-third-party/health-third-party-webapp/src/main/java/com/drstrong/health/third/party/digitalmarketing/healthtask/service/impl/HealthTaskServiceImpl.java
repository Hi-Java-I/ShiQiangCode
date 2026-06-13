package com.drstrong.health.third.party.digitalmarketing.healthtask.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.PhoneUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.constant.BacklogConstant;
import com.drstrong.health.common.enums.BacklogBusinessTypeEnum;
import com.drstrong.health.common.enums.BacklogTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.mq.BacklogMqMsg;
import com.drstrong.health.third.party.digitalmarketing.common.service.IDigitalMarketingService;
import com.drstrong.health.third.party.digitalmarketing.feign.plus.UserFeignPlus;
import com.drstrong.health.third.party.digitalmarketing.healthtask.constant.HealthTaskConstant;
import com.drstrong.health.third.party.digitalmarketing.healthtask.service.IHealthTaskService;

import com.drstrong.health.third.party.digitalmarketing.healthtask.utils.CustomerIdGeneratorUtil;
import com.drstrong.health.third.party.digitalmarketing.healthtask.utils.SensitiveWordUtil;
import com.drstrong.health.third.party.digitalmarketing.healthway.properties.HealthWayProperties;
import com.drstrong.health.third.party.enums.ThirdPartyBacklogEnum;
import com.drstrong.health.third.party.enums.ThirdPartyEnum;
import com.drstrong.health.third.party.model.digitalmarketing.healthtask.request.AddBacklogRequest;
import com.drstrong.health.third.party.model.digitalmarketing.healthtask.request.ReviewUserStatusRequest;
import com.drstrong.health.third.party.model.digitalmarketing.healthtask.response.AddBacklogResponse;
import com.drstrong.health.third.party.model.digitalmarketing.healthtask.response.BuildThirdPartyUrlResponse;
import com.drstrong.health.third.party.model.digitalmarketing.healthway.response.HealthWayResult;
import com.drstrong.health.third.party.model.digitalmarketing.huiyidao.request.ProjectUserInfoRequest;
import com.drstrong.health.third.party.model.digitalmarketing.huiyidao.response.HuiYiDaoModel;
import com.drstrong.health.third.party.mq.ThirdPartyBacklogProducer;
import com.drstrong.health.third.party.sign.entity.mysql.ThirdPartyApiInformationEntity;
import com.drstrong.health.third.party.sign.service.ThirdPartyApiInformationService;
import com.drstrong.health.user.dto.response.activity.ActivityProjectDoctorDetailResponse;
import com.drstrong.health.user.enums.ActivityEnum;
import com.drstrong.health.user.vo.activity.ActivityInfoVO;
import com.drstrong.health.user.vo.activity.DigitalMarketingProjectDetailVO;
import com.drstrong.health.user.vo.doctor.DoctorVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author Zan
 * @Create 2025/3/25 11:13
 * @ClassName: HealthTaskServiceImpl
 * @Description : 施强健康提供给各个三方平台的通用ServiceImpl
 */
@Service
@Slf4j
public class HealthTaskServiceImpl implements IHealthTaskService {

    @Resource
    private HealthWayProperties healthWayProperties;

    @Resource
    private UserFeignPlus userFeignPlus;

    @Resource
    private ThirdPartyBacklogProducer thirdPartyBacklogProducer;

    @Resource
    private HttpServletRequest request;

    @Resource
    private ThirdPartyApiInformationService thirdPartyApiInformationService;

    @Resource
    private IDigitalMarketingService digitalMarketingService;

    @Override
    public AddBacklogResponse addDoctorBacklog(AddBacklogRequest backlogRequest) throws Exception {
        log.info("三方平台调用施强健康添加医生待办入参 backlogRequest:{}", backlogRequest);
        checkAddDoctorBacklogRequest(backlogRequest);
        processAddDoctorBacklogRequest(backlogRequest);
        // 查询医生信息
        DoctorVO doctorVO = userFeignPlus.queryDoctorInfoByPhone(backlogRequest.getOwnerPhone());
        if (ObjectUtil.isEmpty(doctorVO)) {
            log.info("三方平台的手机号在健康平台没有对应医生信息，backlogRequest:{}", backlogRequest);
            return null;
        }
        Long projectId = ObjectUtil.equals(ActivityEnum.DM_HEALTHWAY.getThirdPartyType(), backlogRequest.getBacklogType())
                ? ActivityEnum.DM_HEALTHWAY.getId() : ObjectUtil.equals(ActivityEnum.DM_HUIYIDAO.getThirdPartyType(), backlogRequest.getBacklogType()) ? ActivityEnum.DM_HUIYIDAO.getId() : null;
        DigitalMarketingProjectDetailVO activityProjectDetailForDigital = userFeignPlus.getActivityProjectDetailForDigital(projectId);
        if (ObjectUtil.isNull(activityProjectDetailForDigital) || ObjectUtil.isNull(activityProjectDetailForDigital.getActivityInfo())
                || CollectionUtil.isEmpty(activityProjectDetailForDigital.getActivityProjectDoctorDetails())) {
            log.info("查询CMS端待办开关失败，不进行生成待办操作，projectId:{}", projectId);
            return null;
        }
        ActivityInfoVO activityInfo = activityProjectDetailForDigital.getActivityInfo();
        if (ObjectUtil.equals(0, activityInfo.getAllBacklogFlag())) {
            // 全局待办关闭的
            log.info("CMS端全平台待办开关关闭，不进行生成待办");
            return null;
        }
        List<ActivityProjectDoctorDetailResponse> activityProjectDoctorDetails = activityProjectDetailForDigital.getActivityProjectDoctorDetails();
        List<ActivityProjectDoctorDetailResponse> doctorDetailResponseList = activityProjectDoctorDetails.stream().filter(a -> ObjectUtil.equals(doctorVO.getUcUserId(), a.getUcUserId())).distinct().collect(Collectors.toList());
        if (ObjectUtil.isEmpty(doctorDetailResponseList)) {
            log.info("该医生未加入该项目，activityProjectDoctorDetails:{}", activityProjectDoctorDetails);
            return null;
        }
        ActivityProjectDoctorDetailResponse activityProjectDoctorDetailResponse = doctorDetailResponseList.get(0);
        if (ObjectUtil.equals(0, activityProjectDoctorDetailResponse.getBacklogFlag())) {
            // 医生个人待办关闭的
            log.info("CMS端当前医生个人待办开关关闭，不进行生成待办");
            return null;
        }
        // 封装消息参数
        Date now = new Date();
        Long businessId = CustomerIdGeneratorUtil.getId();
        BacklogMqMsg backlogMqMsg = buildBacklogMqMsg(backlogRequest, doctorVO, businessId, now);
        thirdPartyBacklogProducer.sendBacklog(backlogMqMsg);
        return AddBacklogResponse.builder()
                // 待办业务ID
                .backlogId(String.valueOf(businessId))
                .createdAt(now)
                .build();
    }

    /**
     * 校验三方回调待办入参
     *
     * @param backlogRequest
     */
    private void checkAddDoctorBacklogRequest(AddBacklogRequest backlogRequest) {
        // 校验
        if (ObjectUtil.isNull(backlogRequest)) {
            throw new BusinessException("入参为空");
        }
        if (ObjectUtil.isNull(backlogRequest.getBacklogType())) {
            throw new BusinessException("backlogType不能为空");
        }
        if (StrUtil.isEmpty(backlogRequest.getOwnerPhone())) {
            throw new BusinessException("ownerPhone不能为空");
        }
        if (!PhoneUtil.isMobile(backlogRequest.getOwnerPhone())) {
            throw new BusinessException("ownerPhone手机号码格式有误");
        }
        if (ObjectUtil.isNull(backlogRequest.getBacklogOwnerType())) {
            throw new BusinessException("backlogOwnerType不能为空");
        }
        if (StrUtil.isEmpty(backlogRequest.getBacklogContent())) {
            throw new BusinessException("backlogContent不能为空");
        }
        if (backlogRequest.getBacklogContent().length() > HealthTaskConstant.BACKLOG_CONTENT_MAX_LENGTH) {
            throw new BusinessException("backlogContent不能大于500字符");
        }
        if (ObjectUtil.isNull(backlogRequest.getExpiredTime())) {
            throw new BusinessException("expiredTime不能为空");
        }
        // 长度限制
        if (StrUtil.isNotEmpty(backlogRequest.getBacklogTitle()) && backlogRequest.getBacklogTitle().length() > HealthTaskConstant.BACKLOG_TITLE_MAX_LENGTH) {
            throw new BusinessException("backlogTitle不能大于50字符");
        }
        if (StrUtil.isNotEmpty(backlogRequest.getBacklogSubTitle()) && backlogRequest.getBacklogSubTitle().length() > HealthTaskConstant.BACKLOG_SUB_TITLE_MAX_LENGTH) {
            throw new BusinessException("backlogSubTitle不能大于50字符");
        }
    }

    /**
     * 处理默认值 or 敏感词
     *
     * @param backlogRequest
     */
    private void processAddDoctorBacklogRequest(AddBacklogRequest backlogRequest) {
        // 默认值
        if (StrUtil.isEmpty(backlogRequest.getBacklogTitle())) {
            backlogRequest.setBacklogTitle(HealthTaskConstant.DEFAULT_BACKLOG_TITLE);
        }
        if (StrUtil.isEmpty(backlogRequest.getBacklogSubTitle())) {
            backlogRequest.setBacklogSubTitle(HealthTaskConstant.DEFAULT_BACKLOG_TITLE);
        }
        if (ObjectUtil.isNull(backlogRequest.getOperation())) {
            // 默认是生成待办1
            backlogRequest.setOperation(HealthTaskConstant.DEFAULT_OPERATION);
        }
        // 敏感词处理
        if (StrUtil.isNotEmpty(backlogRequest.getBacklogTitle())) {
            backlogRequest.setBacklogTitle(SensitiveWordUtil.replaceSensitiveWord(backlogRequest.getBacklogTitle(), '*'));
        }
        if (StrUtil.isNotEmpty(backlogRequest.getBacklogSubTitle())) {
            backlogRequest.setBacklogSubTitle(SensitiveWordUtil.replaceSensitiveWord(backlogRequest.getBacklogSubTitle(), '*'));
        }
        if (StrUtil.isNotEmpty(backlogRequest.getBacklogContent())) {
            backlogRequest.setBacklogContent(SensitiveWordUtil.replaceSensitiveWord(backlogRequest.getBacklogContent(), '*'));
        }
    }

    /**
     * 组装待办MQ消息体
     *
     * @param backlogRequest
     * @param doctorVO
     * @param businessId
     * @param now
     * @return
     * @throws ParseException
     */
    private BacklogMqMsg buildBacklogMqMsg(AddBacklogRequest backlogRequest, DoctorVO doctorVO, Long businessId, Date now) throws Exception {
        return new BacklogMqMsg()
                .setBacklogType(BacklogTypeEnum.THIRD_PARTY_HEALTH_TASK.getValue())
                .setBacklogOperation(ThirdPartyBacklogEnum.getConvertBacklogOperation(backlogRequest.getOperation()))
                .setOwnerId(doctorVO.getId())
                .setUcOwnerId(doctorVO.getUcUserId())
                .setBacklogOwnerType(BacklogConstant.BACKLOG_OWNER_TYPE_DOCTOR)
                .setBusinessType(ObjectUtil.equals(ThirdPartyEnum.HEALTH_WAY.getValue(), backlogRequest.getBacklogType())
                        ? BacklogBusinessTypeEnum.HEALTH_WAY_THIRD_PARTY_HEALTH_TASK.getValue() : ObjectUtil.equals(ThirdPartyEnum.HUI_YI_DAO.getValue(), backlogRequest.getBacklogType()) ? BacklogBusinessTypeEnum.HUI_YI_DAO_THIRD_PARTY_HEALTH_TASK.getValue() : -1)
                .setPriority(BacklogConstant.PRIORITY_DEFAULT)
                .setBusinessStatus(BacklogConstant.BACKLOG_STATUS_TODO)
                .setBacklogTitle(StrUtil.isEmpty(backlogRequest.getBacklogTitle()) ? "待办" : backlogRequest.getBacklogTitle())
                .setBacklogSubTitle(StrUtil.isEmpty(backlogRequest.getBacklogSubTitle()) ? "待办" : backlogRequest.getBacklogSubTitle())
                .setBacklogUrl(buildThirdPartyUrl(null, doctorVO.getName(), doctorVO.getPhone(), backlogRequest.getBacklogUrl()).getUrl())
                .setBacklogContent(backlogRequest.getBacklogContent())
                .setBusinessId(businessId)
                .setBacklogToIdentity(UserTypeEnum.DOCTOR.getValue())
                .setBacklogToUserId(doctorVO.getUcUserId())
                .setExpiredTime(HealthTaskConstant.EXPIRED_TIME_FORMATTER.parse(backlogRequest.getExpiredTime()))
                .setRemark(backlogRequest.getProjectId())
                .setCreatedByIdentity(UserTypeEnum.DOCTOR.getValue())
                .setCreatedAt(now)
                .setChangedAt(now);
    }

    /**
     * 通用拼接三方URL免登录方法
     *
     * @param thirdPartyType
     * @param username
     * @param mobile
     * @param thirdPartyUrl
     * @return
     * @throws Exception
     */
    @Override
    public BuildThirdPartyUrlResponse buildThirdPartyUrl(Integer thirdPartyType, String username, String mobile, String thirdPartyUrl) throws Exception {
        BuildThirdPartyUrlResponse response = new BuildThirdPartyUrlResponse();
        if (ObjectUtil.isNull(thirdPartyType)) {
            String apiKey = request.getHeader("X-Api-Key");
            ThirdPartyApiInformationEntity thirdPartyApiInformation = thirdPartyApiInformationService.getSecretByKey(apiKey);
            if (ObjectUtil.isNull(thirdPartyApiInformation)) {
                return response;
            }
            thirdPartyType = thirdPartyApiInformation.getThirdPartyFlag();
        }
        if (ObjectUtil.equals(ThirdPartyEnum.HEALTH_WAY.getValue(), thirdPartyType)) {
            // 健康之路（免登录URL拼接）
            thirdPartyUrl = healthWayProperties.getSingleSignUrl() + "?point=yaoqi&thirdPartyUserId=" + mobile + "&appId=" + healthWayProperties.getAppId() + "&sourceType=1";
        } else if (ObjectUtil.equals(ThirdPartyEnum.HUI_YI_DAO.getValue(), thirdPartyType)) {
            // 判断一下慧医道（拼接一下免登录逻辑）
            ProjectUserInfoRequest request = new ProjectUserInfoRequest();
            request.setUserName(username);
            request.setMobile(mobile);
            HuiYiDaoModel huiYiDaoModel = digitalMarketingService.projectUserInfo(request);
            if (StrUtil.isNotEmpty(huiYiDaoModel.getAccess_token())) {
                thirdPartyUrl = appendThirdPartyUrl(thirdPartyUrl, huiYiDaoModel.getAccess_token());
            }
        }
        response.setUrl(thirdPartyUrl);
        return response;
    }

    private String appendThirdPartyUrl(String originalUrl, String token) throws UnsupportedEncodingException {
        // 对 token 进行 URL 编码（替换 + 为 %20）
        String encodedToken = URLEncoder.encode(token, String.valueOf(StandardCharsets.UTF_8))
                .replace("+", "%20");

        // 分割原始 URL 的 hash 部分
        int hashIndex = originalUrl.indexOf('#');
        String basePart = (hashIndex != -1) ?
                originalUrl.substring(0, hashIndex) : originalUrl;
        String hashPart = (hashIndex != -1) ?
                originalUrl.substring(hashIndex) : "";

        // 处理查询参数拼接
        StringBuilder result = new StringBuilder(basePart);
        if (basePart.contains("?")) {
            // 已有查询参数：插入到第一个 ? 之后，保持参数在最前端
            int queryStart = basePart.indexOf('?');
            result.insert(queryStart + 1, "pc_check_token=" + encodedToken + "&");
        } else {
            // 无查询参数：直接追加
            result.append("?pc_check_token=").append(encodedToken);
        }

        // 重新拼接 hash 部分
        return result.append(hashPart).toString();
    }

    @Override
    public void reviewUserStatus(List<ReviewUserStatusRequest> userStatusRequestList) {
        log.info("三方平台调用施强健康保存审核用户状态入参 userStatusRequestList:{}", userStatusRequestList);
        String apiKey = request.getHeader("X-Api-Key");
        userFeignPlus.reviewUserStatus(apiKey, userStatusRequestList);
    }

    @Override
    public HealthWayResult healthWayHandshake(String thirdPartyUserId, String ts, String sign, String state) {
        log.info("HealthTaskServiceImpl.healthWayHandshake thirdPartyUserId:{}, ts:{}, sign:{}, state:{}", thirdPartyUserId, ts, sign, state);
        try {
            String appId = healthWayProperties.getAppId();
            String secret = healthWayProperties.getSecret();
            String shaHex = org.apache.commons.codec.digest.DigestUtils.shaHex(thirdPartyUserId + ts + appId + secret).toUpperCase();
            shaHex = shaHex.toLowerCase();
            //判断thirdPartyUserId是否贵方的账号
            if (ObjectUtil.notEqual(shaHex, sign)) {
                // 说明校验不通过
                log.info("三方平台二次握手，签名校验不通过，thirdPartyUserId:{}, ts:{}, sign:{}, state:{}", thirdPartyUserId, ts, sign, state);
                return HealthWayResult.fail("-100001", "签名校验失败");
            }
            // 校验通过（判断该手机号能否查找到对应的医生信息）
            DoctorVO doctorVO = userFeignPlus.queryDoctorInfoByPhone(thirdPartyUserId);
            if (ObjectUtil.isEmpty(doctorVO)) {
                log.info("三方平台的手机号在健康平台没有对应医生信息，thirdPartyUserId:{}", thirdPartyUserId);
                return HealthWayResult.fail("-10000", "账号不存在");
            } else {
                log.info("三方平台的手机号在健康平台有对应医生信息，成功 doctorVO:{}, thirdPartyUserId:{}, ts:{}, sign:{}, state:{}", doctorVO, thirdPartyUserId, ts, sign, state);
                return HealthWayResult.success("10000", "成功", doctorVO.getName(), doctorVO.getPhone(), String.valueOf(doctorVO.getGender()), doctorVO.getIdNo());
            }
        } catch (Exception e) {
            log.error("HealthTaskServiceImpl.healthWayHandshake error e:", e);
            return HealthWayResult.fail("-100002", "网络错误");
        }
    }
}
