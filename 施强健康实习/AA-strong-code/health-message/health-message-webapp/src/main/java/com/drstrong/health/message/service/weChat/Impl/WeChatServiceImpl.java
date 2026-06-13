package com.drstrong.health.message.service.weChat.Impl;

import cn.hutool.core.bean.BeanUtil;
import com.drstrong.health.message.fegin.model.ByteUploadRequest;
import com.drstrong.health.message.model.request.GenerateMiniQrCodeRequest;
import com.drstrong.health.message.model.weChat.SubscribeMsg;
import com.drstrong.health.message.model.weChat.WxaCodeMsg;
import com.drstrong.health.message.remote.FileRemotePlus;
import com.drstrong.health.message.service.weChat.IAccessTokenService;
import com.drstrong.health.message.service.weChat.IWeChatService;
import com.drstrong.health.message.util.WeChatApiUtil;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * 微信服务实现类
 *
 * @author gujiadi@cnstrong.cn
 * @since 2021/12/24
 */
@Slf4j
@Service
public class WeChatServiceImpl implements IWeChatService {

    private static final String JPG = ".jpg";

    @Autowired
    IAccessTokenService accessTokenService;

    @Autowired
    FileRemotePlus fileRemotePlus;

    @Value("${wechat.access.switch:false}")
    private boolean accessSwitch;

    @Value("${wechat.mini.env.version:release}")
    private String envVersion;

    @Override
    public void sendSubscribeMessage(String openId, String templateId, String page, Map<String, Object> data, Map<String, String> customColor) {
        SubscribeMsg subscribeMsg = new SubscribeMsg(openId, templateId, page);
        subscribeMsg.setData(this.createDataMap(data, customColor));
        if (accessSwitch) {
            WeChatApiUtil.sendTemplateMsg(accessTokenService.accessToken(), subscribeMsg);
        } else {
            WeChatApiUtil.sendTemplateMsg(accessTokenService.getToken(), subscribeMsg);
        }
    }

    @Override
    public String generateMiniQrCode(GenerateMiniQrCodeRequest generateMiniQrCodeRequest) {
        WxaCodeMsg wxaCodeMsg = BeanUtil.toBean(generateMiniQrCodeRequest, WxaCodeMsg.class);
        wxaCodeMsg.setEnv_version(envVersion);
        String body = "";
        try {
            body = JacksonMapper.toJson(wxaCodeMsg);
        } catch (Exception e) {
            log.error("Json转换异常：{}", e.getMessage());
            return "";
        }
        byte[] responseEntity = WeChatApiUtil.generateMiniQrCode(accessTokenService.accessToken(), body);

        if (responseEntity == null) {
            log.info("小程序码重新获取");
            responseEntity = WeChatApiUtil.generateMiniQrCode(accessTokenService.refreshAccessToken(), body);
        }

        Object[] objects = {generateMiniQrCodeRequest.getDoctorId()};
        generateMiniQrCodeRequest.setFileType(Objects.isNull(generateMiniQrCodeRequest.getFileType()) ? 17 : generateMiniQrCodeRequest.getFileType());
        String jpg = fileRemotePlus.uploadWithFiles(new ByteUploadRequest(generateMiniQrCodeRequest.getFileType(), objects, JPG, responseEntity)).get(0);
        log.info("小程序二维码生成成功 , doctorId:{} , jpg:{}", generateMiniQrCodeRequest.getDoctorId(), jpg);
        return jpg;
    }

    private Map<String, SubscribeMsg.Data> createDataMap(Map<String, Object> source, Map<String, String> customColor) {
        Map<String, SubscribeMsg.Data> dataMap = new HashMap<>();
        source.keySet().forEach(key -> dataMap.put(key, new SubscribeMsg.Data(source.get(key), customColor.get(key))));
        return dataMap;
    }
}
