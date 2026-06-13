package com.naiterui.ehp.bs.recommend.controller.v2.medication;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.naiterui.ehp.bp.bo.recommend.RecomInvalidResultBO;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bs.recommend.bean.MedicationRecom;
import com.naiterui.ehp.bs.recommend.controller.request.RecommendRepealVerifyRequest;
import com.naiterui.ehp.bs.recommend.service.IPrescriptionRecommendService;
import com.naiterui.ehp.bs.recommend.service.IRecomCreaterService;
import com.naiterui.ehp.bs.recommend.service.IRecomService;
import com.naiterui.ehp.bs.recommend.swagger.Tags;
import com.naiterui.ehp.bs.recommend.vo.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@Api(tags = "处方V2")
@RequestMapping("recom")
@RestController
public class MedicationRecomControllerV2 {

    private static final Logger LOGGER = LoggerFactory.getLogger(MedicationRecomControllerV2.class);

    @Autowired
    private IRecomService recomService;
    @Autowired
    private IRecomCreaterService recomCreaterService;

    @Resource
    IPrescriptionRecommendService prescriptionRecommendService;

    /**
     * 已作废，请使用 com.naiterui.ehp.bs.recommend.controller.v2.medication.MedicationRecomControllerV2#recommendInvalid()
     *
     * 处方作废-v2
     * @return
     */
    @Deprecated
    @PostMapping("/invalidByRecomId")
    @ApiOperation(tags = {Tags.APP }, value = "处方作废", notes = "处方作废V2", httpMethod = "POST")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "recomId", value = "处方ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "messageId", value = "消息ID", required = true, dataType = "long", paramType = "query")
    })
    public ResponseVO<RecomInvalidResultBO> invalidRecom(@RequestParam("recomId") Long recomId, @RequestParam("messageId") Long messageId) throws BusinessException {
        LOGGER.info("处方作废V2：recomId:{},messageId:{}", recomId,messageId);
        return recomService.invalidRecomHealthMall(recomId, messageId, Boolean.TRUE);
    }

    /**
     * 联合处方作废，兼容健康辅助方作废、联合处方作废场景
     *
     * @author liuqiuyi
     * @date 2024/8/29 13:40
     */
    @PostMapping("/recommend-invalid")
    public Result<RecomInvalidResultBO> recommendInvalid(@RequestBody RecommendRepealVerifyRequest recommendInvalidRequest) {
        recommendInvalidRequest.setOperationId(UserUtil.getUserId());
        RecomInvalidResultBO recomInvalidResultBO = recomService.recommendInvalid(recommendInvalidRequest);
        // 更新待审核处方作废信息
        prescriptionRecommendService.updateWaitAuditRecommendMsgInfo(recommendInvalidRequest.getParentInstanceSn(), MedicationRecom.INVALID_YES);
        return Result.success(recomInvalidResultBO);
    }

    /**
     * 发送推荐单
     * @param doctorId
     * @param recomId
     * @param force
     * @param consultId
     * @return
     * @throws BusinessException
     */
    @ApiOperation(tags = { Tags.VERSION290, Tags.APP }, value = "确认推荐", notes = "发送推荐单V2", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "recomId", value = "推荐ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "force", value = "是否强制推荐", required = true, dataType = "boolean", paramType = "query"),
            @ApiImplicitParam(name = "consultId", value = "问诊ID", required = true, dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "_v", value = "版本号", dataType = "String", paramType = "query")})
    @RequestMapping("confirm/push")
    @Deprecated
    public ResponseVO<RecomResultVO> confirm(Long recomId, Long doctorId, Boolean force, Long consultId, @RequestHeader String _v) throws BusinessException {
        LOGGER.info("[recom]发送推荐start. doctorId:{},recomId:{},force:{},consultId:{}", doctorId, recomId, force, consultId);
        long start = System.currentTimeMillis();
        RecomResultVO vo = this.recomCreaterService.saveRecomConfirmIm(doctorId, recomId, force, consultId);
        LOGGER.info("[recom]发送推荐end. cost:{}, recomId:{}", System.currentTimeMillis() - start, recomId);
        return PublicService.returnResponseVO(vo);
    }



}
