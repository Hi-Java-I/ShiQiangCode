package com.naiterui.ehp.bs.patient.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.followup.PatientFollowUpPlanCardVO;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.response.doctorassistant.PatientOtherBacklogInfoVO;
import com.drstrong.health.common.response.doctorassistant.PrescriptionBacklogInfoVO;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.fullcourseservices.FullCourseRecordResponse;
import com.drstrong.health.common.vo.prescription.PatientPrescriptionVO;
import com.google.common.collect.Lists;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.bo.im.ApplyInterviewPramsBO;
import com.naiterui.ehp.bp.support.exception.BaseExceptionCodes;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.support.utils.JwtHelper;
import com.naiterui.ehp.bp.utils.beans.JacksonMapper;
import com.naiterui.ehp.bp.utils.biz.NameUtils;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bs.patient.dto.bind.ConsultDoctorTeamDTO;
import com.naiterui.ehp.bs.patient.entity.FullCourseRecord;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.feign.ImFeginClient;
import com.naiterui.ehp.bs.patient.plus.DoctorFeignClientPlus;
import com.naiterui.ehp.bs.patient.prodocl.MPatientDocument;
import com.naiterui.ehp.bs.patient.service.*;
import com.naiterui.ehp.bs.patient.utils.ConfigKeyUtil;
import com.naiterui.ehp.bs.patient.utils.cache.CommonCacheUtil;
import com.naiterui.ehp.bs.patient.utils.cache.PatientCacheUtil;
import com.naiterui.ehp.bs.patient.utils.constants.PatientConstant;
import com.naiterui.ehp.bs.patient.utils.exception.PatientBusinessException;
import com.naiterui.ehp.bs.patient.vo.ConsultDetail;
import com.naiterui.ehp.bs.patient.vo.ConsultListParamVO;
import com.naiterui.ehp.bs.patient.vo.doctor.DoctorVO;
import com.naiterui.ehp.bs.patient.vo.fullcourseservices.JoinCourseServicesRequest;
import com.naiterui.ehp.bs.patient.vo.parameters.BindDoctorRequest;
import com.naiterui.ehp.bs.patient.vo.patient.*;
import com.naiterui.ehp.bs.patient.vo.requestparam.DeleteDocument;
import com.naiterui.ehp.bs.patient.vo.requestparam.PatientBaseParam;
import com.naiterui.ehp.bs.patient.vo.requestparam.WXParam;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 患者基础信息接口服务
 *
 * @version 2015年6月18日 下午5:09:49 by Amber
 * @Description 提供患者用户的创建、与B2C业务用户信息的对接、患者基础信息的编辑查询，患者档案信息的查询编辑。
 * @see
 */
@RequestMapping("patient")
@Controller
public class PatientController {

    private static final Logger LOGGER = LoggerFactory.getLogger(PatientController.class);

    @Autowired
    private IPatientService patientService;
    @Autowired
    private IPatientDocumentService patientDocumentService;
    @Autowired
    private IPatientDoctorService patientDoctorService;
    @Autowired
    private IConsultSessionService consultSessionServiceImpl;
    @Resource
    private DoctorFeignClientPlus doctorFeignClientPlus;

    @Resource
    private IFullCourseServicesService fullCourseServicesService;

    private static final String CMS_ATTENTION_REPLY = ConfigKeyUtil.getString(PatientConstant.CMS_ATTENTION_REPLY);



    /**
     * 根据来源绑定医患关系
     * @return
     */
    @PostMapping("/bindDoctorWithSource")
    @ResponseBody
    public Result<String> bindDoctorWithSource(@RequestBody BindDoctorRequest bindDoctorRequest) throws BusinessException {
        LOGGER.info("带来源参数绑定医生和患者 BindDoctorRequest:{}", bindDoctorRequest);
        Result<String> data = Result.success();
        data.data(patientService.bindDoctorWithSource(bindDoctorRequest));
        return data;
    }

    @PostMapping("/patientJoinDoctorTeam")
    @ResponseBody
    public Result<Void> patientJoinDoctorTeam(@RequestParam("teamId") Long teamId) throws BusinessException {
        LOGGER.info("patientJoinDoctorTeam teamId:{}", teamId);
        Long userId = UserUtil.getUserId();
        doctorFeignClientPlus.patientJoinDoctorTeam(userId, teamId);
        return Result.success();
    }


    /**
     * 登录
     * 患者端没有显示的登录流程,拿用户openId直接获取用户信息,含b2c用户信息。
     *
     * @param openId 微信openId
     *
     * @return
     *
     * @throws BusinessException String <用户账号异常>
     * @History 2015年6月19日 上午11:43:18 by Amber
     */
    @ResponseBody
    @RequestMapping("login")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String login(String openId) throws BusinessException {
        LOGGER.info("用户登陆 openId:{}", openId);
        // 参数校验
        if (StringUtils.isEmpty(openId)) {
            LOGGER.error("patient login ERROR ; openId is null : openId {}", openId);
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }
        PatientVO patientVo = patientService.login(openId);
        return PublicService.returnValue(ExceptionCodes.SUCCESS, patientVo);
    }

