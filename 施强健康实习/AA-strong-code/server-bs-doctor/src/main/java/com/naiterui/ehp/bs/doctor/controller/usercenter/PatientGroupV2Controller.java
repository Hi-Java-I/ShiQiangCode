package com.naiterui.ehp.bs.doctor.controller.usercenter;

import com.drstrong.health.common.enums.OperateTypeEnum;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.utils.lang.StringUtil;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.service.IPatientGroupV2Service;
import com.naiterui.ehp.bs.doctor.service.activityGroup.IActivityGroupPatientDetailService;
import com.naiterui.ehp.bs.doctor.utils.GroupUtil;
import com.naiterui.ehp.bs.doctor.vo.PatientGroupVo;
import com.naiterui.ehp.bs.doctor.vo.PatientUserGroupVo;
import com.naiterui.ehp.bs.doctor.vo.PatientVo;
import com.naiterui.ehp.bs.doctor.vo.usercenter.PatientGroupUserDetailVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @Description 医生分组控制层
 */
@Api(tags = "patientGroup")
@RequestMapping("/user/patientGroup")
@RestController
@Slf4j
public class PatientGroupV2Controller {

    private static final Logger LOGGER = LoggerFactory.getLogger(PatientGroupV2Controller.class);

    @Autowired
    private IPatientGroupV2Service patientGroupV2Service;

    //todo 4.3 重构
    @Autowired
    private IActivityGroupPatientDetailService activityGroupPatientDetailService;

    /**
     * <获取分组列表>
     * @param doctorId
     * @return String <分组列表>
     * @Throws 异常信息
     * @History 2015-6-20 上午11:59:15 by guoyongxiang
     */
    @RequestMapping("list")
    public ResponseVO<List<PatientGroupVo>> list(Long doctorId) {
        List<PatientGroupVo> vo = this.patientGroupV2Service.findPatientGroupByDoctorId(doctorId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, vo);
    }

    /**
     * <获取分组列表> new
     *
     * @param doctorId
     */
    @GetMapping("/list/doctorGroup")
    public Result<List<PatientGroupVo>> listAllGroup(Long doctorId) {
        log.info("4.2新医生获取分组列表:{}", doctorId);
        List<PatientGroupVo> vo = this.patientGroupV2Service.getAllPatientGroupListByDoctorId(doctorId);
        return Result.success(vo);
    }

