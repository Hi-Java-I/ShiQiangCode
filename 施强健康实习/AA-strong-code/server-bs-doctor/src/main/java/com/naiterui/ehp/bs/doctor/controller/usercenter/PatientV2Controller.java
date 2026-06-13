package com.naiterui.ehp.bs.doctor.controller.usercenter;

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.dto.BusinessUserIdDTO;
import com.drstrong.health.user.vo.UcUserIdVO;
import com.google.common.collect.Lists;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.constants.AgencyEnum;
import com.naiterui.ehp.bp.constants.CommonConstant;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bp.utils.sort.ABCUtil.ABCVO;
import com.naiterui.ehp.bs.doctor.controller.BaseController;
import com.naiterui.ehp.bs.doctor.enums.PatientCancelEnum;
import com.naiterui.ehp.bs.doctor.enums.PatientSessionStatusEnum;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.fegin.plus.PatientFeignClientPlus;
import com.naiterui.ehp.bs.doctor.request.MyPatientListRequest;
import com.naiterui.ehp.bs.doctor.service.*;
import com.naiterui.ehp.bs.doctor.utils.PatientUtil;
import com.naiterui.ehp.bs.doctor.utils.PatientProfileUtil;
import com.naiterui.ehp.bs.doctor.vo.*;
import com.naiterui.ehp.bs.doctor.vo.patient.NewPatientStatisticsVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 患者列表和患者详情控制类
 *
 * @version 2015年6月21日 下午4:17:14 by chenlin
 * @Description 概述
 */
@Validated
@Api(tags = "patient")
@Controller
@RestController
@RequestMapping("/user/patient")
@Slf4j
public class PatientV2Controller extends BaseController {

    private static final Logger LOGGER = LoggerFactory.getLogger(PatientV2Controller.class);

    @Autowired
    private IPatientV2Service patientV2Service;
    @Autowired
    private IDoctorService doctorService;
    @Autowired
    private ImServiceApi imServiceApi;
    @Autowired
    private IPatientGroupV2Service patientGroupV2Service;
    @Autowired
    private IPatientDiseaseService patientDiseaseService;
    @Autowired
    private IPatientService patientService;
    @Autowired
    private UcUserFacade ucUserFacade;

    @Autowired
    private PatientFeignClientPlus patientFeignClientPlus;

    @Autowired
    private IDrPatientRemarkService  drPatientRemarkService;

    @Autowired
    private PatientProfileUtil patientProfileUtil;

