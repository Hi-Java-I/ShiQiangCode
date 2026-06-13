package com.naiterui.ehp.bs.doctor.controller;


import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.common.dto.FeedbackTypeDTO;
import com.drstrong.health.common.enums.FeedbackTypeEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.vo.doctor.DaContactInformationVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.doctor.dto.FeedbackDTO;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.IFeedbackService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping(value = "/feedback")
@Api(value = "用户反馈相关接口")
@ResponseBody
public class FeedbackController {

    private static final Logger LOGGER = LoggerFactory.getLogger(FeedbackController.class);

    @Resource
    private IFeedbackService iFeedbackService;


    @ApiOperation(value = "新增用户反馈", notes = "新增用户反馈", httpMethod = "POST")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userId", value = "用户id", required = true, dataType = "long", paramType = "form"),
            @ApiImplicitParam(name = "userName", value = "用户名称", required = true, dataType = "String", paramType = "form"),
            @ApiImplicitParam(name = "feedbackType", value = "反馈类型( 1 功能建议 2 闪退卡顿 3 其他)", required = true, dataType = "long", paramType = "form"),
            @ApiImplicitParam(name = "feedbackDetail", value = "反馈详情", required = true, dataType = "String", paramType = "form"),
            @ApiImplicitParam(name = "picUrls", value = "图片地址，多张图片逗号分隔", dataType = "String", paramType = "form"),
            @ApiImplicitParam(name = "phone", value = "联系手机号", required = true, dataType = "String", paramType = "form"),
            @ApiImplicitParam(name = "logs", value = "手机日志信息(android11,4G)", required = true, dataType = "String", paramType = "form")
    })
    @PostMapping("/add")
    @ResponseBody
    public ResponseVO<Void>add( @RequestBody FeedbackDTO feedbackDTO, HttpServletRequest request) throws BusinessException {
        LOGGER.info("新增用户反馈:", JSONObject.toJSONString(feedbackDTO));
        iFeedbackService.add(feedbackDTO,request);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }


    /**
     * 医生反馈多图上传
     * @param file
     * @return
     *
     */
    @ApiOperation(value = "医生反馈多图上传", notes = "医生反馈多图上传")
    @ApiImplicitParams({ @ApiImplicitParam(name = "file", value = "多图", required = true, dataType = "file", paramType = "add"),
            @ApiImplicitParam(name = "token", value = "令牌", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "add") })
    @PostMapping("uploadFeedbackImg")
    public ResponseVO<List<String>> uploadFeedbackImg(@NotNull(message = "医生ID不能为null") Long doctorId,
                                                  @NotNull(message = "上传文件不能为null") MultipartFile... file) throws Exception {
        LOGGER.info("医生反馈多图上传,doctorId:{}", doctorId);
        List<String> list = iFeedbackService.uploadFiles(doctorId, file);
        return PublicService.returnResponseVO(list);
    }

    /**
     * 获取意见反馈类型
     *
     * @return
     */
    @ApiOperation(value = "获取意见反馈类型")
    @GetMapping("/getFeedbackType")
    public ResponseVO<List<FeedbackTypeDTO>> getFeedbackType() {
        LOGGER.info("获取意见反馈类型");
        List<FeedbackTypeDTO> types = Arrays.stream(FeedbackTypeEnum.values())
                .map(enumItem -> new FeedbackTypeDTO(enumItem.getCode(), enumItem.getMessage()))
                .collect(Collectors.toList());
        return PublicService.returnResponseVO(types);
    }

}
