package com.drstrong.health.message.service.patient.Impl;

import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.message.config.WeChatConfig;
import com.drstrong.health.message.config.WeChatProperties;
import com.drstrong.health.message.dao.PatientDao;
import com.drstrong.health.message.model.response.dto.PatientCancelDTO;
import com.drstrong.health.message.service.patient.IPatientService;
import com.drstrong.health.redis.utils.RedisUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;


/**
 * 患者相关服务实现类
 *
 * @author gujiadi@cnstrong.cn
 * @since 2021/12/28
 */
@Service
@Slf4j
public class PatientServiceImpl implements IPatientService {


    @Autowired
    private PatientDao patientDao;

    @Autowired
    WeChatConfig weChatConfig;

    @Autowired
    private RedisUtils redisUtils;

    @Override
    public Integer getSubscribe(Long userId) {
        Ensure.that(userId).isNotNull().orThrowBusinessException(ResultStatus.PARAM_ERROR);
        Integer subscribe = patientDao.getSubscribe(userId);
        return subscribe == 0 ? 0 : 1;
    }


    private final String url = "https://api.weixin.qq.com/cgi-bin/user/info?access_token=";

    @Override
    public void initialization() {
        //1 海南公众号
        List<PatientCancelDTO> haiNan = patientDao.findAll(1);
        WeChatProperties haiNanProperties = weChatConfig.haiNanProperties();
        String accessToken = Optional.ofNullable(haiNanProperties.getAppId())
                .map(s -> this.accessTokenKey(haiNanProperties.getAppId()))
                .map(cacheKey -> (String) redisUtils.get(cacheKey))
                .orElse(null);
        String weChatUrl = url + accessToken;
        int haiNanNum = 1;
        for (PatientCancelDTO patientCancelDTO : haiNan) {
            weChatUrl = weChatUrl + "&openid=" + patientCancelDTO.getOpenId();
            String responseEntity = HttpUtil.get(weChatUrl);
            JSONObject jsonObject = JSON.parseObject(responseEntity);
            Integer subscribe = (Integer) jsonObject.get("subscribe");
            if ((Integer) jsonObject.get("errcode") == 40001) {
                break;
            }
            if (subscribe != null && subscribe == 1 && patientCancelDTO.getCancel() != 1) {
                patientDao.updateCancel(patientCancelDTO.getOpenId(), 1);
            } else if (subscribe != null && subscribe == 0 && patientCancelDTO.getCancel() == 1) {
                patientDao.updateCancel(patientCancelDTO.getOpenId(), 2);
            } else if (subscribe == null) {
                patientDao.updateCancel(patientCancelDTO.getOpenId(), 0);
            }
            if (haiNanNum++ % 1000 == 0) {
                log.info("海南公众号已初始化:{}", haiNanNum);
            }
        }
//        //2 桐庐公众号
        List<PatientCancelDTO> tongLu = patientDao.findAll(2);
        WeChatProperties tongLuProperties = weChatConfig.tongLuProperties();
        String tongLuAccessToken = Optional.ofNullable(tongLuProperties.getAppId())
                .map(s -> this.accessTokenKey(tongLuProperties.getAppId()))
                .map(cacheKey -> (String) redisUtils.get(cacheKey))
                .orElse(null);
        weChatUrl = url + tongLuAccessToken;
        int tongLuNum = 1;
        for (PatientCancelDTO patientCancelDTO : tongLu) {
            weChatUrl = weChatUrl + "&openid=" + patientCancelDTO.getOpenId();
            String responseEntity = HttpUtil.get(weChatUrl);
            JSONObject jsonObject = JSON.parseObject(responseEntity);
            Integer subscribe = (Integer) jsonObject.get("subscribe");
            if ((Integer) jsonObject.get("errcode") == 40001) {
                break;
            }
            if (subscribe != null && subscribe == 1 && patientCancelDTO.getCancel() != 1) {
                patientDao.updateCancel(patientCancelDTO.getOpenId(), 1);
            } else if (subscribe != null && subscribe == 0 && patientCancelDTO.getCancel() == 1) {
                patientDao.updateCancel(patientCancelDTO.getOpenId(), 0);
            } else if (subscribe == null) {
                patientDao.updateCancel(patientCancelDTO.getOpenId(), 0);
            }
            if (tongLuNum++ % 1000 == 0) {
                log.info("海南公众号已初始化:{}", tongLuNum);
            }
        }
    }

    private String accessTokenKey(String appId) {
        return "naiterui-wechat|ACCESSTOKEN_" + appId;
    }




}
