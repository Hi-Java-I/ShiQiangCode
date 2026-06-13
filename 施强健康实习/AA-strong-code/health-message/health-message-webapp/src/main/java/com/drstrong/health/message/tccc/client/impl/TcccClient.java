package com.drstrong.health.message.tccc.client.impl;


import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.message.mq.systemalarm.SystemAlarmProducer;
import com.drstrong.health.message.tccc.client.ITcccClient;
import com.drstrong.health.message.tccc.config.FixedTelephoneProperties;
import com.drstrong.health.message.tccc.config.TencentCloudProperties;
import com.drstrong.health.message.tccc.constant.Constants;
import com.drstrong.health.message.tccc.dto.CreateSeatDTO;
import com.drstrong.health.message.tccc.entity.TcccSeat;
import com.drstrong.health.message.tccc.enums.TcccOperateTypeEnum;
import com.drstrong.health.message.tccc.enums.TcccUseMobileAcceptEnum;
import com.drstrong.health.message.tccc.mapper.TcccSeatMapper;
import com.drstrong.health.message.tccc.service.ITccUserSeatLogService;
import com.drstrong.health.third.party.enums.ThirdPartyEnum;
import com.tencentcloudapi.ccc.v20200210.CccClient;
import com.tencentcloudapi.ccc.v20200210.models.*;
import com.tencentcloudapi.common.Credential;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Map;
import java.util.Optional;

/**
 * @author lx
 * @date 2023/2/2 16:06
 */
@Slf4j
@Component
public class TcccClient implements ITcccClient {

    private CccClient cccClient;

    @Autowired
    private TencentCloudProperties tencentCloudProperties;

    @Autowired
    private FixedTelephoneProperties fixedTelephoneProperties;

    @Autowired
    private SystemAlarmProducer systemAlarmProducer;

    @Autowired
    private TcccSeatMapper tcccSeatMapper;

    @Resource
    private ITccUserSeatLogService itccUserSeatLogService;

    /**
     * 用户类型和tccc技能组id映射
     * 暂根据用户类型确定技能组，技能组id可以在tccc管理界面查到
     */
    @Value("#{${tccc.userTypeSkillGroupIdMapNew}}")
    private Map<Integer, Map<Integer, String>> userTypeSkillGroupIdMap;

    @PostConstruct
    public void init(){
        Credential cred = new Credential(tencentCloudProperties.getSecretId(), tencentCloudProperties.getSecretKey());
        cccClient = new CccClient(cred, "ap-shanghai");
    }

    /**
     * 获取坐席登录token，客户端唤起小程序拨打电话时，需要坐席点的登录token
     * 由于每次登录时token都不一样，腾讯建议不要缓存此token，什么时候要什么时候取
     * 参考：https://cloud.tencent.com/document/product/679/49227
     *
     * @param seatEmail 坐席电子邮件
     * @return {@link String}
     */
    @Override
    public String getSeatLoginToken(String seatEmail){
        if (StringUtils.isEmpty(seatEmail)) {
            throw new BusinessException("坐席邮箱不能为空");
        }
        CreateSDKLoginTokenRequest request = new CreateSDKLoginTokenRequest();
        request.setSdkAppId(tencentCloudProperties.getSdkAppId());
        request.setSeatUserId(seatEmail);

        String requestJsonStr = JSONUtil.toJsonStr(request);
        CreateSDKLoginTokenResponse response = null;
        try {
            StopWatch stopWatch = new StopWatch();
            stopWatch.start();
            log.info("获取坐席登录token， param={}", requestJsonStr);
            response = cccClient.CreateSDKLoginToken(request);
            stopWatch.stop();
            log.info("获取坐席登录token， cost={}ms, result={}", stopWatch.getLastTaskTimeMillis(), JSONUtil.toJsonStr(response));

            String responseToken = response.getToken();
            if (StringUtils.isEmpty(responseToken)) {
                throw new BusinessException("操作失败，请重新尝试");
            }
            return responseToken;
        } catch (Exception e) {
            log.error("获取坐席登录token异常， param={}", requestJsonStr, e);
            systemAlarmProducer.sendSystemAlarm(ThirdPartyEnum.TENCENT_CLOUD.getValue(), "获取客服登录token【cccClient.CreateSDKLoginToken()】", requestJsonStr, e.getMessage(), 1);
            throw new BusinessException("操作失败，请重新尝试");
        }
    }