    /**
     * <查询新增患者信息>
     * <详细描述>
     *
     * @param doctorId
     * @param patientIds
     *
     * @return String <返回值描述>
     *
     * @Throws 异常信息
     * @History 2015年6月22日 下午9:28:58 by chenlin
     */
    @RequestMapping("/newList")
    public ResponseVO<List<PatientVo>> newPatientList(Long doctorId, String patientIds) throws Exception {
        LOGGER.info("查询新增患者信息 请求参数：doctorId = {}, patientIds = {}", doctorId, patientIds);

        if (StringUtils.isBlank(patientIds)) {
            LOGGER.info("医生id={},查询的新增患者列表为:{}", doctorId, patientIds);
            throw new BusinessException(ExceptionCodes.PATIENT_NEW_LIST_NULL);
        }

        List<PatientVo> patientList = this.patientV2Service.findPatientByPatientId(doctorId, patientIds);

        if (CollectionUtils.isEmpty(patientList)) {
            LOGGER.info("医生id={},查询的新增患者列表为:{}", doctorId, patientIds);
            throw new BusinessException(ExceptionCodes.PATIENT_NEW_LIST_NULL);
        }

        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, patientList);
    }

    /**
     * <获取患者的基本详情信息>
     * <详细描述>
     *
     * @param doctorId
     * @param patientId
     *
     * @return String <返回值描述>
     *
     * @Throws 异常信息
     * @History 2015年6月22日 下午3:43:35 by chenlin
     */
    @RequestMapping("/detail")
    @ResponseBody
    public ResponseVO<PatientDetailVo> detail(Long doctorId, Long patientId) throws BusinessException {
        if (doctorId == null || patientId == null) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        PatientDetailVo detail = this.patientV2Service.getPatientDetail(doctorId, patientId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, detail);
    }


    /**
     * <根据患者名称首字母分为ABC列表>
     * <详细描述>
     *
     * @param doctorId
     * @param groupId
     * @return String <返回值描述>
     * @Throws 异常信息
     * @History 2015年6月22日 下午9:28:12 by chenlin
     */
    @RequestMapping("/abcList")
    @ResponseBody
    public ResponseVO<List<ABCVO<PatientVo>>> abcList(Long doctorId,
                                                      @RequestParam(required = false) Long ucDoctorId,
                                                      @RequestParam(required = false) Long groupId,
                                                      @RequestParam(required = false) Integer setStatus) throws Exception {
        List<ABCVO<PatientVo>> list = this.patientV2Service.findPatientABCList(doctorId, ucDoctorId, groupId, setStatus);

        // 根据用户中心id去重排列
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, processAbcList(list));
    }

    private List<ABCVO<PatientVo>> processAbcList(List<ABCVO<PatientVo>> abcList) {
        abcList.forEach(abcVo -> {
            List<PatientVo> voList = abcVo.getVoList();
            Map<Long, PatientVo> resultList = voList.stream().filter(p -> Objects.nonNull(p.getUcUserId()))
                    .collect(Collectors.groupingBy(PatientVo::getUcUserId, Collectors.collectingAndThen(Collectors.toList(), PatientUtil::getLatestPatient)));
            abcVo.setVoList(Lists.newArrayList(resultList.values()));
        });

        // 去除无效数据
        abcList.removeIf(abcVo -> CollectionUtils.isEmpty(abcVo.getVoList()));
        return abcList;
    }

    /**
     * 我的患者列表（普通+特别关心）
     *
     * @param doctorId
     *
     * @return
     *
     * @Description
     */
    @RequestMapping("/my")
    @ApiOperation(tags = "V2.0 患者列表标签", value = "我的患者列表 by Mars", notes = "我的患者列表", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "query") })
    public ResponseVO<MyPatientVO> myPatientList(@NotNull(message = "医生ID不能为null") Long doctorId) throws Exception {
        LOGGER.info("获取我的患者列表 医生：{}", doctorId);
        // 获取患者信息
        MyPatientVO patients = this.patientV2Service.getMyPatients(doctorId);

        // 根据用户中心id去重排列
        //processPatientsGroupByUcUserId(patients);

        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, patients);
    }

    @RequestMapping("/my/v3")
    @ApiOperation(tags = "V3.0 患者列表", value = "我的患者列表", notes = "我的患者列表", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseVO<PageResult<PatientVo>> myPatientListV3(@RequestBody MyPatientListRequest myPatientListRequest) {
        LOGGER.info("获取我的患者列表 myPatientListRequest：{}", JSON.toJSONString(myPatientListRequest));
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, patientV2Service.myPatientListV3(myPatientListRequest));
    }

    @GetMapping("/check/onlySearchCompleteInfo")
    public ResponseVO<Boolean> checkOnlySearchCompleteInfo() {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, patientV2Service.checkOnlySearchCompleteInfo());
    }

    @GetMapping("/update/onlySearchCompleteInfo")
    public ResponseVO<Void> updateOnlySearchCompleteInfo(@RequestParam("onlySearchCompleteInfo") Boolean onlySearchCompleteInfo) {
        patientV2Service.updateOnlySearchCompleteInfo(onlySearchCompleteInfo);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 获取医生绑定患者加入的项目列表信息
     *
     * @return
     */
    @GetMapping("/projectList")
    public ResponseVO<List<ProjectInfoVO>> getPatientProjectList() {
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, patientV2Service.getPatientProjectList());
    }

    @GetMapping("contacts/search/list/new")
    @ApiOperation(value = "搜索患者通讯录列表", notes = "搜索患者通讯录列表")
    @ApiImplicitParams({@ApiImplicitParam(name = "startDate", value = "开始时间", required = false, dataType = "String", paramType = "query")
            , @ApiImplicitParam(name = "endDate", value = "结束时间", required = false, dataType = "String", paramType = "query")
            , @ApiImplicitParam(name = "type", value = "搜索类型：1注册时间，2用药到期时间，3未建档", required = true, dataType = "Integer", paramType = "query")})
    public ResponseVO<List<PatientVo>> searchContactsListNew(@Validated PatientContactsVO patientContactsVo) {
        LOGGER.info("获取我的患者列表 医生：{}", patientContactsVo);
        // 获取患者信息
        List<PatientVo> patientVoList = this.patientV2Service.searchContactsListNew(patientContactsVo);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, patientVoList);
    }

    @GetMapping("contacts/search/list")
    @ApiOperation(value = "搜索患者通讯录列表", notes = "搜索患者通讯录列表")
    @ApiImplicitParams({@ApiImplicitParam(name = "startDate", value = "开始时间", required = false, dataType = "String", paramType = "query")
            , @ApiImplicitParam(name = "endDate", value = "结束时间", required = false, dataType = "String", paramType = "query")
            , @ApiImplicitParam(name = "type", value = "搜索类型：1注册时间，2用药到期时间，3未建档", required = true, dataType = "Integer", paramType = "query")})
    public ResponseVO<MyPatientVO> searchContactsList(@Validated PatientContactsVO patientContactsVo) {
        LOGGER.info("获取我的患者列表 医生：{}", patientContactsVo);
        // 获取患者信息
        MyPatientVO patients = this.patientV2Service.searchContactsList(patientContactsVo);
        // 根据用户中心id去重排列
        processPatientsGroupByUcUserId(patients);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, patients);
    }



    private void processPatientsGroupByUcUserId(MyPatientVO patients) {
        List<PatientVo> specList = patients.getSpecList();
        if (!ObjectUtils.isEmpty(specList)) {
            Map<Long, PatientVo> resultList = specList.stream()
                    .collect(Collectors.groupingBy(PatientVo::getUcUserId, Collectors.collectingAndThen(Collectors.toList(), PatientUtil::getLatestPatient)));
            patients.setSpecList(Lists.newArrayList(resultList.values()));
        }

        List<ABCVO<PatientVo>> abcList = patients.getAbcList();
        abcList.forEach(abcVo -> {
            List<PatientVo> voList = abcVo.getVoList();
            Map<Long, PatientVo> resultList = voList.stream().filter(p -> Objects.nonNull(p.getUcUserId()))
                    .collect(Collectors.groupingBy(PatientVo::getUcUserId, Collectors.collectingAndThen(Collectors.toList(), PatientUtil::getLatestPatient)));
            abcVo.setVoList(Lists.newArrayList(resultList.values()));
        });

        // 去除无效数据
        abcList.removeIf(abcVo -> CollectionUtils.isEmpty(abcVo.getVoList()));

        List<Long> tongluUcUserIdList = abcList.stream().flatMap(a -> a.getVoList().stream())
                .filter(p -> AgencyEnum.TONGLU.getCode().equals(p.getAgencyId()))
                .map(PatientVo::getUcUserId).collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(tongluUcUserIdList)) {
            abcList.forEach(abcVo -> {
                List<PatientVo> voList = abcVo.getVoList();
                voList.removeIf(patientVo -> AgencyEnum.HAINAN.getCode().equals(patientVo.getAgencyId()) && tongluUcUserIdList.contains(patientVo.getUcUserId()));
            });
        }
    }

    /**
     * 添加/取消特别关注
     * PatientController.specPatient()
     *
     * @param doctorId
     * @param patientId
     *
     * @return
     *
     * @Author Amber
     * @Date 2016年6月15日
     * @since 1.0.0
     */
    @PostMapping(value = "/spec")
    @ResponseBody
    public String specPatient(Long doctorId, Long patientId) throws BusinessException {
        LOGGER.info("添加或取消特别关注 医生：{};患者：{}", doctorId, patientId);

        // 参数校验
        if (doctorId == null || patientId == null) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        // 更新特别关注状态
        this.patientV2Service.saveSpecPatient(doctorId, patientId);
        return PublicService.returnValue(ExceptionCodes.SUCCESS);
    }

    /**
     * 获取患者病历档案列表 PatientController.getCaseList()<BR> <P>Author : Amber </P>
     * <P>Date : 2015年9月17日 </P>
     *
     * @param doctorId
     * @param patientId
     * @param pageParamVO
     *
     * @return
     */
    @RequestMapping("case/list")
    @ResponseBody
    public String getCaseList(Long doctorId, Long patientId, PageParamVO pageParamVO) throws BusinessException {
        // 参数校验
        if (doctorId == null || patientId == null) {
            // 参数不合法日志
            LOGGER.error("patient case list params error doctorId {},patientId {}, pageParamVO {}", doctorId,
                    patientId, pageParamVO);
            return PublicService.returnValue(ExceptionCodes.INVALID_REQUEST);
        }
        String result = this.patientV2Service.getCaseList(doctorId, patientId, pageParamVO.getPage(),
                pageParamVO.getNum());
        // 正常请求日志，info
        LOGGER.info("patient case list doctorId {}, patientId {}, pageParamVO {}", doctorId, patientId, pageParamVO);
        return result;
    }

    /**
     * 查看患者病例档案详情 解决V1.4安卓客户端对于大于8张图片崩溃的问题，在1.4之前版本，病历档案检验单最多返回4张
     * PatientController.getCaseDetail()
     *
     * @param doctorId
     * @param patientId
     * @param caseId
     *
     * @return
     *
     * @Author Amber
     * @Date 2015年12月14日
     * @end 1.4.0
     * @since 1.0.0
     */
    @RequestMapping("case/detail")
    @ResponseBody
    public String getCaseDetail(Long doctorId, Long patientId, String caseId) {
        try {
            // 参数校验
            if (doctorId == null || patientId == null || caseId == null) {
                // 参数不合法日志
                LOGGER.error("patient case detail params error doctorId {},patientId {}, caseId {}", doctorId, patientId, caseId);
                return PublicService.returnValue(ExceptionCodes.INVALID_REQUEST);
            }
            String result = this.patientV2Service.getCaseDetail(doctorId, patientId, caseId);
            // 正常请求日志，info
            LOGGER.info("patient case detail doctorId {}, patientId {}, caseId {}", doctorId, patientId, caseId);
            return result;
        } catch (Exception e) {
            // 异常处理日志
            LOGGER.error("patient case detail error doctorId {},patientId {}, caseId {}", doctorId, patientId, caseId, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }


    /**
     * 销售端患者病历页：个人信息+所属分组+病情
     *
     * @param doctorId  医生ID
     * @param patientId 患者ID
     *
     * @return
     *
     * @throws BusinessException
     * @Description
     * @History 2017年6月7日 by wangchuan
     */
    @ApiOperation(value = "患者病历页基本信息",
            notes = "患者病历页基本信息。注意：节点patientGroup中的groupCount、isIncluded字段在本接口中忽略！patientRemarkInfo" +
                    ".showTips的值提示需要提醒填写患者信息时patientRemarkInfo节点中的数据为患者填写的个人信息否则该节点为医生备注后的患者信息",
            httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query") })
    @RequestMapping("/detail/remark")
    @ResponseBody
    public ResponseVO<PatientInfoVO> getRemarkDetail(Long doctorId, Long patientId) throws BusinessException {
        LOGGER.info("患者病历页基本信息：doctorId={}, patientId={}", doctorId, patientId);
        if (doctorId == null || patientId == null) {
            LOGGER.info("患者病历页基本信息，医生ID或者患者ID为空");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        PatientInfoVO patientInfo = new PatientInfoVO();
        // 患者相关信息[包含了是否需要提示(患者填写的信息)的逻辑]
        PatientRemarkInfoVO remarkInfo = this.patientV2Service.getPatientInfo(doctorId, patientId, true);

        // 患者所在分组名，list
        List<PatientGroupVo> patientGroupList = this.patientGroupV2Service.getGroupListByPatient(doctorId, patientId);

        // 医生备注病情
        PatientDiseaseVO patientDisease = this.patientDiseaseService.getRemarkDisease(doctorId, patientId);

        // 病历页筛选条件
        List<MemberVO> relationList = this.patientV2Service.getScreenList(doctorId, patientId);

        patientInfo.setPatientRemarkInfo(remarkInfo);
        patientInfo.setPatientGroupList(patientGroupList);
        patientInfo.setPatientDisease(patientDisease);
        patientInfo.setRelationList(relationList);
        // 添加返回ucPatientId
        patientInfo.setUcPatientId(remarkInfo.getUcPatientId());
        // 查询医生ucId
        Doctor doctor = doctorService.get(doctorId);
        // rpc查询im服务查询群聊id
        Long ucPatient = null;
        if (remarkInfo.getUcPatientId() != null) {
            if (remarkInfo.getUcPatientId().startsWith("p")) {
                ucPatient = Long.valueOf(remarkInfo.getUcPatientId().substring(1));
            } else {
                ucPatient = Long.valueOf(remarkInfo.getUcPatientId());
            }
        }
        CommonResponse<String> response = imServiceApi.getGroupIdByOwnerAndPatientId(doctor.getUcUserId(), ucPatient);
        if (response.getCode() == CommonConstant.SUCCESS_CODE) {
            patientInfo.setGroupId(response.getData());
        }
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, patientInfo);
    }


    /**
     *  患者档案一期：添加咨询次数和服务次数
     *  医生端患者病历页基本信息
     * @param doctorId
     * @param patientId
     * @return
     * @throws BusinessException
     */
    // todo 全病程4.2上线后可删除
    @ApiOperation(tags = "【2.2.0 患者账号合并】", value = "患者病历页基本信息", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query") })
    @PostMapping("/patient-merge/detail/remark")
    @ResponseBody
    public ResponseVO<PatientInfoVO> getRemarkDetailPatientMerge(Long doctorId, Long patientId) throws BusinessException {
        LOGGER.info("患者病历页基本信息：doctorId={}, ucPatientId={}", doctorId, patientId);
        if (doctorId == null || patientId == null) {
            LOGGER.info("患者病历页基本信息，医生ID或者患者ID为空");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        LOGGER.info("根据patientId:{}获取用户中心id", patientId);
        UcUserIdVO data = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().patientId(patientId).build()).getData();
        Long ucPatientId = data.getUcPatientId();
        if (Objects.isNull(ucPatientId)){
            LOGGER.info("获取ucPatientId为空，patientId：{}", patientId);
            throw new BusinessException(ExceptionCodes.PATIENT_ERROR);
        }
        Long latestPatientId = patientService.getPatientIdPatientMerge(doctorId, ucPatientId);
        if (Objects.isNull(latestPatientId)){
            LOGGER.error("获取患者信息失败ucPatientId:{}", ucPatientId);
            throw new BusinessException(ExceptionCodes.PATIENT_ERROR);
        }

        LOGGER.info("患者病历页基本信息： patientId={}", latestPatientId);

        PatientInfoVO patientInfo = new PatientInfoVO();
        // 患者相关信息[包含了是否需要提示(患者填写的信息)的逻辑]
        PatientRemarkInfoVO remarkInfo = this.patientV2Service.getPatientInfo(doctorId, latestPatientId,true);

        // 患者所在分组名，list
        List<PatientGroupVo> patientGroupList = this.patientGroupV2Service.getGroupListByPatient(doctorId, latestPatientId);

        // 医生备注病情
        PatientDiseaseVO patientDisease = this.patientDiseaseService.getRemarkDisease(doctorId, latestPatientId);

        // 病历页筛选条件
        List<MemberVO> relationList = this.patientV2Service.getScreenList(doctorId, latestPatientId);

        patientInfo.setPatientRemarkInfo(remarkInfo);
        patientInfo.setPatientGroupList(patientGroupList);
        patientInfo.setPatientDisease(patientDisease);
        patientInfo.setRelationList(relationList);
        // 添加返回ucPatientId
        patientInfo.setUcPatientId(remarkInfo.getUcPatientId());
        // 查询医生ucId
        Doctor doctor = doctorService.get(doctorId);
        // rpc查询im服务查询群聊id
        Long ucPatient = null;
        if (remarkInfo.getUcPatientId() != null) {
            if (remarkInfo.getUcPatientId().startsWith("p")) {
                ucPatient = Long.valueOf(remarkInfo.getUcPatientId().substring(1));
            } else {
                ucPatient = Long.valueOf(remarkInfo.getUcPatientId());
            }
        }
        CommonResponse<String> response = imServiceApi.getGroupIdByOwnerAndPatientId(doctor.getUcUserId(), ucPatient);
        if (response.getCode() == CommonConstant.SUCCESS_CODE) {
            patientInfo.setGroupId(response.getData());
        }

        // 会话状态
        initSessionStatus(patientInfo, remarkInfo.getCancel());
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, patientInfo);
    }

    /**
     *  患者档案一期：添加咨询次数和服务次数
     *  全病程4.2增加临观组信息
     *  医生端患者病历页基本信息
     * @param doctorId
     * @param patientId
     * @return
     * @throws BusinessException
     */
    @ApiOperation(tags = "【2.2.0 患者账号合并】", value = "患者病历页基本信息", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query") })
    @PostMapping("/patient-merge/detail/remarkNew")
    @ResponseBody
    public ResponseVO<PatientInfoVO> getRemarkDetailPatientMergeNew(Long doctorId, Long patientId, Long patientProfileId, Long ucPatientId, Long ucDoctorId) throws BusinessException {
        LOGGER.info("患者病历页基本信息：doctorId={}, patientId={}, patientProfileId={}, ucPatientId={}, ucDoctorId={}", doctorId, patientId, patientProfileId, ucPatientId, ucDoctorId);
        if ((doctorId == null && ucDoctorId == null) || (patientId == null && ucPatientId == null)) {
            LOGGER.info("患者病历页基本信息，医生ID或者患者ID为空");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        if (ucPatientId == null || ucPatientId == 0) {
            LOGGER.info("根据patientId:{}获取用户中心id", patientId);
            UcUserIdVO data = ucUserFacade.businessId2ucId(BusinessUserIdDTO.builder().patientId(patientId).build()).getData();
            ucPatientId = data.getUcPatientId();
        }
        if (Objects.isNull(ucPatientId)){
            LOGGER.info("获取ucPatientId为空，patientId：{}", patientId);
            throw new BusinessException(ExceptionCodes.PATIENT_ERROR);
        }

        if ((doctorId == null || doctorId == 0) && ucDoctorId != null) {
            Doctor doctor = doctorService.getDoctorByUcId(ucDoctorId);
            if (doctor != null) {
                doctorId = doctor.getId();
            }
        }

        Long latestPatientId = patientService.getPatientIdPatientMerge(doctorId, ucPatientId);
        if (Objects.isNull(latestPatientId)){
            LOGGER.error("获取患者信息失败ucPatientId:{}", ucPatientId);
            throw new BusinessException(ExceptionCodes.PATIENT_ERROR);
        }

        LOGGER.info("患者病历页基本信息： patientId={}", latestPatientId);


        // 查询就诊人
        List<PatientProfileCommonVO> patientProfileCommonVOList = patientProfileUtil.listPatientProfileCommonBatch(ucPatientId, null);
        PatientProfileCommonVO commonVO = patientProfileUtil.getPatientProfileCommonVO(ucPatientId, patientProfileId, patientProfileCommonVOList);
        PatientInfoVO patientInfo = new PatientInfoVO();

        // 将就诊人信息填充进去
        patientInfo.setPatientProfileCommonVO(commonVO);

        // 患者相关信息[包含了是否需要提示(患者填写的信息)的逻辑]
        PatientRemarkInfoVO remarkInfo = this.patientV2Service.getPatientInfo(doctorId, latestPatientId, commonVO.getPatientProfileId() ,true);

        // 患者所在分组名，list
        List<PatientGroupVo> patientGroupList = this.patientGroupV2Service.getAllGroupListByPatient(doctorId, latestPatientId);

        // 医生备注病情
        PatientDiseaseVO patientDisease = this.patientDiseaseService.getRemarkDisease(doctorId, latestPatientId);

        // 获取患者诊断
        List<String> patientDiagnosis = this.patientDiseaseService.getPatientDiagnosis(doctorId, patientId, patientProfileId);

        // 病历页筛选条件
        List<MemberVO> relationList = this.patientV2Service.getScreenList(doctorId, latestPatientId);

        patientInfo.setPatientRemarkInfo(remarkInfo);
        patientInfo.setPatientGroupList(patientGroupList);
        patientInfo.setPatientDisease(patientDisease);
        patientInfo.setPatientDiagnosis(patientDiagnosis);
        patientInfo.setRelationList(relationList);
        // 添加返回ucPatientId
        patientInfo.setUcPatientId(remarkInfo.getUcPatientId());
        // 查询医生ucId
        Doctor doctor = doctorService.get(doctorId);
        // rpc查询im服务查询群聊id
        Long ucPatient = null;
        if (remarkInfo.getUcPatientId() != null) {
            if (remarkInfo.getUcPatientId().startsWith("p")) {
                ucPatient = Long.valueOf(remarkInfo.getUcPatientId().substring(1));
            } else {
                ucPatient = Long.valueOf(remarkInfo.getUcPatientId());
            }
        }
        CommonResponse<String> response = imServiceApi.getGroupIdByOwnerAndPatientId(doctor.getUcUserId(), ucPatient);
        if (response.getCode() == CommonConstant.SUCCESS_CODE) {
            patientInfo.setGroupId(response.getData());
        }

        // 会话状态
        initSessionStatus(patientInfo, remarkInfo.getCancel());
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, patientInfo);
    }


    private void initSessionStatus(PatientInfoVO patientInfo, Integer cancel) {
        // 有环信群聊
        if (StringUtils.isNotBlank(patientInfo.getGroupId())) {
            if (PatientCancelEnum.isCancelled(cancel)) {
                patientInfo.setSessionStatus(PatientSessionStatusEnum.CANCEL_ATTENTION.getValue());
            } else if (PatientCancelEnum.isNotCancelled(cancel) || PatientCancelEnum.isUnknown(cancel)) {
                patientInfo.setSessionStatus(PatientSessionStatusEnum.STILL_CONCERNED.getValue());
            }
        } else {
            if (PatientCancelEnum.isCancelled(cancel)) {
                patientInfo.setSessionStatus(PatientSessionStatusEnum.CANCEL_ATTENTION_AND_NO_GROUP_CHAT.getValue());
            }
        }
    }

    /**
     * 医生修改患者备注信息
     *
     * @param doctorId      医生id
     * @param patientId     患者id
     * @param patientInfoVO 修改后基本信息
     *
     * @return
     *
     * @throws BusinessException
     * @Description
     * @History 2017年6月9日 by wangchuan
     */
    @ApiOperation(value = "修改患者备注信息", notes = "医生编辑对患者的备注个人信息", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query") })
    @RequestMapping("/modify")
    @ResponseBody
    public ResponseVO<Void> modifyRemarkInfo(Long doctorId, Long patientId, Long patientProfileId, PatientRemarkInfoVO patientInfoVO) throws BusinessException {
        LOGGER.info("医生修改患者备注信息，doctorId={}, patientId={}, patientProfileId={}", doctorId, patientId, patientInfoVO);
        if (doctorId == null || patientId == null || patientInfoVO == null) {
            LOGGER.info("医生修改患者备注信息，医生ID、患者ID或者个人信息参数为空");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        LOGGER.debug("医生修改患者备注信息，备注信息：{}", patientInfoVO.toString());
        // 保存或更新患者备注信息
        this.patientV2Service.saveOrUpdatePatientInfo(doctorId, patientId, patientProfileId, patientInfoVO);

        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 分页获取{30天}内新患者列表
     *
     * @param doctorId 医生ID
     *
     * @return
     *
     * @throws BusinessException
     * @Description
     * @History 2017年6月9日 by wangchuan
     */
    @ApiOperation(value = "分页获取新患者列表", notes = "分页获取{30天内}新患者列表", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query") })
    @RequestMapping("/list/new")
    @ResponseBody
    public ResponseVO<PageVO<PatientRemarkInfoVO>> getPagedNewPatientList(Long doctorId, PageParamVO pageParamVO) throws BusinessException {
        LOGGER.info("分页获取新患者列表：doctorId={}, pageParamVO={}", doctorId, pageParamVO);
        if (doctorId == null) {
            LOGGER.info("新患者列表，医生ID为空");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        // 已经分页并排序的患者列表
        PageVO<PatientRemarkInfoVO> pagedNewPatientList = this.patientV2Service.getPagedPatientByPeriods(doctorId, pageParamVO);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, pagedNewPatientList);
    }

    /**
     * 获取患者简略信息
     *
     * @param doctorId
     * @param patientId
     *
     * @return
     *
     * @throws BusinessException
     * @Description 发送处方笺后，可能有反写姓名逻辑，首页对话列表、对话框页等处更新显示患者姓名
     * @author wangchuan
     * @Date 2017年8月8日
     * @since V2.9.0
     */
    @ApiOperation(value = "获取患者简略信息", notes = "根据患者id获取患者简略信息", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query") })
    @RequestMapping("/info/simple")
    @ResponseBody
    public ResponseVO<PatientSimpleVO> getPatientSimpleInfo(Long doctorId, Long patientId) throws BusinessException {
        LOGGER.info("获取患者简略信息：doctorId={}, patientId={}", doctorId, patientId);
        if (doctorId == null || patientId == null) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        PatientSimpleVO info = this.patientV2Service.getPatientSimpleInfo(doctorId, patientId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, info);
    }

    /**
     * 删除患者
     *
     * @param doctorId  医生ID
     * @param patientId 患者ID
     *
     * @return
     */
    @ApiOperation(value = "删除患者", notes = "删除患者")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query") })
    @GetMapping("delete")
    public ResponseVO<Void> delete(@NotNull(message = "医生ID不能为null") Long doctorId, @NotNull(message = "患者ID不能为null") Long patientId) throws BusinessException {
        LOGGER.info("删除患者 请求参数：doctorId = {}, patientId = {}", doctorId, patientId);
        this.patientV2Service.deletePatientRelation(doctorId, patientId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 恢复医患关系
     *
     * @param patientIds 患者id
     * @param doctorId   医生id
     *
     * @throws BusinessException
     */
    @GetMapping("recover")
    @ApiOperation(value = "批量恢复患者", notes = "批量恢复患者")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientIds", value = "患者ID集合，用逗号分隔", required = true, dataType = "string", paramType = "query") })
    public ResponseVO<Void> patientRecover(@NotNull(message = "医生id不能为null") Long doctorId, @NotEmpty(message = "患者id不能为null") String patientIds) {
        LOGGER.info("恢复医患关系 请求参数：doctorId = {}, patientIds = {}", doctorId, patientIds);
        this.patientV2Service.updatePatientRecover(doctorId, StringUtil.convertLongStr2List(patientIds, ","));
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @GetMapping("delete/list")
    @ApiOperation(value = "获取删除患者列表", notes = "获取删除患者列表")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"), })
    public ResponseVO<List<DeletePatientVO>> deleteList(@NotNull(message = "医生ID不能为null") Long doctorId) {
        LOGGER.info("获取删除患者列表 请求参数：doctorId = {}", doctorId);
        List<DeletePatientVO> list = this.patientV2Service.getPatientDeleteList(doctorId);


        return PublicService.returnResponseVO(list);
    }


    /**
     * 分页获取新患者列表统计信息
     *
     * @param doctorId    医生id
     * @param archive     是否建档：0未建档，1已建档，null全部
     * @param pageParamVO
     * @return {@link ResponseVO}<{@link PageVO}<{@link NewPatientStatisticsVO}>>
     * @throws BusinessException
     */
    @ApiOperation(value = "分页获取新患者列表统计信息", notes = "分页获取{90天内}新患者列表", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query") })
    @RequestMapping("/list/new/statistics")
    @ResponseBody
    public ResponseVO<PageVO<NewPatientStatisticsVO>> getPagedNewPatientListStatistics(Long doctorId, Integer archive, PageParamVO pageParamVO) throws BusinessException {
        LOGGER.info("分页获取新患者列表统计信息：doctorId={}, archive={}, pageParamVO={}", doctorId, archive, pageParamVO);
        if (doctorId == null) {
            LOGGER.error("分页获取新患者列表统计信息，医生ID为空");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        // 已经分页并排序的患者列表
        PageVO<NewPatientStatisticsVO> pagedNewPatientList = this.patientV2Service.getPagedNewPatientListStatistics(doctorId, archive, pageParamVO);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, pagedNewPatientList);
    }

    /**
     * 获取当前年月医生的医助服务统计信息
     *
     * @return
     */
    @GetMapping("/getDoctorAssistantServiceStatistics")
    @ApiOperation(value = "获取医生的医助服务统计信息", httpMethod = "GET")
    @ResponseBody
    public Result<DoctorAssistantServiceStatisticsVO> getDoctorAssistantServiceStatistics() {
        Long ucDoctorId = UserUtil.getUserId();
        String yearMonth = DateUtil.format(new Date(), "yyyy-MM");
        return Result.success(patientV2Service.getDoctorAssistantServiceStatistics(ucDoctorId, yearMonth));
    }

}
