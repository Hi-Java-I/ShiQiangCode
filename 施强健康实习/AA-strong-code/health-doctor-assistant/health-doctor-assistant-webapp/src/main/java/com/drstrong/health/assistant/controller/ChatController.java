package com.drstrong.health.assistant.controller;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.assistant.feign.IDoctorFeignClient;
import com.drstrong.health.common.dto.survey.PictureSurveySendDTO;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ResultStatus;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.user.api.DaDoctorAssistantFacade;
import com.drstrong.health.user.vo.doctorassistant.DaDoctorAssistantVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Objects;

@RestController
@RequestMapping("/chat")
@Api(tags = "聊天相关")
@Slf4j
public class ChatController {

    /**
     *   pictureSurveySendDTO.setId(dto.getSurveySendId())
     *                 .setPictureFileList(dto.getSurveySendAnswerList())
     *                 .setSubmitPersonId(dto.getUploaderId())
     *                 .setSubmitPersonType(dto.getUserRole())
     *                 .setWritingAt(new Date())
     *                 .setDoctorId(dto.getDoctorId())
     *                 .setUcDoctorId(dto.getUcDoctorId())
     *                 .setPatientId(dto.getPatientId())
     *                 .setUcPatientId(dto.getUcPatientId())
     *                 .setRecomId(offline.getId())
     *                 .setActivityFlag(dto.getIsFollowup())
     *                 .setOnLine(YesNoEnum.YES.getValue());
     */
    @Resource
    private IDoctorFeignClient doctorFeignClient;

    @Resource
    private DaDoctorAssistantFacade daDoctorAssistantFacade;

    @PostMapping("/saveOrUpdatePictureSurvey")
    @ApiOperation(value = "图片量表发送")
    public Result<Void> saveOrUpdatePictureSurvey(@RequestBody PictureSurveySendDTO pictureSurveySendDto) {
        log.info("随访量表发送 pictureSurveySendDto:{}",pictureSurveySendDto);
        this.checkPictureSurveySendDTOParam(pictureSurveySendDto);
        fillUserInfo(pictureSurveySendDto);
        doctorFeignClient.saveOrUpdatePictureSurvey(pictureSurveySendDto);
        return Result.success();
    }

    public void checkPictureSurveySendDTOParam(PictureSurveySendDTO pictureSurveySendDto){
        Ensure.that(
                (CollUtil.isNotEmpty(pictureSurveySendDto.getPictureUrlList()) || CollUtil.isNotEmpty(pictureSurveySendDto.getPictureFileList()))
        ).isTrue().orThrowBusinessException(ResultStatus.PARAM_ERROR);
    }


    /**
     * 上传人与产品沟通后取最后一张图片的发送人
     * 提交人类型0系统 1患者 2医生 3bd 4医助 5运营  注意：这里和AccountTypeEnum 和 UserTypeEnum 都对应不起来，这里只有健管在用。提交类型写死！！
     * @param pictureSurveySendDto
     */
    public void fillUserInfo(PictureSurveySendDTO pictureSurveySendDto) {
        Long ucUserId =  UserUtil.getUserId();
        String sendName = "";
        try {
            Result<DaDoctorAssistantVO> result =  daDoctorAssistantFacade.selectByUcUserId(ucUserId);
            sendName = result != null && result.isSuccess() && result.getData()!=null ? result.getData().getRealName():"";
        }catch (Exception e){
            log.error("获取健管信息失败 error:{}",e.getMessage());
        }
        pictureSurveySendDto
                //  .setSendPersonId(ucUserId)
                //  .setSendPersonType(3)
                .setSubmitPersonId(ucUserId)
                .setUcAssistantId(ucUserId)
                .setSubmitPersonType(4)
                .setSendName(sendName)
                .setWritingAt(new Date())
                .setSurveySource(0);

    }

}