    /**
     * 注册tccc坐席
     * 参考：https://cloud.tencent.com/document/product/679/49677
     *
     * @param createSeatDTO
     * @param useMobileAccept     是否开启手机接听
     * @return boolean
     */
    @Override
    public boolean registerOneSeat(CreateSeatDTO createSeatDTO, boolean useMobileAccept){
        CreateStaffRequest createStaffRequest = buildCreateStaffRequest(createSeatDTO);
        CreateStaffResponse createStaffResponse = null;
        String createStaffRequestJsonStr = JSONUtil.toJsonStr(createStaffRequest);
        try {
            StopWatch stopWatch = new StopWatch();
            stopWatch.start("注册tccc");
            log.info("注册tccc坐席，param={}", createStaffRequestJsonStr);
            createStaffResponse = cccClient.CreateStaff(createStaffRequest);
            stopWatch.stop();
            log.info("注册tccc坐席，cost={}ms, result={}", stopWatch.getLastTaskTimeMillis(), JSONUtil.toJsonStr(createStaffResponse));


            ErrStaffItem[] errorStaffList = createStaffResponse.getErrorStaffList();
            if (errorStaffList == null || errorStaffList.length == 0) {
                stopWatch.start("注册tccc成功后");

                if (StrUtil.isNotEmpty(createSeatDTO.getPhone())) {
                    // 1.注册成功后，客户手机号申请运行商白名单号码
                    applyWhiteListPhoneNumber(new String[]{createSeatDTO.getPhone()});

                    // 2.注册成功后，更新客服信息，开启坐席手机接听；腾讯云暂不支持注册时设置此信息
                    if (useMobileAccept){
                        turnOnSeatUseMobileAccept(createSeatDTO.getEmail());
                    }
                }

                //注册日志
                itccUserSeatLogService.saveRegisterTccUserSeatLog(createSeatDTO, "注册成功", TcccOperateTypeEnum.REGISTER_SEAT);

                // 3.注册成功后，坐席绑定技能组
                // 根据用户角色获取tccc的技能组id
                Map<Integer, String> map = userTypeSkillGroupIdMap.get(createSeatDTO.getUserRole());
                Long[] objects = map.values().stream().map(s -> Long.parseLong(s.trim())).distinct().toArray(Long[]::new);
                seatBindSkillGroup(createSeatDTO.getEmail(), objects);

                stopWatch.stop();
                log.info("注册tccc坐席成功后，cost={}ms, totalCost={}ms", stopWatch.getLastTaskTimeMillis(), stopWatch.getTotalTimeMillis());
                return true;
            }else{
                //注册失败，保存到日志记录
                itccUserSeatLogService.saveRegisterTccUserSeatLog(createSeatDTO, JSONUtil.toJsonStr(errorStaffList), TcccOperateTypeEnum.REGISTER_SEAT);
            }
            log.error("注册tccc坐席失败，errorStaffList={}", JSONUtil.toJsonStr(errorStaffList));
            return false;
        } catch (Exception ex){
            log.error("注册tccc坐席异常，param={}", createStaffRequestJsonStr, ex.getMessage());
            itccUserSeatLogService.saveRegisterTccUserSeatLog(createSeatDTO, Optional.ofNullable(ex.getMessage()).orElse("未知异常"), TcccOperateTypeEnum.REGISTER_SEAT);
            systemAlarmProducer.sendSystemAlarm(ThirdPartyEnum.TENCENT_CLOUD.getValue(), "注册客服【cccClient.CreateStaff()】", createStaffRequestJsonStr, ex.getMessage(), 1);
        }
        return false;
    }