    /**
     * 关注注册（已弃用）
     * 虚拟注册，关注公众号时验证是否已有用户，已有用户返回用户信息，没有时生成患者用户。
     *
     * @param data
     *
     * @return
     *
     * @throws Exception String <返回值描述>
     * @History 2015年6月20日 上午11:51:24 by Amber
     */
    @ResponseBody
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @RequestMapping(value = "regist", method = RequestMethod.POST)
    public String regist(String data) throws Exception {
        try {
            LOGGER.info("patient regist start ; data {}", data);
            PatientVO patientVo;
            // 参数转换 暂定数组形式接受json参数，有时间会抽成统一处理，会有多个json参数的可能
            List<WXParam> patientParams = JacksonMapper.toList(data, WXParam.class);
            WXParam patientParam = patientParams.get(0);
            // 参数校验通过后注册
            if (patientParam.selfValidate()) {
                // 修改关注状态
                patientService.updateNoCancel(patientParam.getUnionId());

                patientVo = patientService.regist(patientParam);
                // 新患者，存入缓存。
                if (!patientVo.getOld()) {
                    this.setPatientInfoToCache(patientVo.getPatientId(), patientParam.getOpenid(), new Date());
                }
            } else {
                LOGGER.error("patient regist ERROR ; unionId or openId is null : data {}", data);
                return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
            }

            LOGGER.info("patient regist SUCCESS ; data {}", data);
            return PublicService.returnValue(ExceptionCodes.SUCCESS, patientVo);
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            LOGGER.error("patient regist ERROR ; data {}", data, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

    /**
     * 注册绑定接口统一 PatientController.registAndBind()</p>
     * 由于注册和绑定业务关系密切，接口依赖性较高，分开处理容易产生业务错误，因此整合患者注册加绑定逻辑。
     *
     * @param data     患者信息
     * @param doctorId 医生id 为空时表示患者自主注册
     *
     * @return
     *
     * @Author Amber
     * @Date 2015年12月7日
     * @since 1.0.0
     */
    @ResponseBody
    @RequestMapping(value = "registAndBind", method = RequestMethod.POST)
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiImplicitParams({ @ApiImplicitParam(name = "doctorId", value = "医生ID", required = false, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "activityId", value = "业务ID", required = false, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "source", value = "扫码来源(1：患者邀请医生二维码（默认）；2:活动找医生二维码；3：场景二维码)", required = false, dataType = "int",
                    paramType = "query") })
    public String registAndBind(String data, Long doctorId, Long activityId, Integer source) throws Exception {
        LOGGER.info("注册绑定接口 请求参数：data = {}, doctorId = {}, activityId = {}, source= {}", data, doctorId, activityId, source);

        // 医生包含科室信息
        DoctorVO doctor = null;
        String doctorName = "";
        WXParam patientParam = null;
        try {
            // 注册加绑定，返回医患关系VO，如果是自主注册，则医生节点存在，但无医生数据
            PersonalRelation personalRelation;
            // 参数转换 暂定数组形式接受json参数，有时间会抽成统一处理，会有多个json参数的可能
            List<WXParam> patientParams = JacksonMapper.toList(data, WXParam.class);
            patientParam = patientParams.get(0);
            // 参数校验通过后注册
            if (patientParam.selfValidate()) {
                // TODO: 待优化！！！！！
                // 更新用户关注状态，直接执行update，有则更新。
                patientService.updateNoCancel(patientParam.getUnionId());

                doctor = patientDoctorService.getDoctorByDoctorId(doctorId);
                // 注册加绑定
                personalRelation = patientService.registAndBind(patientParam, doctorId, activityId, source);

                PatientVO patientVO = personalRelation.getPatient();
                // 补充科室信息
                DoctorVO doctorVo = personalRelation.getDoctor();

                // 获取医生信息
                if (doctor != null) {
                    doctorName = doctor.getName();
                    doctorVo.setHospital(doctor.getHospital());
                    doctorVo.setDepartment(doctor.getDepartment());
                }
                if (patientVO != null && !patientVO.getOld()) {

                    if (doctorName != null) {
                        PatientCacheUtil.updateNewPatientDoctor(patientVO.getPatientId(), doctorName);
                    }
                }

                //处理特殊二维码消息
                /*DoctorCustomQrcode qrcode = qrcodeService.checkSceneQrcode(doctorId, activityId, source);
                if (qrcode != null && qrcode.getStrageId() != null) {
                    personalRelation.setIfReply(PersonalRelation.REPLY_YES);
                    patientService.processQrcodeMsg(qrcode, patientVO.getPatientId(), patientParam.getOpenid());
                } else {
                    personalRelation.setIfReply(PersonalRelation.REPLY_NO);
                }*/

            } else {
                LOGGER.error("patient regist ERROR ; unionId or openId is null : data {}, doctorId {}", data, doctorId);
                return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
            }

            LOGGER.info("patient regist SUCCESS ; data {}, doctorId {}", data, doctorId);
            LOGGER.info("重复绑定接口返回数据===[{}]", JSON.toJSONString(personalRelation));
            return PublicService.returnValue(ExceptionCodes.SUCCESS, personalRelation);
        } catch (BusinessException e) {
            if (e.getCode() == ExceptionCodes.HAVE_BOUND) {
                Map<String, Object> result = new HashMap<>();
                /*DoctorCustomQrcode qrcode = qrcodeService.checkSceneQrcode(doctorId, activityId, source);
                LOGGER.info("重复关注获取二维码策略:qrcode: {}", qrcode);
                if (qrcode != null && qrcode.getStrageId() != null) {
                    result.put("ifReply", PersonalRelation.REPLY_YES);
                    patientService.processQrcodeMsg(qrcode, (Long) ResourceHolder.getResource("patientId"), patientParam.getOpenid());
                } else {
                    result.put("ifReply", PersonalRelation.REPLY_NO);
                }*/
                result.put("doctorId", doctorId);
                if (doctor != null) {
                    result.put("name", doctor.getName());
                    result.put("hospital", doctor.getHospital());
                    result.put("department", doctor.getDepartment());
                }
                // 已绑定提醒信息格式化
                return PublicService.returnValue(e.getCode(), String.format(PatientConstant.HAVE_BINDED_DOCTOR, doctorName), result);
            }
            return PublicService.returnValue(e.getCode());
        }
    }

    /**
     * 互联网医院pc患者扫码绑定
     * PatientController.pcRegistAndBind()
     *
     * @param data
     * @param reportId
     *
     * @return
     *
     * @Author chenlin
     * @Date 2016年11月1日
     * @since 1.0.0
     */
    @ResponseBody
    @RequestMapping(value = "pcRegistAndBind", method = RequestMethod.POST)
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String pcRegistAndBind(String data, Long reportId) {

        if (StringUtils.isBlank(data) || reportId == null) {
            LOGGER.error("patient regist ERROR ; data {}, reportId {}", data, reportId);
            return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
        }
        Long doctorId = patientService.getDoctorIdByReportId(reportId);

        // 医生包含科室信息
        DoctorVO doctor = null;
        String doctorName = "";
        try {
            // 注册加绑定，返回医患关系VO，如果是自主注册，则医生节点存在，但无医生数据
            PersonalRelation personalRelation;
            // 参数转换 暂定数组形式接受json参数，有时间会抽成统一处理，会有多个json参数的可能
            List<WXParam> patientParams = JacksonMapper.toList(data, WXParam.class);
            WXParam patientParam = patientParams.get(0);
            // 参数校验通过后注册
            if (patientParam.selfValidate()) {
                // TODO: 待优化！！！！！
                // 更新用户关注状态，直接执行update，有则更新。
                patientService.updateNoCancel(patientParam.getUnionId());

                doctor = patientDoctorService.getDoctorByDoctorId(doctorId);
                // 注册加绑定
                personalRelation = patientService.registAndBind4PC(patientParam, doctorId, reportId, null, PatientConstant.QRCODE_SOURCE_PC);

                PatientVO patientVO = personalRelation.getPatient();
                // 补充科室信息
                DoctorVO doctorVo = personalRelation.getDoctor();

                // 获取医生信息
                if (doctor != null && doctorVo != null) {
                    doctorName = doctor.getName();
                    doctorVo.setHospital(doctor.getHospital());
                    doctorVo.setDepartment(doctor.getDepartment());
                }
                if (patientVO != null && !patientVO.getOld()) {

                    if (doctorName != null) {
                        PatientCacheUtil.updateNewPatientDoctor(patientVO.getPatientId(), doctorName);
                    }
                }

            } else {
                LOGGER.error("patient regist ERROR ; unionId or openId is null : data {}, doctorId {}", data, doctorId);
                return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
            }

            LOGGER.info("patient regist SUCCESS ; data {}, doctorId {}", data, doctorId);
            return PublicService.returnValue(ExceptionCodes.SUCCESS, personalRelation);
        } catch (BusinessException e) {
            if (e.getCode() == ExceptionCodes.HAVE_BOUND) {
                Map<String, Object> result = new HashMap<>();
                result.put("doctorId", doctorId);
                if (doctor != null) {
                    result.put("name", doctor.getName());
                    result.put("hospital", doctor.getHospital());
                    result.put("department", doctor.getDepartment());
                }
                // 已绑定提醒信息格式化
                return PublicService.returnValue(e.getCode(), String.format(PatientConstant.HAVE_BINDED_DOCTOR, doctorName), result);
            }
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            LOGGER.error("patient regist ERROR ; data {}, doctorId {}", data, doctorId, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

    /**
     * 添加新患者信息到缓存 PatientController.setPatientInfoToCache()
     *
     * @param patientId 患者id
     * @param openId    患者openId
     * @param registAt  注册时间
     *
     * @Author Amber
     * @Date 2015年12月7日
     * @since 1.0.0
     */
    private void setPatientInfoToCache(Long patientId, String openId, Date registAt) {
        try {
            // 参数校验
            if (patientId == null || StringUtils.isBlank(openId)) {
                LOGGER.error("setPatientInfoToCache ERROR ; patientId or openId is null : patientId {},openId {}", patientId, openId);
                return;
            }
            Map<String, String> patientMap = new HashMap<>();
            patientMap.put("userid", patientId.toString());
            patientMap.put("openid", openId);
            patientMap.put("ctime", DateUtil.formatDate(registAt, DateUtil.DATE_FORMAT));
            // 缓存患者信息
            PatientCacheUtil.addNewPatientInfoToRedis(patientId, patientMap);
            // 追加新患者
            PatientCacheUtil.appendNewPatientsKeyToRedis(patientId);
        } catch (Exception e) {
            LOGGER.error("setPatientInfoToCache ERROR ; patientId {},openId {}", patientId, openId, e);
        }
    }

    /**
     * 获取用户基础信息
     *
     * @param patientId 患者id
     *
     * @return
     *
     * @throws Exception String <参数异常、账户异常>
     * @History 2015年6月24日 下午6:12:54 by Amber
     */
    @ResponseBody
    @RequestMapping("base")
    @ApiOperation(value = "", httpMethod = "POST", produces = "application/json;utf-8")
    @ApiImplicitParams({ @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query") })
    public ResponseVO<PatientVO> getBaseInfo(Long patientId) throws Exception {


        try {
            // 参数校验
            if (patientId == null) {
                LOGGER.error("patient base ERROR ; illegal param : patientId is null");
                throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
            }

            LOGGER.info("patient base SUCCESS ; patientId {}", patientId);
            PatientVO patientVo = patientService.getPatientBaseInfo(patientId);
            return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, patientVo);
        } catch (BusinessException e) {
            return PublicService.returnResponseVO(e.getCode(), null);
        } catch (Exception e) {
            LOGGER.error("patient base ERROR ; patientId {}", patientId, e);
            return PublicService.returnResponseVO(ExceptionCodes.FAILED, null);
        }
    }

    /**
     * 3.1.1. 获取个人中心信息（侧边栏基本信息）
     * PatientController.simpleInfo()
     *
     * @param patientId
     *
     * @return
     *
     * @Author wangzehao
     * @Date 2016年7月22日
     * @since 1.0.0
     */
    @RequestMapping("simpleInfo")
    @ResponseBody
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public Object simpleInfo(Long patientId) {
        try {
            LOGGER.debug("调用获取个人中心信息（侧边栏基本信息） 接口，患者ID：{}", patientId);
            if (patientId == null) {
                return PublicService.returnValue(ExceptionCodes.INVALID_REQUEST);
            } else {
                SimpleInfo simpleInfo = patientService.getSimpleInfo(patientId);
                if (simpleInfo == null) {
                    return PublicService.returnValue(ExceptionCodes.USER_NOT_EXIST);
                } else {
                    return PublicService.returnValue(ExceptionCodes.SUCCESS, simpleInfo);
                }
            }
        } catch (Exception e) {
            LOGGER.error("调用获取个人中心信息（侧边栏基本信息） 接口错误，患者ID：{}", patientId, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

    /**
     * 废弃接口
     * 保存基础信息 手机号独立于基本信息存储，其他信息可批量编辑。 @2015-09-21 by zhoupeipei
     *
     * @param patientId 患者id
     * @param
     *
     * @return
     *
     * @throws Exception String <返回值描述>
     * @History 2015年6月24日 下午7:24:12 by Amber 2015年9月21日 by Amber
     */
    @ResponseBody
    @RequestMapping(value = "save", method = RequestMethod.POST)
    @ApiOperation(value = "患者保存基础信息 手机号独立于基本信息存储，其他信息可批量编辑", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiImplicitParams({ @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "name", value = "姓名", required = false, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "photo", value = "头像", required = false, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "gender", value = "性别(0女1男)", required = false, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "cityId", value = "城市ID", required = false, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "phone", value = "手机号", required = false, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "actionType", value = "操作类型(0/完善信息；1/认证手机号)", required = false, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "idCard", value = "身份证号[PT-2.14.0新增]", required = false, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "birthday", value = "出生日期[yyyy-MM-dd HH:mm:ss]", required = false, dataType = "string", paramType = "query") })
    public ResponseVO<PatientVO> saveBaseInfo(Long patientId, PatientBaseParam patientBaseParam, Integer actionType) throws Exception {
        // Map<String, Object> result = new HashMap<>();
        LOGGER.info("pateint save info , params : patientId {}, actionType {}, data {}", patientId, actionType,
                JacksonMapper.toJson(patientBaseParam));
        try {
            PatientVO patientVo;
            // 参数校验
            if (patientId == null || (StringUtils.isNotEmpty(patientBaseParam.getPhone()) && actionType == null)) {// 手机号不为空时，需要明确是新增还是修改
                LOGGER.error("patient save ERROR ; illegal param : patientId {},phone {},actionType {}", patientId, patientBaseParam.getPhone(),
                        actionType);
                return PublicService.returnResponseVO(ExceptionCodes.PARAM_ERROR, null);
            }

            // 校验年龄为数字，手机号为数字，且修改手机号时有验证码
            if (!patientBaseParam.saveValidate()) {
                LOGGER.error("patient save ERROR ; illegal param : patientId {},phone {},actionType {}", patientId, patientBaseParam.getPhone(),
                        actionType);
                return PublicService.returnResponseVO(ExceptionCodes.PARAM_ERROR, null);
            }
            // 绑定、修改手机号，验证码校验
            String phone = patientBaseParam.getPhone();
            if (StringUtils.isNotEmpty(phone)) {// 绑定手机
                String code = patientBaseParam.getCode();
                String cacheCode = CommonCacheUtil.getCodeFromRedis(actionType, phone);
                if (cacheCode == null) {// 验证码过期
                    LOGGER.error("patient save ERROR ;cacheCode is expire : patientId {},phone {},actionType {}", patientId,
                            patientBaseParam.getPhone(), actionType);
                    return PublicService.returnResponseVO(ExceptionCodes.PHONE_CODE_EXPIRE_PT, null);
                } else if (!cacheCode.equals(code)) {// 验证码错误
                    LOGGER.error("patient save ERROR ; code wrong : patientId {},phone {},actionType {}", patientId, patientBaseParam.getPhone(),
                            actionType);
                    return PublicService.returnResponseVO(ExceptionCodes.PHONE_CODE_WRONG_PT, null);
                }
                // 只更新手机号
                patientVo = patientService.savePhone(patientId, phone);

            } else {// 其他基本信息编辑，可单个编辑，可批量编辑。新值不能为null
                patientVo = patientService.saveBaseInfo(patientId, patientBaseParam);
                //result.put("patient", patientVo);
            }

            LOGGER.info("patient save SUCCESS ; patientId  {},phone {},name {},actionType {}", patientId, patientBaseParam.getPhone(),
                    patientBaseParam.getName(), actionType);
            return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, patientVo);
        } catch (BusinessException e) {
            return PublicService.returnResponseVO(e.getCode(), e.getMessage(), null);
        } catch (Exception e) {
            LOGGER.error("保存患者基本信息接口错误 请求参数：patientId = [{}], patientBaseParam = [{}], actionType = [{}]", patientId, patientBaseParam, actionType,
                    e);
            return PublicService.returnResponseVO(ExceptionCodes.FAILED, null);
        }
    }

    /**
     * 获取患者简报
     *
     * @param patientId 患者id
     *
     * @return
     *
     * @throws Exception String <患者简报>
     * @History 2015年6月25日 下午2:49:05 by Amber
     */
    @ResponseBody
    @RequestMapping("simple")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiImplicitParams({ @ApiImplicitParam(name = "patientId", value = "患者ID", required = true, dataType = "long", paramType = "query") })
    public ResponseVO<PatientVO> getSimple(Long patientId) {
        try {
            PatientVO patientVo = null;
            // 参数校验
            if (patientId == null) {
                LOGGER.error("patient simple ERROR ; illegal param : patientId is null");
                throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
            }

            patientVo = patientService.getSimpleInfo(patientId, "");
            LOGGER.info("patient simple SUCCESS ; patientId {}", patientId);
            return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, patientVo);
        } catch (BusinessException e) {
            return PublicService.returnResponseVO(e.getCode(), null);
        } catch (Exception e) {
            LOGGER.error("patient simple ERROR ; patientId {}", patientId, e);
            return PublicService.returnResponseVO(ExceptionCodes.FAILED, null);
        }
    }

    /**
     * 患者提交意见
     *
     * @param patientId  患者id
     * @param suggestion 意见内容
     * @param phone      手机号
     *
     * @return
     *
     * @throws Exception String <返回值描述>
     * @History 2015年6月25日 下午11:19:28 by Amber
     */
    @ResponseBody
    @RequestMapping(value = "suggest", method = RequestMethod.POST)
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String suggest(Long patientId, String suggestion, String phone) throws PatientBusinessException {
        // 表情过滤
        suggestion = NameUtils.handleUtf8mb4(suggestion, "");
        // 参数校验
        if (patientId == null || StringUtils.isEmpty(suggestion)) {
            LOGGER.error("patient suggest ERROR ; illegal param : patientId {},suggestion {}", patientId, suggestion);
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }
        try {
            patientService.saveSuggest(patientId, suggestion, phone);
        } catch (PatientBusinessException e) {
            throw new PatientBusinessException(ExceptionCodes.PATIENT_SUGGEST_ERROR, e);
        }
        LOGGER.info("patient suggest SUCCESS ; patientId {},suggestion {}，phone {}", patientId, suggestion, phone);
        return PublicService.returnValue(ExceptionCodes.SUCCESS);
    }

    /**
     * 获取患者档案
     *
     * @param patientId 患者id
     *
     * @return String <返回值描述>
     *
     * @throws Exception
     * @History 2015年6月28日 下午6:32:10 by Amber
     */
    @ResponseBody
    @RequestMapping("document/get")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String getDocument(Long patientId) throws Exception {
        try {
            // 参数校验
            if (patientId == null) {
                LOGGER.error("patient document get ERROR ; illegal param : patientId is null");
                return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
            }
            MPatientDocument patientDocument = patientDocumentService.getDocument(patientId);
            if (patientDocument.getMaritalStatus() == null) {
                patientDocument.setMaritalStatus((short) 0);
            }

            LOGGER.info("patient document get SUCCESS ; patientId {}", patientId);
            return PublicService.returnValue(ExceptionCodes.SUCCESS, patientDocument);
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            LOGGER.error("patient document get ERROR ; patientId {}", patientId, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }

    }

    /**
     * 保存档案
     *
     * @param patientId 患者id
     *
     * @return
     *
     * @throws Exception String <返回值描述>
     * @History 2015年6月26日 上午11:07:52 by Amber
     */
    @ResponseBody
    @RequestMapping(value = "document/save")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String saveDocument(Long patientId, String data) throws Exception {
        try {
            // 参数校验
            if (patientId == null) {
                LOGGER.error("patient document save ERROR ; illegal param : patientId is null,data {}", data);
                throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
            }
            List<MPatientDocument> datas = JacksonMapper.toList(data, MPatientDocument.class);

            // 参数校验
            if (datas.size() == 0) {
                LOGGER.error("patient document save ERROR ; data format error : patientId {},data {}", patientId, data);
                throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
            }
            MPatientDocument base = datas.get(0);

            MPatientDocument result = patientDocumentService.saveDocument(patientId, base);
            if (result.getMaritalStatus() == null) {
                result.setMaritalStatus((short) 0);
            }

            LOGGER.info("patient document save SUCCESS ; patientId {},data {}", patientId, data);
            return PublicService.returnValue(ExceptionCodes.SUCCESS, result);
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            LOGGER.error("patient document save ERROR ; patientId {},data {}", patientId, data, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

    /**
     * 删除档案
     * 设置某项档案为无
     *
     * @param patientId 患者id
     * @param data      删除参数
     *
     * @return
     *
     * @throws Exception String <返回值描述>
     * @History 2015年7月1日 上午2:09:44 by Amber
     */
    @ResponseBody
    @RequestMapping(value = "document/delete", method = RequestMethod.POST)
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String deleteDocument(Long patientId, String data) throws Exception {
        try {
            LOGGER.error("patient document delete patientId is {}:", patientId);
            PatientDocumentVO documentVo = null;
            // 参数校验
            if (patientId == null) {
                LOGGER.error("patient document delete ERROR ; illegal param : patientId is null ,data {}", data);
                PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
            }
            List<DeleteDocument> datas = JacksonMapper.toList(data, DeleteDocument.class);
            // 参数校验
            if (datas.size() == 0) {
                LOGGER.error("patient document delete ERROR ; illegal param : patientId {},data {}", patientId, data);
                throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
            }

            LOGGER.info("patient document delete SUCCESS ; illegal param : patientId {},data {}", patientId, data);
            return PublicService.returnValue(ExceptionCodes.SUCCESS, documentVo);
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            LOGGER.error("patient document delete ERROR ; patientId {},data {}", patientId, data, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

    /**
     * uid推送
     *
     * @param unionId 用户唯一标识
     * @param userId  b2c用户id
     *
     * @return String <返回值描述>
     *
     * @throws Exception
     * @History 2015年6月27日 下午2:32:34 by Amber
     */
    @ResponseBody
    @RequestMapping(value = "naiterui/bind", method = RequestMethod.POST)
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String b2cCallback(String unionId, Long userId) throws Exception {
        try {
            // 参数校验
            if (StringUtils.isEmpty(unionId) || userId == null || userId == 0) {
                LOGGER.error("patient  bind ERROR ; illegal param : unionId {},userId {}", unionId, userId);
                return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
            }
            patientService.addUser(unionId, userId);

            LOGGER.info("patient  bind SUCCESS ; unionId {},userId {}", unionId, userId);
            return PublicService.returnValue(ExceptionCodes.SUCCESS);
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            LOGGER.error("patient  bind ERROR ; unionId {},userId {}", unionId, userId, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

    /**
     * 获取患者私人医生信息，是否有私人医生。 PatientController.getPersonalInfo()
     *
     * @param openId
     *
     * @return
     *
     * @throws Exception
     * @Author Amber
     * @Date 2015年12月7日
     * @since 1.0.0
     */
    @ResponseBody
    @RequestMapping(value = "personal/info")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String getPersonalInfo(String openId) throws Exception {
        try {
            // 参数异常
            if (openId == null) {
                LOGGER.error("patient personal info ERROR ; illegal param : openId is null");
                return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
            }
            // 获取患者私人医生信息，是否有私人医生
            PatientVO patientVo = patientService.getPersonalInfo(openId);

            LOGGER.info("patient personal info SUCCESS ; openId {}", openId);
            return PublicService.returnValue(ExceptionCodes.SUCCESS, patientVo);
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            LOGGER.error("patient personal info ERROR ; illegal param : openId {}", openId, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

    /**
     * 获取患者信息，用于b2c生成处方单 PatientController.getPatientInfo()
     *
     * @param unionId
     *
     * @return
     *
     * @throws Exception
     * @Author Amber
     * @Date 2015年12月7日
     * @since 1.0.0
     */
    @ResponseBody
    @RequestMapping(value = "info")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String getPatientInfo(String unionId) throws Exception {
        try {
            if (StringUtils.isEmpty(unionId)) {
                LOGGER.error("patient info ERROR ; illegal param : unionId {}", unionId);
                return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
            }
            PatientVO patientVo = patientService.getPatientInfoForB2c(unionId);
            // 成功返回日志
            LOGGER.info("patient info SUCCESS ; unionId {}, result {}", unionId, patientVo);
            return PublicService.returnValue(ExceptionCodes.SUCCESS, patientVo);
        } catch (BusinessException e) {
            // 业务异常在抛出异常时log输出详细原因。
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            LOGGER.error("patient info ERROR ; unionId {}", unionId, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

    /**
     * 取消关注公众号 PatientController.cancelAttend()
     *
     * @param openId
     *
     * @return
     *
     * @Author Amber
     * @Date 2015年12月3日
     * @since 1.0.0
     */
    @ResponseBody
    @RequestMapping(value = "cancel", method = RequestMethod.POST)
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String cancelAttend(String openId) {
        try {
            // 参数检验
            if (StringUtils.isEmpty(openId)) {
                LOGGER.error("--cancel attend params ERROR, openId {}", openId);
                return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
            }
            // 取消关注
            patientService.cancelAttend(openId);
            LOGGER.error("--cancel attend  SUCCESS, openId {}", openId);
            return PublicService.returnValue(ExceptionCodes.SUCCESS);
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            LOGGER.error("--cancel attend FAILED, openId {}", openId, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

    /**
     * 获取用户openId PatientController.getOpenId()
     *
     * @param unionId
     *
     * @return
     *
     * @Author Amber
     * @Date 2015年12月3日
     * @since 1.0.0
     */
    @ResponseBody
    @RequestMapping(value = "openId")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String getOpenId(String unionId) {
        try {
            // 参数检验
            if (StringUtils.isEmpty(unionId)) {
                LOGGER.error("get openId params ERROR unionId {}", unionId);
                return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
            }
            PatientVO patientVo = patientService.getOpenId(unionId);
            LOGGER.info("get openId SUCCESS unionId {}, openId {} ", unionId, patientVo == null ? null : patientVo.getOpenId());
            return PublicService.returnValue(ExceptionCodes.SUCCESS, patientVo);
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            LOGGER.error("get openId  FAILED, unionId {}", unionId, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

    @ResponseBody
    @RequestMapping(value = "reSend", method = RequestMethod.POST)
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String resendCoupon(String patientIds, String key) {
        try {

            if (!StringUtils.isEmpty(patientIds)) {
                String[] patients = patientIds.split(",");
                //this.patientService.addCoupon(patients);
            }
            return PublicService.returnValue(ExceptionCodes.SUCCESS);
        } catch (Exception e) {
            LOGGER.error("reSend接口错误 请求参数：patientIds = [{}], key = [{}]", patientIds, key, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

    /**
     * 通过患者ID获取积分
     * PatientController.balance()
     *
     * @param patientId 患者ID
     * @param page      页数
     * @param num       每页显示条数
     *
     * @return
     *
     * @Author wangzehao
     * @Date 2016年7月22日
     * @since 1.0.0
     */
    @ResponseBody
    @RequestMapping(value = "balance")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public Object balance(Long patientId, @RequestParam(defaultValue = "1") int page, @RequestParam(defaultValue = "10") int num) {
        try {
            if (patientId == null) {
                LOGGER.error("获取患者积分时没有传患者ID");
                return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
            } else {
                LOGGER.debug("获取患者积分，患者ID：{} 页数：{} 每页显示条数：{}", patientId, page, num);
                return patientService.getBalance(patientId, page, num);
            }
        } catch (Exception e) {
            LOGGER.error("获取积分失败，患者ID：{}", patientId, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

    /**
     * PatientController.consultList()
     *
     * @param params
     *
     * @return
     *
     * @Author Gaoll
     * @Date 2016年8月12日
     * @since HZD-1.0.0
     */
    @ResponseBody
    @RequestMapping("consultList")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String consultList(ConsultListParamVO params) {

        try {

            PageVO<ConsultDetail> resultPage = consultSessionServiceImpl.findConsultList(params);
            return PublicService.returnValue(ExceptionCodes.SUCCESS, resultPage);

        } catch (BusinessException be) {
            LOGGER.error("patient consultList ERROR ; params={} ", params.toString(), be);
            return PublicService.returnValue(be.getCode(), be.getMessage(), null);
        } catch (Exception e) {
            LOGGER.error("patient consultList ERROR ; params={} ", params.toString());
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }



    @ResponseBody
    @PostMapping("joinCourseServices")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result<Void> joinCourseServices(@RequestBody JoinCourseServicesRequest joinCourseServicesRequest) {
        fullCourseServicesService.joinCourseServices(joinCourseServicesRequest);
        return Result.success();
    }

    @ResponseBody
    @PostMapping("/inner/initCourseServices")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseVO<Void> initCourseServices(@RequestBody JoinCourseServicesRequest joinCourseServicesRequest) {
        fullCourseServicesService.initCourseServices(joinCourseServicesRequest);
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS);
    }


    @ResponseBody
    @PostMapping("fullCourseServicesList")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result<List<FullCourseRecordResponse>> getAllList() {
        List<FullCourseRecord> result = fullCourseServicesService.getAllList();
        if (CollUtil.isEmpty(result)) {
            return Result.success(Lists.newArrayList());
        } else {
            return Result.success(result.stream().map(x -> BeanUtil.toBean(x, FullCourseRecordResponse.class)).collect(Collectors.toList()));
        }
    }

    @ResponseBody
    @PostMapping("fullCourseServices/getByFlag")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result<List<FullCourseRecordResponse>> getFullCourseServicesByFlag(@RequestParam("courseServicesFlag") Integer courseServicesFlag) {
        List<FullCourseRecord> result = fullCourseServicesService.getFullCourseServicesByFlag(courseServicesFlag);
        if (CollUtil.isEmpty(result)) {
            return Result.success(Lists.newArrayList());
        } else {
            return Result.success(result.stream().map(x -> BeanUtil.toBean(x, FullCourseRecordResponse.class)).collect(Collectors.toList()));
        }
    }

    @ResponseBody
    @PostMapping("/inner/selectByUcDoctorIdAndUcPatientId")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseVO<FullCourseRecordResponse> selectByUcDoctorIdAndUcPatientId(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId) {
        FullCourseRecord fullCourseRecord = fullCourseServicesService.selectByUcDoctorIdAndUcPatientId(ucDoctorId, ucPatientId);
        return PublicService.returnResponseVO(BaseExceptionCodes.SUCCESS, BeanUtil.toBean(fullCourseRecord, FullCourseRecordResponse.class));
    }

    @ResponseBody
    @PostMapping("/fullCourseServices/getByUcPatientIdList")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result<List<FullCourseRecordResponse>> getByUcPatientIdList(@RequestBody List<Long> ucPatientIdList) {
        List<FullCourseRecord> byUcPatientIdList = fullCourseServicesService.getByUcPatientIdList(ucPatientIdList);
        return Result.success(byUcPatientIdList.stream().map(x -> BeanUtil.toBean(x, FullCourseRecordResponse.class)).collect(Collectors.toList()));
    }

    /**
     * @Description 患者确认复诊日期，发送公众号消息
     * @Date 2024/5/12
     * @param ucDoctorId
     * @param ucPatientId
     * @return com.drstrong.health.common.model.Result<java.lang.Void>
    **/
    @ResponseBody
    @PostMapping("/sendPatientCureMessage")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result<Void> sendPatientCureMessage(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId,
                                               @RequestParam(name = "createdAccountType", required = false) Integer createdAccountType) {
        patientService.sendPatientCureMessage(ucDoctorId, ucPatientId, createdAccountType);
        return Result.success();
    }

    /**
     * @Description 患者修改复诊日期，发送公众号消息
     * @param ucDoctorId
     * @param ucPatientId
     **/
    @ResponseBody
    @GetMapping("/sendPatientofficialAccountMessage")
    @ApiOperation(value = "", httpMethod = "GET")
    public Result<Void> sendPatientofficialAccountMessage(@RequestParam("ucDoctorId") Long ucDoctorId, @RequestParam("ucPatientId") Long ucPatientId, @RequestParam("reserveDate") String reserveDate,@RequestParam("reserveId") Long reserveId){
        patientService.sendPatientofficialAccountMessage(ucDoctorId,ucPatientId,reserveDate,reserveId);
        return Result.success();
    }

    @ResponseBody
    @GetMapping("/realname-validation/check")
    @ApiOperation(value = "患者是否以实名认证", httpMethod = "GET")
    Result<PatientRealnameCheckVO> realnameValidationCheck() {
        return Result.success(patientService.realnameValidationCheck());
    }

    @ResponseBody
    @GetMapping("/repair/patientInfo")
    @ApiOperation("补充患者名字拼音信息")
    public Result<Void> repairPatientNamePY(@RequestParam(required = false, name = "patientUcIds") List<Long> patientUcIds) {
        patientService.repairPatientNamePY(patientUcIds);
        return Result.success();
    }

    @ResponseBody
    @PostMapping("/consultDoctorTeam")
    @ApiOperation(value = "咨询医生团队", httpMethod = "POST")
    public Result<Void> consultDoctorTeam(@RequestBody ConsultDoctorTeamDTO request) {
        patientService.consultDoctorTeam(request);
        return Result.success();
    }

    @ResponseBody
    @PostMapping("/pageQuery/followUpPlanCard")
    @ApiOperation(value = "诊疗记录(疗效反馈)", httpMethod = "POST")
    public Result<PageResult<PatientFollowUpPlanCardVO>> pageQueryFollowUpPlanCard(@RequestParam(value = "doctorUcId", required = false) Long doctorUcId,
                                                                                   @RequestParam(value = "patientProfileSearchKey", required = false) String patientProfileSearchKey,
                                                                                   @RequestParam(value = "pageNo", required = false, defaultValue = "1") Integer pageNo,
                                                                                   @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize) {
        return Result.success(patientService.pageQueryFollowUpPlanCard(pageNo, pageSize, doctorUcId, patientProfileSearchKey));
    }

    @ResponseBody
    @PostMapping("/pageQuery/prescriptionInfo")
    @ApiOperation(value = "诊疗记录(治疗方案)", httpMethod = "POST")
    public Result<PageResult<PatientPrescriptionVO>> pageQueryPrescriptionInfo(@RequestParam(value = "doctorUcId", required = false) Long doctorUcId,
                                                                               @RequestParam(value = "patientProfileSearchKey", required = false) String patientProfileSearchKey,
                                                                               @RequestParam(value = "pageNo", required = false, defaultValue = "1") Integer pageNo,
                                                                               @RequestParam(value = "pageSize", required = false, defaultValue = "10") Integer pageSize) {
        return Result.success(patientService.pageQueryPrescriptionInfo(doctorUcId, patientProfileSearchKey, pageNo, pageSize));
    }
}