    /**
     * <患者分组新增>
     * <详细描述>
     * todo 4.3 重构
     * @param doctorId
     * @return String <返回值描述>
     * @Throws 异常信息
     * @History 2015年6月21日 下午4:55:57 by chenlin change by linhf 2016-07-01 V2.5.0 添加校验参数长度
     */
    @RequestMapping("add")
    public ResponseVO<Void> addGroup(Long doctorId, String name) throws BusinessException {
        LOGGER.info(" patientGroup add INFO : doctorId={}, name={}", doctorId, StringUtil.encodeUnicode(name));
        // 2.2.0 分组名称逻辑变更：不能为空
        name = GroupUtil.handleName(name);
        if (StringUtils.isBlank(name)) {
            LOGGER.info(" patientGroup add ERROR ; illegal name : doctorId {}, name {}", doctorId, name);
            throw new BusinessException(ExceptionCodes.EMOJI_ERROR);
        }

        // V2.5.0 统一校验长度
        GroupUtil.checkGroupNameLength(name);

        // 2.3 分组名称判断输入格式
        GroupUtil.checkGroupNameFormat(name);

        if (this.patientGroupV2Service.findExsitGroupName(doctorId, name, null)) {
            throw new BusinessException(ExceptionCodes.PATIENT_GROUP_EXSIT);
        }

        this.patientGroupV2Service.saveGroup(doctorId, name);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * <患者分组修改>
     * <详细描述>
     * todo 4.3 重构
     * @param id
     * @param name
     * @return String <返回值描述>
     * @Throws 异常信息
     * @History 2015年6月21日 下午5:19:05 by chenlin
     */
    @RequestMapping("modify")
    public ResponseVO<Void> modifyGroup(Long doctorId, Long id, String name) throws BusinessException {
        LOGGER.info("修改分组名：doctorId={}, id={}, name={}", doctorId, id, name);
        // 2.2.0 分组名称逻辑变更：不能为空
        name = GroupUtil.handleName(name);
        if (StringUtils.isBlank(name)) {
            LOGGER.info(" patientGroup modify ERROR ; illegal name : doctorId {},name {}", doctorId, name);
            throw new BusinessException(ExceptionCodes.EMOJI_ERROR);
        }

        // V2.5.0 统一校验长度
        GroupUtil.checkGroupNameLength(name);

        // 2.3 分组名称判断输入格式
        GroupUtil.checkGroupNameFormat(name);

        this.patientGroupV2Service.updateGroup(doctorId, id, name);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    @ApiOperation(value = "获取分组中的患者信息 by Mars")
    @ApiImplicitParams({
            @ApiImplicitParam(paramType = "query", name = "doctorId", value = "医生id", dataType = "Long", required = true),
            @ApiImplicitParam(paramType = "query", name = "groupId", value = "分组id", dataType = "Long", required = true)
    })
    @RequestMapping("listUser")
    public ResponseVO<List<PatientUserGroupVo>> listUserGroup(@RequestParam Long doctorId, @RequestParam Long groupId) throws Exception {
        List<PatientUserGroupVo> vo = this.patientGroupV2Service.findListUserGroup(groupId, doctorId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, vo);
    }

    @GetMapping("/listUser/inGroup")
    @ApiOperation(value = "医生分组中的患者", notes = "医生分组中的患者")
    public Result<List<PatientVo>> listUserListInGroup(@RequestParam("doctorId") @NotNull(message = "医生ID不能为空") Long doctorId,
                                                       @RequestParam("groupId") @NotNull(message = "分组ID不能为空") Long groupId) {
        log.info("医生分组添加患者时分页展示医生患者doctorId:{}, groupId:{}", doctorId, groupId);
        return Result.success(this.patientGroupV2Service.listUserListInGroup(doctorId, groupId));
    }

    @GetMapping("/listUser/notInAllGroup")
    @ApiOperation(value = "医生分组添加患者时分页展示医生患者", notes = "医生分组添加患者时分页展示医生患者")
    public Result<PageResult<PatientVo>> notInAllGroup(@RequestParam("doctorId") @NotNull(message = "医生ID不能为空") Long doctorId,
                                                       @RequestParam("groupId") @NotNull(message = "分组ID不能为空") Long groupId,
                                                       @RequestParam("systemGroupFlag") @NotNull(message = "是否临观分组不能为空") Boolean systemGroupFlag,
                                                       PageParamVO pageParamVO) {
        log.info("医生分组添加患者时分页展示医生患者doctorId:{}, groupId:{}, pageParamVO:{}", doctorId, groupId, pageParamVO);
        return Result.success(this.patientGroupV2Service.listUserListNotInAllGroup(doctorId, groupId, systemGroupFlag, pageParamVO));
    }

    @ApiOperation(value = "获取该医生的全部分组患者信息")
    @GetMapping("/listUser/allGroupAndPatient")
    public Result<List<PatientGroupUserDetailVO>> listUserAllGroupAndPatient(@RequestParam @NotNull(message = "医生id为空") Long doctorId) {
        log.info("4.2获取该医生的全部分组患者信息doctorId:{}", doctorId);
        List<PatientGroupUserDetailVO> patientGroupUserDetailVOList = this.patientGroupV2Service.listUserAllGroupAndPatient(doctorId);
        return Result.success(patientGroupUserDetailVOList);
    }

    /**
     * <患者分组删除>
     * <详细描述>
     * @return String <返回值描述>
     * @throws
     *         @Throws 异常信息
     * @History 2015年6月21日 下午5:19:05 by chenlin
     * todo 4.3 重构
     */
    @RequestMapping("remove")
    public ResponseVO<Void> removeGroup(Long doctorId, String ids) {
        log.info("医生分组添加患者时分页展示医生患者doctorId:{}, groupId:{}, pageParamVO:{}", doctorId, ids);
        if (ids != null) {
            String[] idArr = ids.split(",");
            for (String id : idArr) {
                this.patientGroupV2Service.deleteGroup(Long.valueOf(id));
            }
        }
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 向常规分组中添加患者
     * todo 4.3 重构
     * @param doctorId
     * @param groupId
     * @param patientIds
     * @return
     * @throws BusinessException
     */
    @RequestMapping("addUser")
    public ResponseVO<Void> addUser2Group(Long doctorId, Long groupId, String patientIds) throws BusinessException {
        this.patientGroupV2Service.saveUser2Group(groupId, patientIds);
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS);
    }

    /**
     * <从分组中删除患者>
     * <详细描述>
     * @return String <返回值描述>
     * @Throws 异常信息
     * @History 2015年6月21日 下午5:19:05 by chenlin
     * todo 4.3 重构
     */
    @RequestMapping("removeUser")
    public ResponseVO<Void> removeUser2Group(Long doctorId, Long groupId, String patientIds) throws BusinessException {
        this.patientGroupV2Service.deleteUser2Group(groupId, patientIds);
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS);
    }

    /**
     * 获取医生所有分组
     * @Description 获取医生所有分组，勾选出患者所在分组
     * @param doctorId
     * @param patientId
     * @return
     * @throws BusinessException
     * @History 2017年6月9日 by wangchuan
     * 全病程4.2增加平台组
     */
    @ApiOperation(value = "获取医生所有分组", notes = "获取医生所有分组。注意：groupCount字段在本接口中忽略！", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query") })
    @RequestMapping("/list/allGroup")
    public ResponseVO<List<PatientGroupVo>> getAllGroupList(Long doctorId, Long patientId) throws BusinessException {
        LOGGER.info("获取医生所有分组，doctorId={}, patientId={}", doctorId, patientId);
        if (doctorId == null) {
            LOGGER.info("获取医生所有分组，医生ID为空");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        // 医生所有的分组，标记出患者所在的分组
        List<PatientGroupVo> groupList = this.patientGroupV2Service.getAllGroupListByDoctor(doctorId, patientId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, groupList);
    }

    /**
     * 添加或者移除患者
     * @Description
     * @param doctorId 医生ID
     * @param patientId 患者ID
     * @param groupIds 分组id字符串，逗号分隔
     * @return
     * @throws BusinessException
     * @History 2017年6月9日 by wangchuan
     * todo 4.3 重构
     */
    @ApiOperation(value = "从分组中添加或者移除患者", notes = "从分组中添加或者移除患者", httpMethod = "POST")
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "groupIds", value = "患者所在分组ID串，逗号分隔。需要从全部分组中移除时，传空串''", required = true, dataType = "String", paramType = "query"),
            @ApiImplicitParam(name = "activityGroupId", value = "临观组id，没有传0", required = true, dataType = "long", paramType = "query")
    })
    @RequestMapping("/modify/doctorModifyPatientGroup")
    public ResponseVO<Void> doctorModifyPatientGroup(Long doctorId, Long patientId, String groupIds, Long activityGroupId) throws BusinessException {
        LOGGER.info("从分组中添加或者移除患者，doctorId={}, patientId={}, groupIds={}，activityGroupId={}", doctorId, patientId, groupIds, activityGroupId);
        if (doctorId == null || patientId == null || groupIds == null || activityGroupId == null) {
            LOGGER.info("从分组中添加或者移除患者，医生id、患者id或组id串为空");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }

        // 添加或移除操作 普通组
        this.patientGroupV2Service.updatePatientIncluded(doctorId, patientId, groupIds);

        // 添加或移除操作 临观组
        return this.activityGroupPatientDetailService.checkAndOperateGroup(OperateTypeEnum.DOCTOR.getCode(), null, doctorId, patientId, activityGroupId);
    }

}