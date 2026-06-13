package com.naiterui.ehp.bs.wechat.service.impl;

import java.util.Optional;

import cn.hutool.core.text.CharSequenceUtil;
import com.naiterui.ehp.bp.domain.Patient;
import com.naiterui.ehp.bs.patient.dao.IPatientDao;
import com.naiterui.ehp.bs.wechat.param.custom.ImageMsgParam;
import com.naiterui.ehp.bs.wechat.service.ICustomMsgApiService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.stereotype.Service;

import com.naiterui.ehp.bs.wechat.constants.WeChatConstant;
import com.naiterui.ehp.bs.wechat.protocol.result.MediaVideo;
import com.naiterui.ehp.bs.wechat.protocol.result.TempMediaUpResult;
import com.naiterui.ehp.bs.wechat.service.IAccessTokenService;
import com.naiterui.ehp.bs.wechat.service.IMediaApiService;
import com.naiterui.ehp.bs.wechat.utils.WeChatApiUtil;

/**
 * 微信多媒体素材管理
 *
 * @author zhoupeipei
 * @date 2019-07-03 20:15
 * @since 1.0.0
 */
@Service
@Slf4j
public class MediaApiServiceImpl implements IMediaApiService {

    /**
     * 图片素材
     */
    public static final String MEDIA_TYPE_IMAGE = WeChatConstant.MediaFileType.IMAGE;
    /**
     * 语音素材
     */
    public static final String MEDIA_TYPE_VOICE = WeChatConstant.MediaFileType.VOICE;
    /**
     * 视频素材
     */
    public static final String MEDIA_TYPE_VIDEO = WeChatConstant.MediaFileType.VIDEO;
    /**
     * 缩略图素材
     */
    public static final String MEDIA_TYPE_THUMB = WeChatConstant.MediaFileType.THUMB;

    @Autowired
    private IAccessTokenService accessTokenService;
    @Autowired
    private IPatientDao patientDao;

    @Autowired
    private ICustomMsgApiService customMsgApiService;

    @Override
    public String uploadTempMedia(String openId, String type, String filePath) {
        FileSystemResource resource = new FileSystemResource(filePath);
        Integer agencyId = getAgencyId(openId);
        TempMediaUpResult result = Optional.ofNullable(resource)
                                           .map(file -> WeChatApiUtil.tempMediaUpload(accessTokenService.accessTokenSaaS(agencyId), file, type))
                                           .orElse(null);
        return Optional.ofNullable(result).map(TempMediaUpResult::getMediaId).orElse(null);
    }

    @Override
    public String uploadTempImageByUrl(String openId, String uploadUrl) {
        Integer agencyId = getAgencyId(openId);
        String mediaId = null;
        try {
            mediaId = WeChatApiUtil.tempMediaUploadByUrl(accessTokenService.accessTokenSaaS(agencyId), uploadUrl, MediaApiServiceImpl.MEDIA_TYPE_IMAGE);
            //发送用户素材信息，用于校验
            ImageMsgParam imageMsgParam = new ImageMsgParam(openId, mediaId);
            customMsgApiService.sendCustomMsg(agencyId, imageMsgParam);
        } catch (Exception e) {
            log.info("微信上传图片素材失败：", e);
        }
        log.info("上传图片素材信息mediaId：{}", mediaId);
        return mediaId;
    }

    @Override
    public String uploadPermanentImageByUrl(String openId, Integer agencyId, String uploadUrl) {
        String mediaId = null;
        if (CharSequenceUtil.isNotBlank(uploadUrl)) {
            try {
                //微信上传永久图片素材
                mediaId = WeChatApiUtil.permanentMediaUploadByUrl(accessTokenService.accessTokenSaaS(agencyId), uploadUrl, MediaApiServiceImpl.MEDIA_TYPE_IMAGE);
                //发送用户素材信息，用于校验
                if (CharSequenceUtil.isNotBlank(openId)) {
                    ImageMsgParam imageMsgParam = new ImageMsgParam(openId, mediaId);
                    customMsgApiService.sendCustomMsg(agencyId, imageMsgParam);
                }
            } catch (Exception e) {
                log.info("微信上传永久图片素材失败：", e);
            }
            log.info("上传图片永久素材信息mediaId：{}", mediaId);
        } else {
            log.info("上传图片网络路径为空");
        }
        return mediaId;
    }

    private Integer getAgencyId(String openId) {
        Patient patient = patientDao.getPatientByOpenId(openId);
        Integer agencyId = 1;
        if (patient != null) {
            agencyId = patient.getAgencyId();
        }
        return agencyId;
    }

    @Override
    public byte[] downloadTempMedia(String openId, String mediaId) {
        Integer agencyId = getAgencyId(openId);
        return Optional.ofNullable(mediaId)
                       .map(m -> WeChatApiUtil.tempMediaDownload(accessTokenService.accessTokenSaaS(agencyId), mediaId))
                       .orElse(new byte[]{});
    }

    @Override
    public String getTempVideoUrl(String openId, String mediaId) {
        Integer agencyId = getAgencyId(openId);
        return Optional.ofNullable(mediaId)
                       .map(m -> WeChatApiUtil.tempVideoDownloadUrl(accessTokenService.accessTokenSaaS(agencyId), mediaId))
                       .map(MediaVideo::getVideoUrl)
                       .orElse("");
    }
}
