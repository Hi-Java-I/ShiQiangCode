package com.naiterui.ehp.bs.patient.controller;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.QueryDoctorRequest;
import com.drstrong.health.common.response.RecommendDoctorResponse;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.common.repository.page.PageParamVO;
import com.naiterui.common.repository.page.PageVO;
import com.naiterui.ehp.bp.domain.ConsultSession;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.support.exception.PublicService;
import com.naiterui.ehp.bp.support.exception.ResponseVO;
import com.naiterui.ehp.bp.support.security.HeaderConstant;
import com.naiterui.ehp.bs.patient.exception.ExceptionCodes;
import com.naiterui.ehp.bs.patient.service.IConsultSessionService;
import com.naiterui.ehp.bs.patient.service.IDrMedicationRecomService;
import com.naiterui.ehp.bs.patient.service.IPatientDoctorService;
import com.naiterui.ehp.bs.patient.service.IRewardService;
import com.naiterui.ehp.bs.patient.utils.CacheUtils;
import com.naiterui.ehp.bs.patient.utils.cache.PatientCacheUtil;
import com.naiterui.ehp.bs.patient.utils.constants.PatientConstant;
import com.naiterui.ehp.bs.patient.utils.exception.PatientBusinessException;
import com.naiterui.ehp.bs.patient.vo.doctor.DoctorCheckVO;
import com.naiterui.ehp.bs.patient.vo.doctor.DoctorVO;
import com.naiterui.ehp.bs.patient.vo.doctor.RecommendDoctorVO;
import com.naiterui.ehp.bs.patient.vo.doctor.RewardVO;
import com.naiterui.ehp.bs.patient.vo.patient.PatientAssistantVO;
import com.naiterui.ehp.bs.patient.vo.patient.PersonalRelation;
import com.naiterui.ehp.bs.patient.vo.requestparam.PatientDoctorVo;
import com.naiterui.ehp.bs.patient.vo.requestparam.QueryDoctorParam;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 患者与医生相关业务接口
 *
 * @version 2015年6月22日 下午12:00:21 by Amber
 * @Description 患者绑定私人医生、关注医生、评价医生、查询医生等相关接口
 */
@Api(tags = "患者与医生相关业务接口API")
@RequestMapping("patient/doctor")
@RestController
public class PatientDoctorController {

    private static final Logger LOGGER = LoggerFactory.getLogger(PatientDoctorController.class);

    private final IRewardService rewardService;
    private final IPatientDoctorService patientDoctorService;
    private final IConsultSessionService consultSessionService;
    private final IDrMedicationRecomService drMedicationRecomService;

    public PatientDoctorController(IRewardService rewardService, IPatientDoctorService patientDoctorService, IConsultSessionService consultSessionService, IDrMedicationRecomService drMedicationRecomService) {
        this.rewardService = rewardService;
        this.patientDoctorService = patientDoctorService;
        this.consultSessionService = consultSessionService;
        this.drMedicationRecomService = drMedicationRecomService;
    }

