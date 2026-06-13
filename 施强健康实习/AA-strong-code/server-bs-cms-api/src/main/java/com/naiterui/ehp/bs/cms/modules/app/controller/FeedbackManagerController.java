package com.naiterui.ehp.bs.cms.modules.app.controller;

import com.alibaba.fastjson.JSONObject;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.drstrong.health.common.enums.FeedbackSourceEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.enums.ActivityProjectStatusEnum;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.modules.app.service.FeedbackManagerService;
import com.naiterui.ehp.bs.cms.modules.app.vo.FeedbackVO;
import com.naiterui.ehp.bs.cms.modules.dataCenter.query.SalesTiledQuery;
import com.naiterui.ehp.bs.cms.modules.sys.vo.DictVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


@Controller
@RequestMapping(value = "/feedback")
@Api(value = "用户反馈相关接口")
@ResponseBody
public class FeedbackManagerController {

    private static final Logger LOGGER = LoggerFactory.getLogger(FeedbackManagerController.class);

    @Resource
    private FeedbackManagerService feedbackManagerService;


    /**
     * 条件查询
     * @param feedbackVO
     * @return
     */
    //@PreAuthorize("hasPermission(authenticated,'maintain:unit:list')")
    @ApiOperation(value = "条件查询用户反馈", notes = "条件查询用户反馈", httpMethod = "GET")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "pageNo", value = "第几页", dataType = "Integer", paramType = "query", required = true),
            @ApiImplicitParam(name = "pageSize", value = "每页条数", dataType = "Integer", paramType = "query", required = true),
            @ApiImplicitParam(name = "dateGte", value = "开始时间", dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "dateLte", value = "结束时间", dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "feedbackDetail", value = "反馈内容", dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "feedbackType", value = "反馈类型,1 功能建议 2 闪退卡顿 3 其他", dataType = "Integer", paramType = "query")
    })
    @GetMapping("findByCondition")
    @ResponseBody
    public ResponseVO<Page<FeedbackVO>> findByCondition(FeedbackVO feedbackVO) {
        LOGGER.info("条件查询用户反馈:", JSONObject.toJSONString(feedbackVO));
        Page<FeedbackVO> list=feedbackManagerService.findByCondition(feedbackVO);
        return PublicService.returnResponseVO(list);
    }


    /**
     * 导出
     * @param feedbackVO
     * @param response
     * @throws IOException
     * @throws BusinessException
     */
    @ApiOperation(value = "条件查询用户反馈导出", notes = "条件查询用户反馈导出", httpMethod = "GET")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "dateGte", value = "开始时间", dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "dateLte", value = "结束时间", dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "feedbackDetail", value = "反馈内容", dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "feedbackType", value = "反馈类型,1 功能建议 2 闪退卡顿 3 其他", dataType = "Integer", paramType = "query")
    })
    @GetMapping("findByCondition/export")
    @ResponseBody
    public void export(FeedbackVO feedbackVO, HttpServletResponse response) throws IOException, BusinessException {
        LOGGER.info("条件查询用户反馈导出", JSONObject.toJSONString(feedbackVO));
        feedbackManagerService.export(feedbackVO,response);
    }



    /**
     * 详情
     * @throws IOException
     * @throws BusinessException
     */
    @ApiOperation(value = "反馈详情", notes = "反馈详情", httpMethod = "GET")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "id", value = "反馈id", dataType = "Integer", paramType = "query"),
    })
    //@PreAuthorize("hasPermission(authenticated,'maintain:unit:list')")
    @GetMapping("detail")
    @ResponseBody
    public ResponseEntity<FeedbackVO> detail(Long id) throws IOException, BusinessException {
        LOGGER.info("反馈详情：", id);
        FeedbackVO feedbackVO= feedbackManagerService.detail(id);
        return ResponseEntity.ok(feedbackVO);
    }

    /**
     * 获取意见反馈一级来源
     *
     * @return
     */
    @ApiOperation(value = "获取意见反馈一级来源")
    @GetMapping("/getFeedbackSource")
    public Result<List<DictVO>> getFeedbackSource(){
        FeedbackSourceEnum[] values = FeedbackSourceEnum.values();
        List<DictVO> dictVOS = new ArrayList<>();
        for (FeedbackSourceEnum value : values) {
            DictVO dictVO = new DictVO();
            dictVO.setCode(String.valueOf(value.getSource()));
            dictVO.setValue(value.getMessage());
            dictVOS.add(dictVO);
        }
        return Result.success(dictVOS);

    }


}
