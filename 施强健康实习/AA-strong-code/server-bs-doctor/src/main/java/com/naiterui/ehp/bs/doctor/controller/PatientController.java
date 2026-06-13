package com.naiterui.ehp.bs.doctor.controller;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.constants.CommonConstant;
import com.naiterui.ehp.bp.domain.Doctor;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bp.utils.sort.ABCUtil.ABCVO;
import com.naiterui.ehp.bs.doctor.enums.PatientCancelEnum;
import com.naiterui.ehp.bs.doctor.enums.PatientSessionStatusEnum;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.IDoctorService;
import com.naiterui.ehp.bs.doctor.service.IPatientDiseaseService;
import com.naiterui.ehp.bs.doctor.service.IPatientGroupService;
import com.naiterui.ehp.bs.doctor.service.IPatientService;
import com.naiterui.ehp.bs.doctor.vo.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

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
@RequestMapping("patient")
public class PatientController extends BaseController {

    private static final Logger LOGGER = LoggerFactory.getLogger(PatientController.class);

    @Autowired
    private IPatientService patientService;
    @Autowired
    private IDoctorService doctorService;
    @Autowired
    private ImServiceApi imServiceApi;
    @Autowired
    private IPatientGroupService patientGroupService;
    @Autowired
    private IPatientDiseaseService patientDiseaseService;

