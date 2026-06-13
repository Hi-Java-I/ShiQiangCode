package com.drstrong.health.im.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.im.constants.CommonConstant;
import com.drstrong.health.im.domain.mongo.ImGroup;
import com.drstrong.health.im.manager.ImUserManager;
import com.drstrong.health.im.service.IUserService;
import com.drstrong.health.im.service.mongo.ImGroupMongoService;
import com.drstrong.health.im.util.EmUtils;
import com.drstrong.health.imapi.domain.dto.EmUserDTO;
import com.drstrong.health.imapi.domain.vo.EmUserVO;
import com.easemob.im.server.api.token.Token;
import com.easemob.im.server.model.EMUser;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;

@Slf4j
@Service
public class UserServiceImpl implements IUserService {

    @Autowired
    ImUserManager imUserManager;

    @Autowired
    ImGroupMongoService imGroupMongoService;

    @Autowired
    RestTemplate restTemplate;

    @Autowired
    EmUtils emUtils;

    @Value("${im.easemob.base-uri}")
    private String emHost;

    @Value("${im.easemob.appkey}")
    private String appkey;

    @Override
    public CommonResponse initRegister(EmUserDTO emUser) {
        if (emUser.getAccountType() == null) {
            return CommonResponse.fail("用户类型不能为空");
        }
        return imUserManager.initRegister(emUser);
    }

    @Override
    public CommonResponse register(EmUserDTO emUser) {
        // 查询是否存在
        UserTypeEnum userType = EmUtils.getUserTypeByAccountType(emUser.getAccountType());
        CommonResponse<EMUser> one = this.getOne(String.valueOf(emUser.getUserId()), userType);
        if (one != null && one.isSuccess()) {
            return CommonResponse.success("用户已注册环信，不需要重复注册");
        }
        return imUserManager.register(emUser);
    }

    @Override
    public CommonResponse<Token> getToken(EmUserDTO emUser) {
        return imUserManager.getToken(emUser);
    }

    @Override
    public CommonResponse<EMUser> getOne(String userId, UserTypeEnum type) {
        return imUserManager.getOne(userId, type);
    }

    @Override
    public CommonResponse initDelete(String userId, UserTypeEnum type) {
        return imUserManager.initDelete(userId, type);
    }

    @Override
    public CommonResponse delete(String userId, UserTypeEnum type) {
        return imUserManager.delete(userId, type);
    }

    @Override
    public CommonResponse<EmUserVO> getPatientOnlineInfoWithGroupId(String groupId) {
        ImGroup imGroup = imGroupMongoService.getGroupByGroupIdIgnoreLogicDelete(groupId);
        if (imGroup == null) {
            return CommonResponse.fail("该群组不存在");
        }
        Integer groupType = imGroup.getGroupType();
        if (groupType == CommonConstant.GROUP_DOCTOR_TEAM) {
            return CommonResponse.fail("医生团队群，不存在患者");
        }
        String patientId = "";
        Long ucDoctorId = 0L;
        if (groupType == CommonConstant.GROUP_DOCTOR_PATIENT) {
            // 医患群，群主是医生，患者用户中心id冗余在groupBusinessId属性上
            patientId = imGroup.getGroupBusinessId();
            ucDoctorId = imGroup.getOwner();
        }
        if (groupType == CommonConstant.GROUP_PATIENT_DA) {
            // 医助和患者群，群主是患者，owner属性可以获取患者用户中心id
            patientId = String.valueOf(imGroup.getOwner());
        }
        if (StringUtils.isEmpty(patientId)) {
            return CommonResponse.fail("未查询到患者id");
        }
        Boolean online = imUserManager.getUserOnlineStatus(patientId, UserTypeEnum.PATIENT);
        return CommonResponse.success(new EmUserVO(patientId, ucDoctorId, online));
    }

    @Override
    public CommonResponse setEmUserNickname(EmUserDTO user) {

        UserTypeEnum userType = EmUtils.getUserTypeByAccountType(user.getAccountType());
        String emUserId = UserUtil.getEmUserId(user.getUserId(), userType);
        String url = emUtils.getEmUrl(String.format("users/%d", emUserId));

        //获取token fixme 先存redis中获取，没有再请求，频发请求这个接口会封号
        String token = emUtils.getAdminToken();

        OkHttpClient okHttpClient = new OkHttpClient();

        MediaType jsonMediaType = MediaType.parse("application/json; charset=utf-8");
        JSONObject json = new JSONObject();
        json.put("nickname", user.getUsername());
        RequestBody requestBody = RequestBody.create(jsonMediaType, String.valueOf(json));

        Request request = new Request.Builder().url(url).
                addHeader("Authorization", token).put(requestBody).build();
        Call call = okHttpClient.newCall(request);
        try {
            Response execute = call.execute();
            log.info("设置环信用户昵称成功，response：[{}]", execute);
        } catch (IOException e) {
            e.printStackTrace();
            log.info("设置环信用户昵称成功失败");
        }
        return CommonResponse.success();
    }

    @Override
    public CommonResponse updateEmUser(EmUserDTO user) {
        if (StringUtils.isEmpty(user.getUsername()) && StringUtils.isEmpty(user.getHeadUrl())) {
            return CommonResponse.fail("姓名或头像不能为空");
        }
        imGroupMongoService.updateEmUser(user);
        return CommonResponse.success();
    }
}