    /**
     * 患者绑定医生
     * 患者扫描医生二维码绑定私人医生关系
     *
     * @param doctorId  医生推荐码
     * @param patientId 患者id
     *
     * @return
     *
     * @History 2015年6月21日 上午11:21:35 by Amber
     */
    @ResponseBody
    @RequestMapping(value = "bind", method = RequestMethod.POST)
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String addPersonalDoctor(Long doctorId, Long patientId, Integer firstRecom, Integer isOld) {


        LOGGER.info("患者绑定医生 请求参数：doctorId = [{}], patientId = [{}], firstRecom = [{}], isOld = [{}]", doctorId, patientId, firstRecom, isOld);

        String doctor = null;
        try {
            PersonalRelation personalRelation;
            // 参数校验
            if (patientId == null || patientId < 0 || doctorId == null || firstRecom == null || isOld == null) {
                LOGGER.error("patient doctor bind ERROR ; illegal param : doctorId {},patient {},firstRecom {},isOld{}", doctorId,
                        patientId, firstRecom, isOld);
                throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
            }

            // 来自1.0旧二维码的绑定请求，终止绑定，提示用户：医生二维码已过期，如有问题请咨询客服热线020-29198502。
            if (isOld == 1) {
                LOGGER.error("patient doctor bind ERROR ; useless QC code : doctorId {},patient {},firstRecom {},isOld{}", doctorId,
                        patientId, firstRecom, isOld);
                throw new PatientBusinessException(ExceptionCodes.PATIENT_DOCTOR_CODE_EXPIRE);
            }

            doctor = this.patientDoctorService.getDoctorName(doctorId);
            // TODO:密钥校验
            personalRelation = this.patientDoctorService.addPersonalDoctor(doctorId, patientId, firstRecom, PatientConstant.PERSONAL_SOURCE_WEIXIN);

            if (firstRecom == 1) {// 新患者推送消息关联第一个推荐医生
                // 更新患者缓存(患者注册为完善资料缓存-供三天推送资料使用)
                this.updatePatientRedis(patientId, doctor);
            }

            LOGGER.info("patient doctor bind SUCCESS ; doctorId {},patient {},firstRecom {},isOld{}, cantalk {}", doctorId, patientId,
                    firstRecom, isOld, personalRelation.getPatient() == null ? null : personalRelation.getPatient().getCanTalk());
            return PublicService.returnValue(ExceptionCodes.SUCCESS, personalRelation);
        } catch (BusinessException e) {
            if (e.getCode() == ExceptionCodes.HAVE_BOUND) {
                // 已绑定提醒信息格式化
                return PublicService.returnValue(e.getCode(), String.format(PatientConstant.HAVE_BINDED_DOCTOR, doctor), null);
            }
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            LOGGER.error("patient doctor bind ERROR ; doctorId {},patient {},firstRecom {},isOld{}", doctorId, patientId, firstRecom,
                    isOld, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

    /**
     * 更新新患者最新绑定医生信息
     * PatientDoctorController.updatePatientRedis()<BR>
     * <P>Author : Amber </P>
     * <P>Date : 2015年9月16日 </P>
     *
     * @param patientId
     * @param doctor
     */
    private void updatePatientRedis(Long patientId, String doctor) {
        try {
            if (patientId == null || StringUtils.isBlank(doctor)) {
                LOGGER.error("updatePatientRedis ERROR ; patientId or doctor is null : patientId {}, doctor {}", patientId, doctor);
                return;
            }
            PatientCacheUtil.updateNewPatientDoctor(patientId, doctor);

        } catch (Exception e) {
            LOGGER.error("updatePatientRedis ERROR ; patientId {}, doctor {}", patientId, doctor, e);
        }
    }

    /**
     * 关注医生
     *
     * @param doctorId  医生id
     * @param patientId 患者id
     *
     * @return
     *
     * @History 2015年6月21日 下午9:15:32 by Amber
     */
    @ResponseBody
    @RequestMapping("attend")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String attendDoctor(Long doctorId, Long patientId) {

        try {
            // 参数校验
            if (doctorId == null || doctorId < 0 || patientId == null || patientId < 0) {
                LOGGER.error("patient doctor attend ERROR ; illegal param : doctorId {},patientId {}", doctorId, patientId);
                throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
            }
            // TODO:密钥校验
            DoctorVO doctorVo = this.patientDoctorService.addAttendDoctor(patientId, doctorId);
            doctorVo.setFansNum(this.patientDoctorService.getDoctorFansNum(doctorId));
            // 更新医生新增粉丝数缓存
            String key = CacheUtils.getDoctorNewFansKey(doctorId);
            this.addDoctorNewNums(key, 1);

            LOGGER.info("patient doctor attend SUCCESS ; doctorId {},patientId {}", doctorId, patientId);
            return PublicService.returnValue(ExceptionCodes.SUCCESS, doctorVo);
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            LOGGER.error("patient doctor attend ERROR ; doctorId {},patientId {}", doctorId, patientId, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

    /**
     * 取消关注
     *
     * @param doctorId  医生id
     * @param patientId 患者id
     *
     * @return
     *
     * @History 2015年6月21日 下午10:12:34 by Amber
     */
    @ResponseBody
    @RequestMapping("cancel")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String cancelAttend(Long doctorId, Long patientId) {


        try {
            // 参数校验
            if (doctorId == null || doctorId < 0 || patientId == null || patientId < 0) {
                LOGGER.error("patient doctor cancel ERROR ; illegal param : doctorId {},patientId {}", doctorId, patientId);
                throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
            }
            // TODO:密钥校验
            DoctorVO doctorVo = this.patientDoctorService.deleteAttend(patientId, doctorId);
            doctorVo.setFansNum(this.patientDoctorService.getDoctorFansNum(doctorId));

            LOGGER.info("patient doctor cancel SUCCESS ; doctorId {},patientId {}", doctorId, patientId);
            return PublicService.returnValue(ExceptionCodes.SUCCESS, doctorVo);
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            LOGGER.error("patient doctor cancel ERROR ; doctorId {},patientId {}", doctorId, patientId, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

    /**
     * 查找医生
     *
     * @param keyword      关键字
     * @param departmentId 部门id
     * @param cityId       城市id
     *
     * @return
     *
     * @History 2015年6月23日 上午10:48:11 by Amber
     */
    @ResponseBody
    @RequestMapping("find")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String findDoctors(String keyword, Integer departmentId, Integer cityId, Long patientId, PageParamVO pageParamVO) {


        LOGGER.info("查找医生(find) 请求参数：keyword = [{}], departmentId = [{}], cityId = [{}], patientId = [{}], pageParamVO = [{}]", keyword, departmentId,
                cityId, patientId, pageParamVO);
        try {
            PageVO<DoctorVO> page;
            if (keyword == null) {
                keyword = "";
            }
            page = this.patientDoctorService.findDoctors(keyword, departmentId, cityId, patientId, pageParamVO.getPage(), pageParamVO.getNum());

            return PublicService.returnValue(ExceptionCodes.SUCCESS, page);
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            LOGGER.error("查找医生(find)接口错误 请求参数：keyword = [{}], departmentId = [{}], cityId = [{}], patientId = [{}], pageParamVO = [{}]", keyword,
                    departmentId, cityId, patientId, pageParamVO, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

    /**
     * 查找医生
     *
     * @param keyword      关键字
     * @param departmentId 部门id
     * @param cityId       城市id
     *
     * @return
     *
     * @History 2015年6月23日 上午10:48:11 by Amber
     */
    @ResponseBody
    @RequestMapping("get")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String getDoctors(String keyword, Integer departmentId, Integer cityId, Long patientId, PageParamVO pageParamVO) {


        LOGGER.info("查找医生(get) 请求参数：keyword = [{}], departmentId = [{}], cityId = [{}], patientId = [{}], pageParamVO = [{}]", keyword, departmentId,
                cityId, patientId, pageParamVO);
        try {
            PageVO<DoctorVO> page;
            if (keyword == null) {
                keyword = "";
            }
            page = this.patientDoctorService.getDoctors(keyword, departmentId, cityId, patientId, pageParamVO.getPage(), pageParamVO.getNum());

            return PublicService.returnValue(ExceptionCodes.SUCCESS, page);
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            LOGGER.error("查找医生(get)接口错误 请求参数：keyword = [{}], departmentId = [{}], cityId = [{}], patientId = [{}], pageParamVO = [{}]", keyword,
                    departmentId, cityId, patientId, pageParamVO, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

    /**
     * 获取医生简报
     *
     * @param doctorId 医生id
     *
     * @return
     *
     * @History 2015年6月25日 下午2:48:39 by Amber
     */
    @ResponseBody
    @RequestMapping("simple")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String getSimple(Long doctorId) {
        LOGGER.info("获取医生简报 请求参数：doctorId = [{}]", doctorId);
        try {
            DoctorVO doctorVo;
            // 参数校验
            if (doctorId == null || doctorId < 0) {
                LOGGER.error("patient doctor simple ERROR ; doctorId is null : doctorId {}", doctorId);
                throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
            }
            doctorVo = this.patientDoctorService.getSimpleDoctor(doctorId);

            return PublicService.returnValue(ExceptionCodes.SUCCESS, doctorVo);
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            LOGGER.error("patient doctor simple ERROR ; doctorId {}", doctorId, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

    /**
     * 评论医生
     *
     * @param patientId 患者id
     *
     * @return
     *
     * @throws Exception String <返回值描述>
     * @History 2015年6月25日 下午9:55:06 by Amber
     */
    @ResponseBody
    @RequestMapping("comment")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseVO<DoctorVO> comment(Long consultId, String sessionId, Long patientId) throws BusinessException {


        LOGGER.info("评价医生接口 请求数据: consultId:{} sessionId:{} patientId:{}", consultId, sessionId, patientId);
        // 参数校验
        if ((consultId == null && StringUtils.isBlank(sessionId)) || patientId == null) {
            LOGGER.error("评价医生接口请求参数错误 ; consultId:{} sessionId:{} patientId:{}", consultId, sessionId, patientId);
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }

        // 获取会话信息
        ConsultSession consultSession = this.consultSessionService.getConsultSession(consultId, sessionId);
        // 如果会话不存在，或者会话中的患者id跟当前患者id不匹配不允许评价
        if ((consultSession == null) || (patientId.longValue() != consultSession.getPatientId().longValue())) {
            LOGGER.error("评价医生接口，回话信息不存在 consultId {}, sessionId {}", consultId, sessionId);
            throw new PatientBusinessException(ExceptionCodes.COMMENT_DOCTOR_NOT_PERSONAL);
        }

        DoctorVO doctorVo = this.patientDoctorService.getCommentInfoToDoctor(consultSession, patientId);
        return PublicService.returnResponseVO(doctorVo);
    }

    /**
     * 获取医生大白出诊信息（给IM调用）
     *
     * @param doctorId 医生id
     *
     * @return String <大白云诊时间，包括在线状态>
     *
     * @History 2015年7月7日 下午7:03:54 by Amber
     */
    @ResponseBody
    @RequestMapping("online")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String getDoctorOnlineInfo(Long doctorId) {
        try {
            if (doctorId == null) {
                LOGGER.error("patient doctor online ERROR ; doctorId is null");
                return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
            }
            boolean isOn = this.patientDoctorService.validateDoctorOnline(doctorId);
            if (isOn) {
                // 在线
                return "1";
            } else {
                // 不在线
                return "0";
            }
        } catch (Exception e) {
            LOGGER.error("patient doctor online ERROR ; doctorId {}", doctorId, e);
            return "0";
        }
    }

    /**
     * 获取最新的私人医生
     * PatientDoctorController.getNewPersonalDoctor()<BR>
     * <P>Author : Amber </P>
     * <P>Date : 2015年9月11日 </P>
     *
     * @param patientId
     *
     * @return
     */
    @ResponseBody
    @RequestMapping("new")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String getNewPersonalDoctor(Long patientId) {


        // 参数已修复
        if (patientId == null) {
            LOGGER.error("patient doctor new ERROR ; patientId is null");
            return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
        }

        DoctorVO doctorVo = this.patientDoctorService.getNewPersonalDoctor(patientId);

        LOGGER.info("patient doctor new SUCCESS ; patientId {}", patientId);
        return PublicService.returnValue(ExceptionCodes.SUCCESS, doctorVo);

    }

    /**
     * 更新医生新增数值
     * TODO:缓存优化
     *
     * @param key    缓存key
     * @param change 变化值，可增可减
     *
     * @return void <返回值描述>
     *
     * @History 2015年6月30日 下午8:11:41 by Amber
     */
    private void addDoctorNewNums(String key, int change) {
        try {
            String value = RedisUtil.valueOps().getString(key);
            if (value == null) {
                RedisUtil.valueOps().set(key, "1");
            } else {
                int num = Integer.parseInt(value);
                num += change;
                if (num < 0) {
                    num = 0;
                }
                RedisUtil.valueOps().set(key, num + "");
            }
        } catch (Exception e) {
            LOGGER.error("--------- addDoctorNewNums ERROR ;", e);
        }
    }

    /**
     * 根据患者id查询关注医生列表
     *
     * @return
     *
     * @Description PatientDoctorController.getPrivateDoctorList()
     * @Author linhf
     * @Date 2016年4月21日
     * @since 1.0.0
     */
    @ResponseBody
    @RequestMapping("privateDoctor/my")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String getPrivateDoctorList(PatientDoctorVo param) throws PatientBusinessException {

        LOGGER.info("根据患者id查询关注医生列表 请求参数：param = [{}]", param);

        // 校验参数
        if (null == param || param.getPatientId() == null) {
            LOGGER.error("patient doctor list error ; patientId {}", null == param ? "" : param.getPatientId());
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }

        // 设置分页信息 <=0 查询全部
        if (param.getPage() <= 0) {
            param.setPage(1);
        }

        if (param.getNum() <= 0) {
            param.setNum(0);
        }

        PageVO<DoctorVO> pageVo = this.patientDoctorService.getPrivateDoctorList(param.getPatientId(), param.getPage(), param.getNum());

        return PublicService.returnValue(ExceptionCodes.SUCCESS, pageVo);

    }

    /**
     * 根据医生id查询
     * PatientDoctorController.getRewardList()
     *
     * @param doctorId
     * @param page
     * @param num
     *
     * @return
     *
     * @Author xuchong
     * @Date 2016年6月16日
     * @since 1.0.0
     */
    @ResponseBody
    @RequestMapping("rewardlist")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String getRewardList(Long doctorId, Integer page, Integer num) {
        try {
            // 参数校验
            if (doctorId == null || doctorId < 0) {
                LOGGER.error("patient doctor get reward ERROR ; illegal param : doctorId {}", doctorId);
                throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
            }
            if (page == null) {
                page = 1;
            }
            if (num == null) {
                num = 10;
            }
            PageVO<RewardVO> pageVo = this.rewardService.getRewardListByDoctorId(doctorId, page, num);
            return PublicService.returnValue(ExceptionCodes.SUCCESS, pageVo);
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            LOGGER.error("rewardlist接口错误 请求参数：doctorId = [{}], page = [{}], num = [{}]", doctorId, page, num, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

    /**
     * 通过患者ID和医生ID获取患者是否初复诊
     *
     * @param patientId 患者ID
     * @param doctorId  医生ID
     *
     * @return
     */
    @RequestMapping("firstisit")
    @ResponseBody
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public Object firstisit(Long patientId, Long doctorId) {


        try {
            if (patientId != null && doctorId != null) {
                return PublicService.returnValue(ExceptionCodes.SUCCESS, this.drMedicationRecomService.firstisit(patientId, doctorId));
            } else {
                return PublicService.returnValue(ExceptionCodes.PARAM_ERROR);
            }
        } catch (Exception e) {
            LOGGER.error("获取推荐列表错误，患者ID:{} 医生ID：{} ", patientId, doctorId, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

    /**
     * 咨询列表中获取医生详情接口
     * PatientDoctorController.detail()
     *
     * @param doctorId
     * @param patientId
     * @param request
     *
     * @return
     *
     * @Author xuchong
     * @Date 2016年8月16日
     * @since 1.0.0
     */
    @ResponseBody
    @RequestMapping("imDoctorDetail")
    @ApiOperation(value = "", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String imDoctorDetail(Long doctorId, Long patientId, HttpServletRequest request) {


        try {
            DoctorVO doctorVo;
            // 参数校验
            if (doctorId == null || doctorId < 0) {
                LOGGER.error("patient doctor detail ERROR ; illegal param : doctorId {},patientId {},", doctorId, patientId);
                throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
            }
            Integer clientType = request.getHeader(HeaderConstant.HEADER_ORIGIN) != null
                    ? Integer.parseInt(request.getHeader(HeaderConstant.HEADER_ORIGIN))
                    : 2;
            doctorVo = this.patientDoctorService.getDoctorDetailFromIm(doctorId, patientId, clientType);

            LOGGER.info("patient doctor detail SUCCESS ; doctorId {},patientId {}", doctorId, patientId);
            return PublicService.returnValue(ExceptionCodes.SUCCESS, doctorVo);
        } catch (BusinessException e) {
            return PublicService.returnValue(e.getCode());
        } catch (Exception e) {
            LOGGER.error("patient doctor detail ERROR ; doctorId {},patientId {}", doctorId, patientId, e);
            return PublicService.returnValue(ExceptionCodes.FAILED);
        }
    }

    /**
     * @param patientId
     * @param doctorId
     *
     * @return
     *
     * @throws BusinessException
     * @Title: myDoctors
     * @author: chengqiang
     * @Description: 患者医生列表
     * @date: 2018年8月13日 下午1:34:01
     * @return: ResponseVO<List < DoctorVO>>
     */
    @ResponseBody
    @RequestMapping("myDoctors")
    @ApiOperation(value = "患者医生列表-不分页", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiImplicitParams({ @ApiImplicitParam(name = "patientId", value = "患者id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "doctorId", value = "医生id", dataType = "long", paramType = "query") })
    public ResponseVO<List<DoctorVO>> myDoctors(Long patientId, Long doctorId) throws BusinessException {

        LOGGER.info("患者医生列表 请求参数 patientId={} doctorId={} ", patientId, doctorId);
        // 参数校验
        if (patientId == null || patientId < 0) {
            LOGGER.error("患者医生列表 请求参数错误 patientId={} doctorId={}", patientId, doctorId);
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }
        List<DoctorVO> doctorList = this.patientDoctorService.getMyDoctorList(patientId, doctorId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, doctorList);
    }

    /**
     * @param patientId
     * @param doctorId
     *
     * @return
     *
     * @Title: saveCheckedDoctor
     * @author: chengqiang
     * @Description: 记录处方需求清单患者选中的医生
     * @date: 2018年8月13日 下午1:34:19
     * @return: ResponseVO<Void>
     */
    @ResponseBody
    @RequestMapping("checkedDoctor")
    @ApiOperation(value = "记录处方需求清单患者选中的医生", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiImplicitParams({ @ApiImplicitParam(name = "patientId", value = "患者id", required = true, dataType = "long", paramType = "query"),
            @ApiImplicitParam(name = "doctorId", value = "医生id", required = true, dataType = "long", paramType = "query") })
    public ResponseVO<Void> saveCheckedDoctor(Long patientId, Long doctorId) {


        LOGGER.info("记录患者选中的医生 请求参数 patientId={} doctorId={} ", patientId, doctorId);
        try {
            // 参数校验
            if (patientId == null || patientId < 0 || doctorId == null || doctorId < 0) {
                LOGGER.error("记录患者选中的医生 请求参数错误 patientId={} doctorId={}", patientId, doctorId);
                throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
            }
            this.patientDoctorService.saveCheckedDoctor(patientId, doctorId);
        } catch (PatientBusinessException e) {
            return PublicService.returnResponseVO(e.getCode());
        }

        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS);
    }

    /**
     * 校验患者上级医生和私人医生
     * PatientDoctorController.checkRecomAndPersonalDoctor()
     *
     * @param patientId
     *
     * @return
     *
     * @throws PatientBusinessException
     * @Date 2018年9月12日
     * @since 2.24
     */
    @RequestMapping("check")
    @ResponseBody
    @ApiOperation(value = "校验患者上级医生和私人医生", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiImplicitParams({ @ApiImplicitParam(name = "patientId", value = "患者id", required = true, dataType = "long", paramType = "query") })
    public ResponseVO<DoctorCheckVO> checkRecomAndPersonalDoctor(Long patientId) throws PatientBusinessException {


        LOGGER.info("校验患者上级医生和私人医生 请求参数 patientId={} ", patientId);
        DoctorCheckVO vo = this.patientDoctorService.getRecomAndPersonalDoctorInfo(patientId);
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, vo);
    }


    /**
     * 我的医生
     * 根据类型捞取医生列表（私人医生或关注医生）
     *
     * @param patientId   患者id
     * @param pageParamVO 分页参数
     *
     * @return
     *
     * @throws Exception String <返回值描述>
     * @History 2015年6月22日 下午1:28:17 by Amber
     */
    @RequestMapping(value = "my", method = RequestMethod.POST)
    @ApiOperation(value = "我的医生列表", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseVO<PageVO<DoctorVO>> myDoctor(Long patientId, PageParamVO pageParamVO) throws BusinessException {

        LOGGER.info("我的医生列表 请求参数 patientId={},pageParamVO={}", patientId, pageParamVO);
        // 参数校验
        if (patientId == null || patientId < 0) {
            LOGGER.error("我的医生列表 请求参数错误 patientId={} pageParamVO={}", patientId, pageParamVO);
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }
        PageVO<DoctorVO> page = this.patientDoctorService.getMyDoctors(patientId, pageParamVO.getPage(), pageParamVO.getNum());
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, page);
    }

    /**
     * 医生详细信息
     *
     * @param doctorId 医生id
     *
     * @return String <返回值描述>
     *
     * @throws Exception 参数不对、医生不存在
     * @History 2015年6月22日 下午7:31:45 by Amber
     */
    @PostMapping("detail")
    @ApiOperation(value = "医生详情", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public Object detail(Long doctorId, Long patientId) throws Exception {


        LOGGER.info("医生详细信息 请求参数：doctorId={}, patientId={}", doctorId, patientId);

        // 参数校验
        if (doctorId == null || doctorId < 0) {
            LOGGER.error(" patient doctor detail ERROR ; illegal param : doctorId {},patientId {},", doctorId, patientId);
            throw new PatientBusinessException(ExceptionCodes.PARAM_ERROR);
        }
        DoctorVO doctorVo = this.patientDoctorService.getDoctorDetail(doctorId, patientId);

        return PublicService.returnValue(ExceptionCodes.SUCCESS, doctorVo);
    }

    @ResponseBody
    @GetMapping("assistant/authorize/info")
    @ApiOperation(value = "患者进入健康管家获取医助信息", httpMethod = "GET", produces = MediaType.APPLICATION_JSON_VALUE)
    public String assistantAuthorizeInfo(Long doctorId,Long patientId) throws PatientBusinessException {
        LOGGER.info("患者进入健康管家获取医助信息 请求参数：doctorId={},patientId={}",doctorId,patientId);
        return PublicService.returnValue(ExceptionCodes.SUCCESS,patientDoctorService.assistantAuthorizeInfo(doctorId,patientId));
    }
    
    @ResponseBody
    @PostMapping("assistant/authorize")
    @ApiOperation(value = "患者授权医助", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public String assistantAuthorize(@RequestBody PatientAssistantVO patientAssistantVO) throws PatientBusinessException {
        LOGGER.info("患者授权医助 请求参数：doctorId={}, patientId={}, isAuthorize={}", patientAssistantVO.getDoctorId(), patientAssistantVO.getPatientId(),patientAssistantVO.getIsAuthorize());
        patientDoctorService.updatePatientAssistantStatus(patientAssistantVO);
        return PublicService.returnValue(ExceptionCodes.SUCCESS);
    }

    @ResponseBody
    @GetMapping("getDoctorById")
    @ApiOperation(value = "根据id获取医生信息", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseVO<DoctorVO> getDoctorVo(@RequestParam Long doctorId){
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS,patientDoctorService.getDoctorByDoctorId(doctorId));
    }

    @ResponseBody
    @GetMapping("getDoctorAuthorizeStatusById")
    @ApiOperation(value = "根据id获取医生授权医助信息", httpMethod = "GET", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseVO<Integer> getDoctorAuthorizeStatusById(@RequestParam Long doctorId){
        return PublicService.returnResponseVO(ExceptionCodes.SUCCESS, patientDoctorService.getDoctorAuthorizeStatusById(doctorId));
    }


    @PostMapping("/recommendDoctor/list")
    @ApiOperation(value = "推荐医生列表", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public CommonResponse<RecommendDoctorVO> getRecommendDoctorList(@RequestBody QueryDoctorParam param) {
        return CommonResponse.success(patientDoctorService.getRecommendDoctorList(param));
    }

    @PostMapping("/menopause/doctor/page")
    @ApiOperation(value = "项目推荐医生", httpMethod = "POST", produces = MediaType.APPLICATION_JSON_VALUE)
    public Result<RecommendDoctorResponse> getMenopauseDoctorList(@RequestBody QueryDoctorRequest param) {
        return Result.success(patientDoctorService.getScaleResultDoctorList(param));
    }

}