    /**
     * 修改坐席信息
     * 参考：https://cloud.tencent.com/document/product/679/76322
     *
     * @param modifyStaffRequest
     * @return boolean
     */
    @Override
    public boolean modifySeat(ModifyStaffRequest modifyStaffRequest){
        if (StringUtils.isEmpty(modifyStaffRequest.getEmail())) {
            throw new BusinessException("客服邮箱不能为空");
        }
        modifyStaffRequest.setSdkAppId(tencentCloudProperties.getSdkAppId());
        String requestJsonStr = JSONUtil.toJsonStr(modifyStaffRequest);
        ModifyStaffResponse modifyStaffResponse;
        try {
            StopWatch stopWatch = new StopWatch();
            stopWatch.start();
            log.info("修改tccc坐席，param={}", requestJsonStr);
            modifyStaffResponse = cccClient.ModifyStaff(modifyStaffRequest);
            stopWatch.stop();
            log.info("修改tccc坐席，cost={}ms, result={}", stopWatch.getLastTaskTimeMillis(), JSONUtil.toJsonStr(modifyStaffResponse));
            return true;
        } catch (Exception e){
            log.error("修改tccc坐席异常，param={}", requestJsonStr, e);
            systemAlarmProducer.sendSystemAlarm(ThirdPartyEnum.TENCENT_CLOUD.getValue(), "修改客服【cccClient.ModifyStaff()】", requestJsonStr, e.getMessage(), 1);
        }
        return false;
    }

    /**
     * 申请运营商白名单号码
     * 客服注册后，必须将自己的手机号添加到运行商白名单中，否者不能使用手机接听功能
     * 参考：https://cloud.tencent.com/document/product/679/83127
     *
     * @param calleePhones 被叫手机号，不带0086前缀
     * @return boolean
     */
    @Override
    public boolean applyWhiteListPhoneNumber(String[] calleePhones){
        CreateCarrierPrivilegeNumberApplicantRequest request = buildCreateCarrierPrivilegeNumberApplicantRequest(calleePhones);
        String requestJsonStr = JSONUtil.toJsonStr(request);
        CreateCarrierPrivilegeNumberApplicantResponse response;
        try {
            StopWatch stopWatch = new StopWatch();
            stopWatch.start();
            log.info("申请运营商白名单号码，param={}", requestJsonStr);
            response = cccClient.CreateCarrierPrivilegeNumberApplicant(request);
            stopWatch.stop();
            log.info("申请运营商白名单号码，cost={}ms, result={}", stopWatch.getLastTaskTimeMillis(), JSONUtil.toJsonStr(response));
            return true;
        } catch (Exception e){
            log.error("申请运营商白名单号码异常，param={}", requestJsonStr, e);
            // 腾讯云SDK异常 + 包含重复关键词
            boolean isDuplicateError = e instanceof com.tencentcloudapi.common.exception.TencentCloudSDKException
                    && e.getMessage() != null
                    && e.getMessage().contains("已存在重复的白名单号码");
            if (!isDuplicateError) {
                systemAlarmProducer.sendSystemAlarm(ThirdPartyEnum.TENCENT_CLOUD.getValue(), "申请运营商白名单【cccClient.CreateCarrierPrivilegeNumberApplicant()】", requestJsonStr, e.getMessage(), 1);
            }
        }
        return false;
    }

    /**
     * 客服绑定技能组
     *
     * @param seatEmail     坐席电子邮件
     * @param skillGroupIds 技能组id
     * @return boolean
     */
    @Override
    public boolean seatBindSkillGroup(String seatEmail, Long[] skillGroupIds){
        BindStaffSkillGroupListRequest request = new BindStaffSkillGroupListRequest();
        request.setSdkAppId(tencentCloudProperties.getSdkAppId());
        request.setStaffEmail(seatEmail);
        request.setSkillGroupList(skillGroupIds);

        String requestJsonStr = JSONUtil.toJsonStr(request);
        BindStaffSkillGroupListResponse response;
        try {
            StopWatch stopWatch = new StopWatch();
            stopWatch.start();
            log.info("坐席绑定技能组，param={}", requestJsonStr);
            response = cccClient.BindStaffSkillGroupList(request);
            stopWatch.stop();
            log.info("坐席绑定技能组，cost={}ms, result={}", stopWatch.getLastTaskTimeMillis(), JSONUtil.toJsonStr(response));
            return true;
        }  catch (Exception e){
            log.error("坐席绑定技能组异常，param={}", requestJsonStr, e);
            systemAlarmProducer.sendSystemAlarm(ThirdPartyEnum.TENCENT_CLOUD.getValue(), "客服绑定技能组【cccClient.BindStaffSkillGroupList()】", requestJsonStr, e.getMessage(), 1);
        }
        return false;
    }

