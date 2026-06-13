/*
package com.naiterui.ehp.bs.recommend.controller.v2.assist;


import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.UcUserIdDTO;
import com.drstrong.health.user.vo.BusinessUserIdVO;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.constants.AgencyContant;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bs.recommend.service.IAssistService;
import com.naiterui.ehp.bs.recommend.swagger.Tags;
import com.naiterui.ehp.bs.recommend.vo.assist.DrRevisitVO;
import com.naiterui.ehp.bs.recommend.vo.assist.PtRevisitVO;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;

*/
/**
 * 复诊相关
 *
 * @author gaoliangliang
 * @date 2019-06-19 10:10
 * @since 1.0.0
 *//*

@RestController
@RequestMapping("recommend/revisit")
public class RevisitControllerV2 {

    private final IAssistService assistService;
    @Autowired
    UcUserFacade ucUserFacade;

    public RevisitControllerV2(IAssistService assistService) {
        this.assistService = assistService;
    }


    @GetMapping("patient")
    @ApiOperation(tags = { Tags.RECOMMEND_ASSIST, Tags.WX }, value = "患者端随访提醒明细", notes = "患者端随访提醒明细", httpMethod = "GET")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query") })
    public ResponseVO<PtRevisitVO> ptRevisit(String ucDoctorIdStr, Long ucPatientId) throws BusinessException {
        //常规改动，需要根据ucPatientId和ucDoctorId来获取patientId及doctorId，其中patientId指定用桐庐的
        //doctorId可能包含时间戳，需要先行处理，所以原接口也要做相同处理
        Date nowZero = DateUtil.convertDate(new Date());
        Long ucDoctorId;
        if (StringUtils.isNotBlank(ucDoctorIdStr) && ucDoctorIdStr.length() > 13) {
            Long timeStr = Long.valueOf(ucDoctorIdStr.substring(0, 13));
            nowZero = DateUtil.convertDate(new Date(timeStr));
            ucDoctorId = Long.valueOf(ucDoctorIdStr.substring(13));
        } else {
            ucDoctorId = Long.valueOf(ucDoctorIdStr);
        }
        Result<BusinessUserIdVO> businessUserIdVOResult = ucUserFacade.ucId2businessId(UcUserIdDTO.builder()
                .ucPatientId(ucPatientId)
                .ucDoctorId(ucDoctorId)
                .agencyId(AgencyContant.TONGLU_AGENCY)
                .build());
        List<Long> patientIds = businessUserIdVOResult.getData().getPatientIds();
        if (patientIds.size() > 0){
            Long doctorId = businessUserIdVOResult.getData().getDoctorId();
            Long patientId = businessUserIdVOResult.getData().getPatientIds().get(0);
            PtRevisitVO ptRevisitVO = assistService.ptRevisit(doctorId, patientId, nowZero);
            return PublicService.returnResponseVO(ptRevisitVO);
        }else {
            businessUserIdVOResult = ucUserFacade.ucId2businessId(UcUserIdDTO.builder()
                    .ucPatientId(ucPatientId)
                    .ucDoctorId(ucDoctorId)
                    .agencyId(AgencyContant.HAINAN_AGENCY)
                    .build());
            Long doctorId = businessUserIdVOResult.getData().getDoctorId();
            Long patientId = businessUserIdVOResult.getData().getPatientIds().get(0);
            PtRevisitVO ptRevisitVO = assistService.ptRevisit(doctorId, patientId, nowZero);
            return PublicService.returnResponseVO(ptRevisitVO);
        }

    }


    @GetMapping("doctor")
    @ApiOperation(tags = {Tags.RECOMMEND_ASSIST, Tags.APP}, value = "医生端复诊列表", notes = "医生端复诊列表", httpMethod = "GET")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query")})
    public ResponseVO<PageVO<DrRevisitVO>> drRevisit(Long ucDoctorId, PageParamVO pageParamVO) {
        Result<BusinessUserIdVO> businessUserIdVOResult = ucUserFacade.ucId2businessId(UcUserIdDTO.builder()
                .ucDoctorId(ucDoctorId)
                .build());
        PageVO<DrRevisitVO> drRevisitPageVO = assistService.drRevisit(businessUserIdVOResult.getData().getDoctorId(), pageParamVO.getPageable());
        return PublicService.returnResponseVO(drRevisitPageVO);
    }
}
*/
