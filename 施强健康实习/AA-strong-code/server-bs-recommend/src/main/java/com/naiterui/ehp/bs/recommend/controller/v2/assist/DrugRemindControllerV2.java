package com.naiterui.ehp.bs.recommend.controller.v2.assist;


import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.UcUserIdDTO;
import com.drstrong.health.user.vo.BusinessUserIdVO;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bs.recommend.exception.ExceptionCodes;
import com.naiterui.ehp.bs.recommend.util.UserUtils;
import com.naiterui.ehp.bs.recommend.vo.assist.DrugRemindParamVO;
import io.swagger.annotations.Api;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.service.IAssistService;
import com.naiterui.ehp.bs.recommend.swagger.Tags;
import com.naiterui.ehp.bs.recommend.vo.assist.DrugRemindVO;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;

import java.util.ArrayList;
import java.util.List;

/**
 * 用药提醒相关
 *
 * @author gaoliangliang
 * @date 2019-06-19 14:35
 * @since 1.0.0
 */
@Api(tags = " DrugRemindController", value = "用药提醒相关接口")
@RequestMapping("recommend/drugremind")
@RestController
public class DrugRemindControllerV2 {

    private final IAssistService assistService;
    @Autowired
    UcUserFacade ucUserFacade;
    public DrugRemindControllerV2(IAssistService assistService) {
        this.assistService = assistService;
    }

    private static final Logger LOGGER = LoggerFactory.getLogger(com.naiterui.ehp.bs.recommend.controller.assist.DrugRemindController.class);

    /**
     * new
     * @param recomId
     * @return
     */
    @GetMapping
    @ApiOperation(tags = { Tags.RECOMMEND_ASSIST, Tags.WX }, value = "用药提醒设置信息", notes = "用药提醒设置信息", httpMethod = "GET")
    @ApiImplicitParams({ @ApiImplicitParam(name = "recomId", value = "处方ID", required = true, dataType = "long", paramType = "query") })
    public ResponseVO<DrugRemindVO> drugRemind(Long recomId) {
        DrugRemindVO drugRemindVO = assistService.drugRemind(recomId);
        return PublicService.returnResponseVO(drugRemindVO);
    }

    /**
     * new
     * @param drugRemindParamVO
     * @return
     * @throws BusinessException
     */
    @PostMapping
    @ApiOperation(tags = { Tags.RECOMMEND_ASSIST, Tags.WX }, value = "保存用药提醒设置", notes = "保存用药提醒设置", httpMethod = "POST")
    public ResponseVO<Void> saveDrugRemind(DrugRemindParamVO drugRemindParamVO) throws BusinessException {
        LOGGER.info("保存用药提醒设置：drugRemindParamVO:{}", drugRemindParamVO);
        assistService.saveDrugRemind(drugRemindParamVO);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }


    /**
     * new
     * @param id
     * @return
     */
    @GetMapping("/del")
    @ApiOperation(tags = { Tags.RECOMMEND_ASSIST, Tags.WX }, value = "移除用药提醒", notes = "移除用药提醒", httpMethod = "GET")
    @ApiImplicitParams({ @ApiImplicitParam(name = "id", value = "用药提醒ID", required = true, dataType = "String", paramType = "query") })
    public ResponseVO delDrugRemind(String id) {
        assistService.del(id);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * new
     * @param id
     * @return
     */
    @GetMapping("/detail")
    @ApiOperation(tags = { Tags.RECOMMEND_ASSIST, Tags.WX }, value = "用药提醒详情", notes = "用药提醒详情", httpMethod = "GET")
    @ApiImplicitParams({ @ApiImplicitParam(name = "id", value = "用药提醒 id", required = true, dataType = "String", paramType = "query") })
    public ResponseVO<DrugRemindVO> drugRemindList(String id) {
        LOGGER.info("获取用药提醒详情：id:{}", id);
        DrugRemindVO remind = assistService.detail(id);
        return PublicService.returnResponseVO(remind);
    }

            /*****************************************************************************************/
            /*************************************华丽的分割线******************************************/
            /*****************************************************************************************/
    /**
     * new
     * @return
     * @throws BusinessException
     */
    @GetMapping("/list")
    @ApiOperation(tags = { Tags.RECOMMEND_ASSIST, Tags.WX }, value = "用药提醒列表", notes = "用药提醒列表", httpMethod = "GET")
    @ApiImplicitParams({ @ApiImplicitParam(name = "patientId", value = "患者 id", required = true, dataType = "long", paramType = "query") })
    public ResponseVO<List<DrugRemindVO>> list() {
        Long ucUserId = UserUtil.getUserId();
        LOGGER.info("获取用药提醒列表：ucUserId:{}", ucUserId);
        //调用用户中心接口，通过ucPatientId获取patientId，当patientId存在多个时多次调用业务层代码并 合并结果集
        Result<BusinessUserIdVO>  businessUserIdVOResult = ucUserFacade.ucId2businessId(UcUserIdDTO.builder().ucPatientId(ucUserId).build());
        List<Long> patientIds = businessUserIdVOResult.getData().getPatientIds();
        List<DrugRemindVO> remindVOS = new ArrayList<>();
        if (patientIds != null && patientIds.size()>0){
            for (Long patientId:patientIds){
                remindVOS.addAll( assistService.drugRemindList(patientId));
            }
        }
        return PublicService.returnResponseVO(remindVOS);
    }


    /**
     * new
     * @param pageParamVO
     * @return
     */
    @GetMapping("/history")
    @ApiOperation(tags = { Tags.RECOMMEND_ASSIST, Tags.WX }, value = "用药提醒历史记录", notes = "用药提醒历史记录", httpMethod = "GET")
    @ApiImplicitParams({ @ApiImplicitParam(name = "patientId", value = "患者 id", required = true, dataType = "long", paramType = "query") })
    public ResponseVO<PageVO<List<DrugRemindVO>>> drugRemindHistory(PageParamVO pageParamVO) {
        Long ucUserId = UserUtil.getUserId();
        LOGGER.info("获取用药提醒历史记录：ucUserId:{}, pageParam：{}", ucUserId, pageParamVO);
        PageVO<List<DrugRemindVO>> remindVOS = assistService.drugRemindHistoryListByUcPatientId(ucUserId, pageParamVO);
        return PublicService.returnResponseVO(remindVOS);
    }

}