    @Override
    public String createSDKLoginToken() {
        log.info("创建 SDK 登录 Token, user:{}, role:{}", UserUtil.getUserId(), UserUtil.getRole());
        LambdaQueryWrapper<TcccSeat> wrapper = Wrappers.<TcccSeat>lambdaQuery()
                .eq(TcccSeat::getSeatType, UserUtil.getRole())
                .eq(TcccSeat::getSeatUcUserId, UserUtil.getUserId())
                .eq(TcccSeat::getDeleteFlag, YesNoEnum.NO.getValue());
        TcccSeat tcccSeat = tcccSeatMapper.selectOne(wrapper);
        if (tcccSeat == null) {
            return StrUtil.EMPTY;
        }
        CreateSDKLoginTokenRequest req = new CreateSDKLoginTokenRequest();
        req.setSdkAppId(tencentCloudProperties.getSdkAppId());
        req.setSeatUserId(tcccSeat.getSeatEmail());

        String requestJsonStr = JSONUtil.toJsonStr(req);

        try {
            StopWatch stopWatch = new StopWatch();
            stopWatch.start();
            log.info("创建 SDK 登录 Token，param={}", requestJsonStr);
            CreateSDKLoginTokenResponse resp = cccClient.CreateSDKLoginToken(req);
            stopWatch.stop();
            log.info("创建 SDK 登录 Token，，cost={}ms, result={}", stopWatch.getLastTaskTimeMillis(), JSONUtil.toJsonStr(resp));
            return resp.getSdkURL();
        } catch (Exception e) {
            log.error("创建 SDK 登录 Token，param={}", requestJsonStr, e);
            systemAlarmProducer.sendSystemAlarm(ThirdPartyEnum.TENCENT_CLOUD.getValue(), "创建 SDK 登录 Token【cccClient.CreateSDKLoginToken()】", requestJsonStr, e.getMessage(), 1);
            throw new BusinessException("操作失败，请重新尝试");
        }
    }

    @Override
    public String createSDKLoginTokenV2() {
        log.info("创建 SDK 登录 Token, user:{}, role:{}", UserUtil.getUserId(), UserUtil.getRole());
        LambdaQueryWrapper<TcccSeat> wrapper = Wrappers.<TcccSeat>lambdaQuery()
                .eq(TcccSeat::getSeatType, UserUtil.getRole())
                .eq(TcccSeat::getSeatUcUserId, UserUtil.getUserId())
                .eq(TcccSeat::getDeleteFlag, YesNoEnum.NO.getValue());
        TcccSeat tcccSeat = tcccSeatMapper.selectOne(wrapper);
        if (tcccSeat == null) {
            return StrUtil.EMPTY;
        }
        CreateSDKLoginTokenRequest req = new CreateSDKLoginTokenRequest();
        req.setSdkAppId(tencentCloudProperties.getSdkAppId());
        req.setSeatUserId(tcccSeat.getSeatEmail());

        String requestJsonStr = JSONUtil.toJsonStr(req);

        try {
            StopWatch stopWatch = new StopWatch();
            stopWatch.start();
            log.info("创建 SDK 登录 Token，param={}", requestJsonStr);
            CreateSDKLoginTokenResponse resp = cccClient.CreateSDKLoginToken(req);
            stopWatch.stop();
            log.info("创建 SDK 登录 Token，，cost={}ms, result={}", stopWatch.getLastTaskTimeMillis(), JSONUtil.toJsonStr(resp));
            if (AccountTypeEnum.isDoctor(UserUtil.getRole()) || AccountTypeEnum.isAssistant(UserUtil.getRole())) {
                return resp.getToken();
            }
            return resp.getSdkURL();
        } catch (Exception e) {
            log.error("创建 SDK 登录 Token，param={}", requestJsonStr, e);
            systemAlarmProducer.sendSystemAlarm(ThirdPartyEnum.TENCENT_CLOUD.getValue(), "创建 SDK 登录 Token【cccClient.CreateSDKLoginToken()】", requestJsonStr, e.getMessage(), 1);
            throw new BusinessException("操作失败，请重新尝试");
        }
    }