    /**
     * @param doctorId
     * @param patientIds
     * @return
     * @throws Exception
     */
    @RequestMapping("/newList")
    public ResponseVO<List<PatientVo>> newPatientList(Long doctorId, String patientIds) throws Exception {
        LOGGER.info("查询新增患者信息 请求参数：doctorId = {}, patientIds = {}", doctorId, patientIds);

        if (StringUtils.isBlank(patientIds)) {
            LOGGER.info("医生id={},查询的新增患者列表为:{}", doctorId, patientIds);
            throw new BusinessException(ExceptionCodes.PATIENT_NEW_LIST_NULL);
        }

        List<PatientVo> patientList = this.patientService.findPatientByPatientId(doctorId, patientIds);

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
     * @param _v        版本号 add by Liudelong
     * @param _p        平台 add by Liudelong
     * @return String <返回值描述>
     * @Throws 异常信息
     * @History 2015年6月22日 下午3:43:35 by chenlin
     */
    @RequestMapping("/detail")
    @ResponseBody
    public ResponseVO<PatientDetailVo> detail(Long doctorId, Long patientId) throws BusinessException {
        if (doctorId == null || patientId == null) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        PatientDetailVo detail = this.patientService.getPatientDetail(doctorId, patientId);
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
    public ResponseVO<List<ABCVO<PatientVo>>> abcList(Long doctorId, @RequestParam(required = false) Long groupId) throws Exception {
        List<ABCVO<PatientVo>> list = this.patientService.findPatientABCList(doctorId, groupId);

        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, list);
    }

    /**
     * 我的患者列表（普通+特别关心）
     *
     * @param doctorId
     * @return
     * @Description
     */
    @RequestMapping("/my")
    @ApiOperation(tags = "V2.0 患者列表标签", value = "我的患者列表", notes = "我的患者列表", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "query")})
    public ResponseVO<MyPatientVO> myPatientList(@NotNull(message = "医生ID不能为null") Long doctorId) throws Exception {
        LOGGER.info("获取我的患者列表 医生：{}", doctorId);
        // 获取患者信息
        MyPatientVO patients = this.patientService.getMyPatients(doctorId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, patients);
    }

    /**
     * 添加/取消特别关注
     * PatientController.specPatient()
     *
     * @param doctorId
     * @param patientId
     * @return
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
        this.patientService.saveSpecPatient(doctorId, patientId);
        return PublicService.returnValue(ExceptionCodes.SUCCESS);
    }

    /**
     * 获取患者病历档案列表 PatientController.getCaseList()<BR> <P>Author : Amber </P>
     * <P>Date : 2015年9月17日 </P>
     *
     * @param doctorId
     * @param patientId
     * @param pageParamVO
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
        String result = this.patientService.getCaseList(doctorId, patientId, pageParamVO.getPage(),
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
     * @return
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
            String result = this.patientService.getCaseDetail(doctorId, patientId, caseId);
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
     * 患者病历页：个人信息+所属分组+病情
     *
     * @param doctorId  医生ID
     * @param patientId 患者ID
     * @return
     * @throws BusinessException
     * @Description
     * @History 2017年6月7日 by wangchuan
     */
    @ApiOperation(value = "患者病历页基本信息",
            notes = "患者病历页基本信息。注意：节点patientGroup中的groupCount、isIncluded字段在本接口中忽略！patientRemarkInfo" +
                    ".showTips的值提示需要提醒填写患者信息时patientRemarkInfo节点中的数据为患者填写的个人信息否则该节点为医生备注后的患者信息",
            httpMethod = "POST")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query")})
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
        PatientRemarkInfoVO remarkInfo = this.patientService.getPatientInfo(doctorId, patientId, true);

        // 患者所在分组名，list
        List<PatientGroupVo> patientGroupList = this.patientGroupService.getGroupListByPatient(doctorId, patientId);

        // 医生备注病情
        PatientDiseaseVO patientDisease = this.patientDiseaseService.getRemarkDisease(doctorId, patientId);

        // 病历页筛选条件
        List<MemberVO> relationList = this.patientService.getScreenList(doctorId, patientId);

        patientInfo.setPatientRemarkInfo(remarkInfo);
        patientInfo.setPatientGroupList(patientGroupList);
        patientInfo.setPatientDisease(patientDisease);
        patientInfo.setRelationList(relationList);
        // 添加返回ucPatientId
        if (remarkInfo.getUcPatientId() != null) {
            patientInfo.setUcPatientId("p" + remarkInfo.getUcPatientId());
        }
        // 查询医生ucId
        Doctor doctor = doctorService.get(doctorId);
        if (doctor != null && doctor.getUcUserId() != null && patientInfo.getUcPatientId() != null) {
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
     * @return
     * @throws BusinessException
     * @Description
     * @History 2017年6月9日 by wangchuan
     */
    @ApiOperation(value = "修改患者备注信息", notes = "医生编辑对患者的备注个人信息", httpMethod = "POST")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query")})
    @RequestMapping("/modify")
    @ResponseBody
    public ResponseVO<Void> modifyRemarkInfo(Long doctorId, Long patientId, PatientRemarkInfoVO patientInfoVO) throws BusinessException {
        LOGGER.info("医生修改患者备注信息，doctorId={}, patientId={}", doctorId, patientId);
        if (doctorId == null || patientId == null || patientInfoVO == null) {
            LOGGER.info("医生修改患者备注信息，医生ID、患者ID或者个人信息参数为空");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        LOGGER.debug("医生修改患者备注信息，备注信息：{}", patientInfoVO.toString());
        // 保存或更新患者备注信息
        this.patientService.saveOrUpdatePatientInfo(doctorId, patientId, patientInfoVO);

        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 分页获取{30天}内新患者列表
     *
     * @param doctorId 医生ID
     * @return
     * @throws BusinessException
     * @Description
     * @History 2017年6月9日 by wangchuan
     */
    @ApiOperation(value = "分页获取新患者列表", notes = "分页获取{30天内}新患者列表", httpMethod = "POST")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query")})
    @RequestMapping("/list/new")
    @ResponseBody
    public ResponseVO<PageVO<PatientRemarkInfoVO>> getPagedNewPatientList(Long doctorId, PageParamVO pageParamVO) throws BusinessException {
        LOGGER.info("分页获取新患者列表：doctorId={}, pageParamVO={}", doctorId, pageParamVO);
        if (doctorId == null) {
            LOGGER.info("新患者列表，医生ID为空");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        // 已经分页并排序的患者列表
        PageVO<PatientRemarkInfoVO> pagedNewPatientList = this.patientService.getPagedPatientByPeriods(doctorId, pageParamVO);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, pagedNewPatientList);
    }

    /**
     * 获取患者简略信息
     *
     * @param doctorId
     * @param patientId
     * @return
     * @throws BusinessException
     * @Description 发送处方笺后，可能有反写姓名逻辑，首页对话列表、对话框页等处更新显示患者姓名
     * @author wangchuan
     * @Date 2017年8月8日
     * @since V2.9.0
     */
    @ApiOperation(value = "获取患者简略信息", notes = "根据患者id获取患者简略信息", httpMethod = "POST")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query")})
    @RequestMapping("/info/simple")
    @ResponseBody
    public ResponseVO<PatientSimpleVO> getPatientSimpleInfo(Long doctorId, Long patientId) throws BusinessException {
        LOGGER.info("获取患者简略信息：doctorId={}, patientId={}", doctorId, patientId);
        if (doctorId == null || patientId == null) {
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        PatientSimpleVO info = this.patientService.getPatientSimpleInfo(doctorId, patientId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, info);
    }

    /**
     * 删除患者
     *
     * @param doctorId  医生ID
     * @param patientId 患者ID
     * @return
     */
    @ApiOperation(value = "删除患者", notes = "删除患者")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query")})
    @GetMapping("delete")
    public ResponseVO<Void> delete(@NotNull(message = "医生ID不能为null") Long doctorId, @NotNull(message = "患者ID不能为null") Long patientId) throws BusinessException {
        LOGGER.info("删除患者 请求参数：doctorId = {}, patientId = {}", doctorId, patientId);
        this.patientService.deletePatientRelation(doctorId, patientId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 恢复医患关系
     *
     * @param patientIds 患者id
     * @param doctorId   医生id
     * @throws BusinessException
     */
    @GetMapping("recover")
    @ApiOperation(value = "批量恢复患者", notes = "批量恢复患者")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientIds", value = "患者ID集合，用逗号分隔", required = true, dataType = "string", paramType = "query")})
    public ResponseVO<Void> patientRecover(@NotNull(message = "医生id不能为null") Long doctorId, @NotEmpty(message = "患者id不能为null") String patientIds) {
        LOGGER.info("恢复医患关系 请求参数：doctorId = {}, patientIds = {}", doctorId, patientIds);
        this.patientService.updatePatientRecover(doctorId, StringUtil.convertLongStr2List(patientIds, ","));
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @GetMapping("delete/list")
    @ApiOperation(value = "获取删除患者列表", notes = "获取删除患者列表")
    @ApiImplicitParams({@ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),})
    public ResponseVO<List<DeletePatientVO>> deleteList(@NotNull(message = "医生ID不能为null") Long doctorId) {
        LOGGER.info("获取删除患者列表 请求参数：doctorId = {}", doctorId);
        List<DeletePatientVO> list = this.patientService.getPatientDeleteList(doctorId);
        return PublicService.returnResponseVO(list);
    }

}