    @Override
    public void hangUpCall(String sessionId) {
        HangUpCallRequest hangUpCallRequest = new HangUpCallRequest();
        hangUpCallRequest.setSessionId(sessionId);
        hangUpCallRequest.setSdkAppId(tencentCloudProperties.getSdkAppId());
        try {

            StopWatch stopWatch = new StopWatch();
            stopWatch.start();
            log.info("挂断电话，hangUpCallRequest={}", hangUpCallRequest);

            HangUpCallResponse hangUpCallResponse = cccClient.HangUpCall(hangUpCallRequest);
            stopWatch.stop();
            log.info("挂断电话，cost={}ms, result={}", stopWatch.getLastTaskTimeMillis(), JSONUtil.toJsonStr(hangUpCallResponse));
        } catch (Exception e) {
            log.error("挂断电话，param={}", hangUpCallRequest, e);
            throw new BusinessException("操作失败，请重新尝试");
        }
    }

    private CreateCarrierPrivilegeNumberApplicantRequest buildCreateCarrierPrivilegeNumberApplicantRequest(String[] calleePhones){
        CreateCarrierPrivilegeNumberApplicantRequest request = new CreateCarrierPrivilegeNumberApplicantRequest();
        request.setSdkAppId(tencentCloudProperties.getSdkAppId());
        // 此处的主叫，指的是杭州电信分配的固定电话号码，从配置文件中读取，配置文件中的固定电话已经添加0086前缀
        request.setCallers(fixedTelephoneProperties.getTelephones());
        if (calleePhones == null) {
            throw new BusinessException("申请运营商白名单号码，手机号不能为空");
        }
        // 客服是被叫方
        request.setCallees(Arrays.stream(calleePhones).map(phone -> Constants.PHONE_PREFIX + phone).toArray(String[]::new));
        return request;
    }

    private boolean turnOnSeatUseMobileAccept(String seatEmail){
        if (StringUtils.isEmpty(seatEmail)) {
            throw new BusinessException("客服邮箱不能为空");
        }
        ModifyStaffRequest modifyStaffRequest = new ModifyStaffRequest();
        modifyStaffRequest.setEmail(seatEmail);
        modifyStaffRequest.setUseMobileAccept(Long.valueOf(TcccUseMobileAcceptEnum.ALWAYS.getValue()));
        return modifySeat(modifyStaffRequest);
    }

    private CreateStaffRequest buildCreateStaffRequest(CreateSeatDTO createSeatDTO){
        SeatUserInfo seatUserInfo = buildSeatUserInfo(createSeatDTO);
        CreateStaffRequest createStaffRequest = new CreateStaffRequest();
        createStaffRequest.setSdkAppId(tencentCloudProperties.getSdkAppId());
        // 客服信息，个数不超过 10
        createStaffRequest.setStaffs(new SeatUserInfo[]{seatUserInfo});
        createStaffRequest.setSendPassword(false);
        return createStaffRequest;
    }

    private SeatUserInfo buildSeatUserInfo(CreateSeatDTO createSeatDTO){
        SeatUserInfo seatUserInfo = new SeatUserInfo();
        // 客服邮箱，也是客服账号在tccc的唯一标识，必填
        seatUserInfo.setMail(createSeatDTO.getEmail());
        // 客服姓名，必填
        seatUserInfo.setName(createSeatDTO.getName());
        // 客服工号，必填
        seatUserInfo.setStaffNumber(createSeatDTO.getStaffNumber());
        // 客服手机号，带0086前缀，非必填，但是患者回拨功能此字段不能为空
        if (StrUtil.isNotEmpty(createSeatDTO.getPhone())) {
            seatUserInfo.setPhone(Constants.PHONE_PREFIX + createSeatDTO.getPhone());
        }
        // 已和腾讯人员确定，此处设置技能组信息无效
//        String skillGroupName = TcccSkillGroupEnum.getNameByValue(UserUtil.getRole());
//        seatUserInfo.setSkillGroupNameList(new String[]{skillGroupName});
        return seatUserInfo;
    }
}
