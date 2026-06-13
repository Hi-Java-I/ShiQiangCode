package com.naiterui.ehp.bs.doctor.service.impl;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Pair;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import cn.strong.form.model.response.form.FormResponse;
import cn.strong.storage.client.StorageClient;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.GroupMemberContant;
import com.drstrong.health.common.enums.*;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.request.DoctorTeamRequest;
import com.drstrong.health.common.response.cure.CureConsultResponse;
import com.drstrong.health.common.response.doctor.DoctorTeamDetailResponse;
import com.drstrong.health.common.response.doctor.DoctorTeamMemberResponse;
import com.drstrong.health.common.utils.AssertUtils;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.team.*;
import com.drstrong.health.imapi.api.ImDoctorGroupApi;
import com.drstrong.health.imapi.api.ImServiceApi;
import com.drstrong.health.imapi.domain.dto.*;
import com.drstrong.health.imapi.domain.vo.AgreeGroupMemberJoinVO;
import com.drstrong.health.imapi.domain.vo.GroupNoticeVO;
import com.drstrong.health.imapi.domain.vo.GroupVO;
import com.drstrong.health.imapi.domain.vo.JoinGroupApplyRecordVO;
import com.drstrong.health.product.model.dto.medicine.ProductDetailInfoDTO;
import com.drstrong.health.product.model.response.result.ResultVO;
import com.drstrong.health.product.remote.api.product.ProductBussinessRemoteApi;
import com.drstrong.health.product.remote.api.product.SkuBusinessRemoteApi;
import com.drstrong.health.user.dto.response.activity.ActivityRecordResponse;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.naiterui.ehp.bp.constants.PaQrCodeEnum;
import com.naiterui.ehp.bp.domain.*;
import com.naiterui.ehp.bp.domain.record.DrRecordRelation;
import com.naiterui.ehp.bp.support.exception.BusinessException;
import com.naiterui.ehp.bp.utils.beans.BeanUtil;
import com.naiterui.ehp.bp.utils.biz.TitleUtil;
import com.naiterui.ehp.bp.utils.date.DateUtil;
import com.naiterui.ehp.bp.utils.lang.ConfigUtil;
import com.naiterui.ehp.bp.utils.lang.ImageUtil;
import com.naiterui.ehp.bs.doctor.config.JoinTeamConfig;
import com.naiterui.ehp.bs.doctor.constants.DoctorConstants;
import com.naiterui.ehp.bs.doctor.constants.FileUrlRoleConstants;
import com.naiterui.ehp.bs.doctor.dao.*;
import com.naiterui.ehp.bs.doctor.domain.BsUserDoctor;
import com.naiterui.ehp.bs.doctor.domain.BsUserInfo;
import com.naiterui.ehp.bs.doctor.domain.PatientCaseInfo;
import com.naiterui.ehp.bs.doctor.dto.*;
import com.naiterui.ehp.bs.doctor.enums.DoctorTeamResultEnum;
import com.naiterui.ehp.bs.doctor.exception.ExceptionCodes;
import com.naiterui.ehp.bs.doctor.fegin.PatientFeignClient;
import com.naiterui.ehp.bs.doctor.fegin.RecomFeginClient;
import com.naiterui.ehp.bs.doctor.fegin.plus.ActivityProjectScaleRecordFeignPlus;
import com.naiterui.ehp.bs.doctor.fegin.plus.CureFeignPlus;
import com.naiterui.ehp.bs.doctor.fegin.plus.CustomFormFeignPlus;
import com.naiterui.ehp.bs.doctor.fegin.plus.RecomFeignPlus;
import com.naiterui.ehp.bs.doctor.handler.AffiliationChangeLogHandler;
import com.naiterui.ehp.bs.doctor.mapper.*;
import com.naiterui.ehp.bs.doctor.remote.pro.ImGroupApiPlus;
import com.naiterui.ehp.bs.doctor.reponse.bigData.CumulativeDataResponse;
import com.naiterui.ehp.bs.doctor.reponse.bigData.DoctorTeamDataResponse;
import com.naiterui.ehp.bs.doctor.reponse.bigData.DrugDoctorList;
import com.naiterui.ehp.bs.doctor.request.DoctorInTeamTimeListRequest;
import com.naiterui.ehp.bs.doctor.service.DataAnalyseNewService;
import com.naiterui.ehp.bs.doctor.service.IDrTeamMemberService;
import com.naiterui.ehp.bs.doctor.service.IDrTeamService;
import com.naiterui.ehp.bs.doctor.service.PatientCaseInfoService;
import com.naiterui.ehp.bs.doctor.service.cache.DrTeamSpreadCodeCacheManager;
import com.naiterui.ehp.bs.doctor.utils.FileNameUtils;
import com.naiterui.ehp.bs.doctor.utils.ImageUrlUtil;
import com.naiterui.ehp.bs.doctor.utils.PinYinUtil;
import com.naiterui.ehp.bs.doctor.utils.TimeDimensionUtil;
import com.naiterui.ehp.bs.doctor.utils.collectors.CollectorsUtil;
import com.naiterui.ehp.bs.doctor.utils.message.Constants;
import com.naiterui.ehp.bs.doctor.vo.*;
import com.naiterui.ehp.bs.doctor.vo.team.DoctorTeamMemberV3VO;
import com.naiterui.ehp.bs.doctor.vo.team.MyJoinedTeamVO;
import com.naiterui.ehp.bs.doctor.vo.team.MyRelatedTeamVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * 医生团队
 *
 * @author lyc
 * @date 2021-08-23 14:35:48
 */
@Service
@Slf4j
public class DrTeamServiceImpl extends ServiceImpl<DrTeamMapper, DrTeam> implements IDrTeamService {

    @Resource
    private IDrTeamDao drTeamDao;

    @Resource
    private DoctorMapper doctorMapper;

    @Resource
    private DrTeamMapper drTeamMapper;

    @Resource
    private DrTeamMemberMapper drTeamMemberMapper;

    @Resource
    private IDepartmentDao departmentDao;

    @Resource
    private IHospitalDao hospitalDao;

    @Resource
    private ImDoctorGroupApi imDoctorGroupApi;

    @Resource
    private IBsUserInfoDao bsUserInfoDao;

    @Resource
    private DataAnalyMapper dataAnalyMapper;

    @Resource
    private DataAnalyseNewService dataAnalyseNewService;

    @Resource
    private BsUserDoctorMapper bsUserDoctorMapper;

    @Resource
    private IDrTeamMemberService drTeamMemberService;

    @Resource
    private IDoctorRecordRelationDao doctorRecordRelationDao;


    @Resource
    private DrTeamImpl drTeamImpl;

    @Autowired
    IDrTeamService iDrTeamService;

    @Autowired
    private StorageClient storageClient;

    @Autowired
    private AffiliationChangeLogHandler affiliationChangeLogHandler;

    @Resource
    SkuBusinessRemoteApi skuBusinessRemoteApi;

    @Resource
    private DrTeamSpreadCodeCacheManager drTeamSpreadCodeCacheManager;

    @Autowired
    private PatientFeignClient patientFeignClient;

    @Autowired
    private RecomFeginClient recomFeginClient;

    @Resource
    private RecomFeignPlus recomFeignPlus;

    @Autowired
    private ImGroupApiPlus imGroupApiPlus;

    @Autowired
    private CureFeignPlus cureFeignPlus;

    @Autowired
    private PatientMapper patientMapper;

    @Resource
    private CustomFormFeignPlus customFormFeignPlus;

    @Resource
    private ActivityProjectScaleRecordFeignPlus activityProjectScaleRecordFeignPlus;

    @Resource
    private PatientCaseInfoService patientCaseInfoService;

    @Value("${custom.form.readPretty.url:https://letao.cnstrong.cn/survey-center-mobile/#/questionnaire?surveyId=%d&resultId=%d&mode=readPretty}")
    private String scaleDetailUrl;

    @Value("${strong.storage.upload.oldServer}")
    private boolean upload2OldServer;

    @Value("${strong.storage.config.domain}")
    private String qiniuDomain;

    @Value("${doctor.team.limit:5}")
    private Integer doctorTeamLimit;

    @Value("${doctor.drug.limit:5}")
    private Integer doctorDrugLimit;

    @Value("${doctor.team.memberLimit:50}")
    private Integer teamMemberLimit;

    @Value("${erp.page.size}")
    private Integer pagingErp;

    @Value("${xdf.img.url:http://file.drstrong.cn/images/static/medicine/xdf-default.jpg}")
    private String xdfImgUrl;

    /**
     * 医生团队 查看患者管理最小权限 角色：如团员 只能查看自己绑定的患者
     */
    @Value("#{'${doctorTeam.permissions.min:1}'.split(',')}")
    private List<Integer> groupRolePermissionMin;

    @Resource
    JoinTeamConfig joinTeamConfig;

    private static final Logger LOGGER = LoggerFactory.getLogger(DrTeamServiceImpl.class);


    /**
     * 医生团队新增
     *
     * @param drTeamDTO
     * @param doctorId
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String addOrUpdate(DrTeamDTO drTeamDTO, Long doctorId) throws BusinessException {
        //获取医生名称
        Doctor doctor = doctorMapper.selectById(doctorId);
//        Doctor doctor = doctorDao.get(doctorId);
        //创建群聊
        String groupId = "";

        DrTeam drTeam = new DrTeam();
        //有id修改，没id新增
        if (null == drTeamDTO.getId()) {
            //是否创建过团队
            QueryWrapper<DrTeam> drTeamLeaderQuery = new QueryWrapper<>();
            drTeamLeaderQuery.eq("team_leader_id", doctorId);
            drTeamLeaderQuery.eq("is_deleted", false);
            drTeamLeaderQuery.eq("dismiss_flag", false);
            drTeamLeaderQuery.ne("group_id", "");
            List<DrTeam> drTeams = drTeamMapper.selectList(drTeamLeaderQuery);
            if (!CollectionUtils.isEmpty(drTeams)) {
                throw new BusinessException(ExceptionCodes.CREATED_TEAM);
            }
            //判断是否创建团队成功但是创建群聊失败，有的话避免重复创群
            QueryWrapper<DrTeam> teamLeaderQuery = new QueryWrapper<>();
            teamLeaderQuery.eq("team_leader_id", doctorId);
            teamLeaderQuery.eq("is_deleted", false);
            teamLeaderQuery.eq("group_id", "");
            List<DrTeam> drTeamList = drTeamMapper.selectList(drTeamLeaderQuery);
            if (!CollectionUtils.isEmpty(drTeamList)) {
                drTeam = drTeamList.get(0);
            }
            {
                BeanUtil.copyProperties(drTeamDTO, drTeam);
                //设置团长id和名称
                drTeam.setDismissFlag(false);
                drTeam.setDeleteFlag(false);
                drTeam.setUcTeamLeaderId(doctor.getUcUserId());
                drTeam.setGroupId(groupId);
                drTeam.setTeamLeaderId(doctorId);
                drTeam.setTeamLeaderName(doctor.getName());
                drTeam.setMemberCount(0);
                drTeam.setIsDeleted(false);
                drTeam.setChangedAt(new Date());
                drTeam.setCreatedAt(new Date());
                drTeam.setChangedBy(doctor.getId().toString());
                drTeam.setCreatedBy(doctor.getId().toString());
                if (StringUtils.isBlank(drTeamDTO.getHeadImage())) {
                    drTeam.setHeadImage("");
                }
                if (StringUtils.isBlank(drTeamDTO.getTeamNotice())) {
                    drTeam.setTeamNotice("");
                }
            }
            //创建医生团队群聊
            Long teamId = drTeamDao.save(drTeam);
            GroupOwnerDTO groupOwnerDTO = new GroupOwnerDTO();
            groupOwnerDTO.setOldUserId(doctorId);
            groupOwnerDTO.setUcUserId(doctor.getUcUserId());
            groupOwnerDTO.setUsername(doctor.getName());
            groupOwnerDTO.setUserType(1);
            groupOwnerDTO.setHeadUrl(ConfigUtil.getString("img.file.url") + doctor.getHeadUrl());
            groupOwnerDTO.setTeamId(teamId);
            groupOwnerDTO.setTeamName(drTeam.getTeamName());
            log.info("医生开始创建群聊:{}", JSON.toJSONString(groupOwnerDTO));
            //调用im服务创建群聊
            CommonResponse<GroupVO> group = imDoctorGroupApi.createGroup(groupOwnerDTO);
            log.info("医生开始创建群聊返回参数:{}", groupOwnerDTO);
            if (group.isSuccess()) {
                groupId = group.getData().getGroupId();
                if (StringUtils.isBlank(groupId)) {
                    throw new BusinessException(ExceptionCodes.CREATED_GROUP_FAIlD);
                }
            } else {
                throw new BusinessException(ExceptionCodes.CREATED_GROUP_FAIlD);
            }
            //业务要求先创团队 再更新群聊id
            DrTeam team = new DrTeam();
            team.setId(teamId);
            team.setGroupId(groupId);
            drTeamMapper.updateById(team);
            return groupId;
        } else {
            drTeam.setId(drTeamDTO.getId());
            //hibernate必须先查出来再更新
            DrTeam drTeamNew = drTeamDao.get(drTeamDTO.getId());
            //更换头像
            if (StringUtils.isNotBlank(drTeamDTO.getHeadImage())) {
                drTeamNew.setHeadImage(drTeamDTO.getHeadImage());
            }
            //发布公告
            if (null != drTeamDTO.getTeamNotice()) {

                //校验权限,仅管理员或团长可发布公告

                // 获取所有管理员
                List<DrTeamMember> teamManagers = getTeamManagers(drTeamDTO.getId());
//                DrTeamMember teamManager = getTeamManager(drTeamDTO.getId());
                Long userId = UserUtil.getUserId();

                // 是否是团长
                boolean isLeader = Objects.equals(userId, drTeamNew.getUcTeamLeaderId());

                // 是否是管理员（多个）
                boolean isManager = teamManagers.stream().anyMatch(manager -> Objects.equals(userId, manager.getUcMemberId()));

                // 非团长，非管理员
                if (!isLeader && !isManager) {
                    throw new BusinessException(Integer.valueOf(DoctorTeamResultEnum.NO_PERMISSION.getCode()), DoctorTeamResultEnum.NO_PERMISSION.getMessage());
                }
                drTeamNew.setTeamNotice(drTeamDTO.getTeamNotice());
            }

            //修改团队名称
            if (Objects.nonNull(drTeamDTO.getTeamName())){
                drTeamNew.setTeamName(drTeamDTO.getTeamName());
                //调用IM同步群名
                CommonResponse<Void> response = imDoctorGroupApi.updateGroupName(drTeamDTO.getTeamName(), drTeamNew.getGroupId());
                if (!response.isSuccess()){
                    log.error("修改团队名称失败～ teamId:{}, message：{}", drTeamDTO.getId(), response);
                    throw new BusinessException(ExceptionCodes.FAILED, "同步IM团队名称失败！请稍后重试～");
                }
            }
            drTeamNew.setChangedAt(new Date());
            drTeamNew.setChangedBy(doctor.getId().toString());
            drTeamDao.update(drTeamNew);
            return drTeamNew.getGroupId();
        }


    }



    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result addOrUpdateV3(DrTeamDTO drTeamDTO, Long doctorId, Integer doctorTeamType) {
        if (doctorTeamType == null) {
            doctorTeamType = DrTeam.TEAM_TYPE_NORMAL;
        }
        Long userId = UserUtil.getUserId();
        //获取医生名称
        Doctor doctor = doctorMapper.selectById(doctorId);
//        Doctor doctor = doctorDao.get(doctorId);
        //创建群聊
        String groupId = "";

        DrTeam drTeam = new DrTeam();
        //有id修改，没id新增
        if (null == drTeamDTO.getId()) {
            drTeam.setTeamType(doctorTeamType);
            // 20250109 医生团队功能需要取消，根据配置来决定
            if (Objects.equals(doctorTeamType, DrTeam.TEAM_TYPE_NORMAL) && !joinTeamConfig.allowAddTeam()) {
                throw new BusinessException(ExceptionCodes.NOT_SUPPORTED, "暂不支持创建团队");
            }
            if (Objects.equals(doctorTeamType, DrTeam.TEAM_TYPE_PROJECT) && joinTeamConfig.hasCreateTeamPermission(doctor.getUcUserId()) == 0) {
                throw new BusinessException(ExceptionCodes.NOT_SUPPORTED, "暂无创建团队权限");
            }

            //是否创建过团队
            QueryWrapper<DrTeam> drTeamLeaderQuery = new QueryWrapper<>();
            drTeamLeaderQuery.eq("team_leader_id", doctorId);
            drTeamLeaderQuery.eq("is_deleted", false);
            drTeamLeaderQuery.eq("dismiss_flag", false);
            drTeamLeaderQuery.ne("group_id", "");
            List<DrTeam> drTeams = drTeamMapper.selectList(drTeamLeaderQuery);
            if (!CollectionUtils.isEmpty(drTeams)) {
                throw new BusinessException(ExceptionCodes.CREATED_TEAM);
            }
            //判断是否创建团队成功但是创建群聊失败，有的话避免重复创群
            QueryWrapper<DrTeam> teamLeaderQuery = new QueryWrapper<>();
            teamLeaderQuery.eq("team_leader_id", doctorId);
            teamLeaderQuery.eq("is_deleted", false);
            teamLeaderQuery.eq("group_id", "");
            List<DrTeam> drTeamList = drTeamMapper.selectList(drTeamLeaderQuery);
            if (!CollectionUtils.isEmpty(drTeamList)) {
                drTeam = drTeamList.get(0);
            }
            {
                BeanUtil.copyProperties(drTeamDTO, drTeam);
                //设置团长id和名称
                drTeam.setDismissFlag(false);
                drTeam.setDeleteFlag(false);
                drTeam.setUcTeamLeaderId(doctor.getUcUserId());
                drTeam.setGroupId(groupId);
                drTeam.setTeamLeaderId(doctorId);
                drTeam.setTeamLeaderName(doctor.getName());
                drTeam.setMemberCount(0);
                drTeam.setIsDeleted(false);
                drTeam.setChangedAt(new Date());
                drTeam.setCreatedAt(new Date());
                drTeam.setChangedBy(doctor.getId().toString());
                drTeam.setCreatedBy(doctor.getId().toString());
                if (StringUtils.isBlank(drTeamDTO.getHeadImage())) {
                    drTeam.setHeadImage("");
                }
                if (StringUtils.isBlank(drTeamDTO.getTeamNotice())) {
                    drTeam.setTeamNotice("");
                }
            }
            //创建医生团队群聊
            Long teamId = drTeamDao.save(drTeam);
            GroupOwnerDTO groupOwnerDTO = new GroupOwnerDTO();
            groupOwnerDTO.setOldUserId(doctorId);
            groupOwnerDTO.setUcUserId(doctor.getUcUserId());
            groupOwnerDTO.setUsername(doctor.getName());
            groupOwnerDTO.setUserType(1);
            groupOwnerDTO.setHeadUrl(ConfigUtil.getString("img.file.url") + doctor.getHeadUrl());
            groupOwnerDTO.setTeamId(teamId);
            groupOwnerDTO.setTeamName(drTeam.getTeamName());
            log.info("医生开始创建群聊:{}", JSON.toJSONString(groupOwnerDTO));
            //调用im服务创建群聊
            CommonResponse<GroupVO> group = imDoctorGroupApi.createGroup(groupOwnerDTO);
            log.info("医生开始创建群聊返回参数:{}", groupOwnerDTO);
            if (group.isSuccess()) {
                groupId = group.getData().getGroupId();
                if (StringUtils.isBlank(groupId)) {
                    throw new BusinessException(ExceptionCodes.CREATED_GROUP_FAIlD);
                }
            } else {
                throw new BusinessException(ExceptionCodes.CREATED_GROUP_FAIlD);
            }
            //业务要求先创团队 再更新群聊id
            DrTeam team = new DrTeam();
            team.setId(teamId);
            team.setGroupId(groupId);
            drTeamMapper.updateById(team);

            // 创建团队时 入团
            affiliationChangeLogHandler.doHandleRecordDoctorTeamChange(Arrays.asList(doctor.getUcUserId()), null, teamId, userId, DoctorConstants.ADD_DOCTOR_TEAM_MEMBER);

            return Result.success().data(groupId);
        } else {
            drTeam.setId(drTeamDTO.getId());
            //hibernate必须先查出来再更新
            DrTeam drTeamNew = drTeamDao.get(drTeamDTO.getId());
            //更换头像
            if (StringUtils.isNotBlank(drTeamDTO.getHeadImage())) {
                drTeamNew.setHeadImage(drTeamDTO.getHeadImage());
            }
            //发布公告
            if (null != drTeamDTO.getTeamNotice()) {

                //校验权限,仅管理员或团长可发布公告

                //获取管理员
                Result<DrTeamMember> checkPermission = checkPermission(drTeamNew);
                if (!checkPermission.isSuccess()){
                    //非团长、非管理员
                    return checkPermission;
                }
                drTeamNew.setTeamNotice(drTeamDTO.getTeamNotice());
            }

            //修改团队名称
            if (Objects.nonNull(drTeamDTO.getTeamName()) && !Objects.equals(drTeamDTO.getTeamName(), drTeamNew.getTeamName())){

                //权限校验
                if (!Objects.equals(userId, drTeamNew.getUcTeamLeaderId())){
                    return Result.failed(DoctorTeamResultEnum.NO_PERMISSION, 1, Arrays.asList(Result.POPUP_I_GET_IT));
                }
                drTeamNew.setTeamName(drTeamDTO.getTeamName());
                //调用IM同步群名
                CommonResponse<Void> response = imDoctorGroupApi.updateGroupName(drTeamDTO.getTeamName(), drTeamNew.getGroupId());
                if (!response.isSuccess()){
                    log.error("修改团队名称失败～ teamId:{}, message：{}", drTeamDTO.getId(), response);
                    throw new BusinessException(ExceptionCodes.FAILED, "同步IM团队名称失败！请稍后重试～");
                }
            }
            // BD不能修改简介
            if (!AccountTypeEnum.isAssistant(UserUtil.getRole())) {
                drTeamNew.setTeamIntroduction(drTeamDTO.getTeamIntroduction());
            }
            drTeamNew.setChangedAt(new Date());
            drTeamNew.setChangedBy(doctor.getId().toString());
            drTeamDao.update(drTeamNew);
            return Result.success().data(drTeamNew.getGroupId());
        }



    }

    @Override
    public Result addOrUpdateDoctorTeam(DrTeamDTO drTeamDTO, Long doctorId) {
        return addOrUpdateV3(drTeamDTO, doctorId, DrTeam.TEAM_TYPE_PROJECT);
    }


    @Override
    public Result<List<MyRelatedTeamVO>> myRelatedTeam(boolean sharePermission) {
        Long userId = UserUtil.getUserId();
        List<MyRelatedTeamVO> teamVOS = new ArrayList<>();

        if (sharePermission) {
            // 获取团长和上级专家
            List<MyRelatedTeamVO> leaderAndInstructor = getLeaderAndInstructor(userId);
            return Result.success(leaderAndInstructor);
        }

        // 获取我创建的团队
        MyRelatedTeamVO myCreatedTeam = getMyCreatedTeam(userId);
        if (myCreatedTeam != null) {
            teamVOS.add(myCreatedTeam);
        }

        // 获取我加入的团队
        List<MyRelatedTeamVO> myJoinedTeams = getMyJoinedTeam(userId);
        if (!CollectionUtils.isEmpty(myJoinedTeams)) {
            teamVOS.addAll(myJoinedTeams);
        }
        return Result.success(teamVOS);
    }

    @Override
    public PageResult<MyJoinedTeamVO> myJoinedTeam(Integer current, Integer size) {
        // 获取当前用户ID
        Long ucUserId = UserUtil.getUserId();
        LOGGER.info("【查询我加入的团队】开始处理请求，当前用户ID: {}, 页码: {}, 每页大小: {}",
                ucUserId, current, size);

        // 创建分页对象
        Page<DrTeam> page = new Page<>(current, size);
        LOGGER.debug("创建分页对象完成，page: {}", page);

        // 查询数据库获取分页数据
        LOGGER.info("开始查询数据库获取用户加入的团队列表...");
        IPage<DrTeam> drTeamPage = drTeamMapper.getJoinedTeamPage(page, ucUserId);
        LOGGER.info("数据库查询完成，共查询到{}条记录，当前页记录数: {}",
                drTeamPage.getTotal(), drTeamPage.getRecords().size());

        // 过滤掉自己创建的团队
        LOGGER.debug("开始过滤掉用户自己创建的团队...");
        List<DrTeam> filteredTeams = drTeamPage.getRecords().stream()
                .filter(team -> {
                    boolean isOwnTeam = Objects.equals(team.getUcTeamLeaderId(), ucUserId);
                    if (isOwnTeam) {
                        LOGGER.debug("过滤掉用户自己创建的团队，团队ID: {}", team.getId());
                    }
                    return !isOwnTeam;
                })
                .collect(Collectors.toList());
        LOGGER.info("团队过滤完成，过滤后剩余{}条记录", filteredTeams.size());

        // 转换为VO对象
        LOGGER.debug("开始转换为VO对象...");
        List<MyJoinedTeamVO> voList = filteredTeams.stream()
                .map(this::buildMyJoinedTeamVO)
                .collect(Collectors.toList());
        LOGGER.debug("VO转换完成，共转换{}个VO对象", voList.size());

        // 构建返回结果
        PageResult<MyJoinedTeamVO> result = new PageResult<>(
                voList,
                (int) drTeamPage.getTotal(),
                (int) drTeamPage.getSize(),
                (int) drTeamPage.getCurrent()
        );

        return result;
    }

    private List<MyRelatedTeamVO> getLeaderAndInstructor(Long userId) {
        List<DrTeam> drTeams = drTeamMapper.getByUcDoctorIdAndMemberType(userId, Arrays.asList(DoctorTeamRoleEnum.MANAGER.getCode(), DoctorTeamRoleEnum.MEMBER.getCode()));
        Map<Long, DrTeam> teamMap = drTeams.stream().collect(Collectors.toMap(DrTeam::getId, Function.identity()));

        List<MyRelatedTeamVO> collect = drTeams.stream().map(team -> buildMyRelatedTeamVO(team, MyRelatedTeamVO.TYPE_OF_JOINED)).collect(Collectors.toList());
        List<Long> doctorIds = collect.stream().map(MyRelatedTeamVO::getTeamLeaderId).collect(Collectors.toList());
        if (CollUtil.isEmpty(doctorIds)) {
            return new ArrayList<>();
        }
        List<Doctor> doctors = doctorMapper.selectByIds(doctorIds);
        Map<Long, String> doctorMap = doctors.stream().collect(Collectors.toMap(Doctor::getId, Doctor::getName));
        collect.forEach(i -> {
            i.setTeamLeaderName(doctorMap.get(i.getTeamLeaderId()));
            i.setTeamRole(DoctorTeamRoleEnum.LEADER.getCode());
        });

        List<Long> teamIds = drTeams.stream().map(BaseEntity::getId).collect(Collectors.toList());
        List<DrTeamMember> drTeamMembers = drTeamMemberMapper.selectByTeamIdsAndTeamRoles(teamIds, Collections.singletonList(DoctorTeamRoleEnum.INSTRUCTOR.getCode()));
        if (CollUtil.isEmpty(drTeamMembers)) {
            return collect;
        }
        List<Long> instructorIds = drTeamMembers.stream().map(DrTeamMember::getMemberId).collect(Collectors.toList());
        List<Doctor> instructorDoctors = doctorMapper.selectByIds(instructorIds);
        Map<Long, String> instructorDoctorMap = instructorDoctors.stream().collect(Collectors.toMap(Doctor::getId, Doctor::getName));
        drTeamMembers.forEach(i -> {
            DrTeam drTeam = teamMap.get(i.getTeamId());
            if (drTeam == null || StringUtils.isBlank(instructorDoctorMap.get(i.getMemberId()))) {
                return;
            }
            MyRelatedTeamVO myRelatedTeamVO = new MyRelatedTeamVO();
            myRelatedTeamVO.setTeamId(i.getTeamId());
            myRelatedTeamVO.setGroupId(drTeam.getGroupId());
            myRelatedTeamVO.setTeamName(drTeam.getTeamName());
            myRelatedTeamVO.setTeamType(MyRelatedTeamVO.TYPE_OF_JOINED);
            myRelatedTeamVO.setTeamLeaderUcId(i.getUcMemberId());
            myRelatedTeamVO.setTeamLeaderId(i.getMemberId());
            myRelatedTeamVO.setTeamRole(DoctorTeamRoleEnum.INSTRUCTOR.getCode());
            myRelatedTeamVO.setTeamLeaderName(instructorDoctorMap.get(i.getMemberId()));
            collect.add(myRelatedTeamVO);
        });
        return collect.stream().filter(i -> !userId.equals(i.getTeamLeaderUcId())).collect(Collectors.toList());
    }

    private List<MyRelatedTeamVO> getMyJoinedTeam(Long ucUserId) {
        List<DrTeam> drTeams = drTeamMapper.getJoinedTeam(ucUserId);
        return drTeams.stream()
                .map(team -> buildMyRelatedTeamVO(team, MyRelatedTeamVO.TYPE_OF_JOINED))
                .collect(Collectors.toList());
    }

    private MyRelatedTeamVO getMyCreatedTeam(Long ucOwnerId){
        QueryWrapper<DrTeam> drTeamQuery = new QueryWrapper<>();
        drTeamQuery.eq("uc_team_leader_id", ucOwnerId);
        drTeamQuery.eq("dismiss_flag", false);
        drTeamQuery.eq("delete_flag", false);
        DrTeam drTeam = drTeamMapper.selectOne(drTeamQuery);
        if (drTeam == null) {
            return null;
        }
        return buildMyRelatedTeamVO(drTeam, MyRelatedTeamVO.TYPE_OF_CREATED);
    }

    private MyRelatedTeamVO buildMyRelatedTeamVO(DrTeam drTeam, Integer type){
        MyRelatedTeamVO myRelatedTeamVO = new MyRelatedTeamVO();
        myRelatedTeamVO.setGroupId(drTeam.getGroupId());
        myRelatedTeamVO.setTeamId(drTeam.getId());
        myRelatedTeamVO.setTeamName(drTeam.getTeamName());
        myRelatedTeamVO.setTeamType(type);
        myRelatedTeamVO.setTeamLeaderUcId(drTeam.getUcTeamLeaderId());
        myRelatedTeamVO.setTeamLeaderId(drTeam.getTeamLeaderId());
        return myRelatedTeamVO;
    }

    private MyJoinedTeamVO buildMyJoinedTeamVO(DrTeam drTeam) {
        MyJoinedTeamVO vo = new MyJoinedTeamVO();
        vo.setTeamId(drTeam.getId());
        vo.setTeamName(drTeam.getTeamName());
        vo.setHeadImage(drTeam.getHeadImage());
        vo.setMemberCount(drTeam.getMemberCount());
        vo.setGroupId(drTeam.getGroupId());
        vo.setTeamType(drTeam.getTeamType());
        return vo;
    }
    /**
     * 医生团队头像上传
     *
     * @param doctorId
     * @param file
     * @return
     */
    @Override
    public String uploadFile(Long doctorId, MultipartFile file) throws BusinessException {
        String filePath = "";
        try {
            String fileName = "";
            if (upload2OldServer) {
                String params = doctorId + "";
                String endUrl = ImageUtil.getUri(ImageUtil.upload(Constants.TEAM_HEAD_TYPE, file, params), Constants.TEAM_HEAD_TYPE);
                // 如果开启同时上传旧文件服务，则使用已经生成的文件名，保持二者的路径是一致的。
                fileName = FileNameUtils.getFileNameFormUrlStr(endUrl);
            }else {
                // 关闭上传旧文件服务，重新生成文件名
                fileName = FileNameUtils.generateName(file);
            }
            filePath = String.format(FileUrlRoleConstants.DOCTOR_TEAM_HEAD_IMG, doctorId, fileName);
            LOGGER.info("teamHead: start upload to qiniu, uri:{}", filePath);
            storageClient.upload(filePath, file.getInputStream());
            LOGGER.info("teamHead: upload to qiniu success, uri:{}", filePath);
        } catch (Exception e) {
            LOGGER.error("teamHead图片上传错误,doctorId:{}", doctorId, e);
            throw new BusinessException(ExceptionCodes.FAILED, e);
        }
        //获取拼接后的域名
//        String fileUrl = ConfigUtil.getString("img.file.app.url");
        return qiniuDomain + "/" + filePath;
    }

    @Override
    public DrTeamVO teamDetail(Long doctorId, Integer type) {
        //获取团长相关数据
        QueryWrapper<DrTeam> drTeamQuery = new QueryWrapper<>();
        drTeamQuery.eq("team_leader_id", doctorId);
        drTeamQuery.eq("dismiss_flag", false);
        drTeamQuery.eq("delete_flag", false);
        DrTeam drTeam = drTeamMapper.selectOne(drTeamQuery);
        DrTeamVO drTeamVO = new DrTeamVO();
        if (null == drTeam) {
            return drTeamVO;
        }
        BeanUtils.copyProperties(drTeam, drTeamVO);
        //获取开团后患者数
        String month ="";
        if (type != null && type == 1) {
            month = DateUtil.getMonth();
        }
        if (type != null && type == 2) {
            month = DateUtil.getLastMonth();
        }

        //设置团队成员数目
        QueryWrapper<DrTeamMember> drTeamMemberQuery = new QueryWrapper<>();
        drTeamMemberQuery.eq("team_id", drTeam.getId());
        drTeamMemberQuery.eq("exit_flag", false);
        drTeamMemberQuery.eq("delete_flag", false);
        drTeamMemberQuery.eq("is_deleted", false);
        drTeamMemberQuery.eq("member_type", UserTypeEnum.DOCTOR.getLongValue());
        Integer integer = drTeamMemberMapper.selectCount(drTeamMemberQuery);
        drTeamVO.setMemberCount(integer);
        //患者数，处方数。已购处方数，咨询数
        drTeamVO.setPatientCount(0);
        drTeamVO.setConsultSessionCount(0);
        drTeamVO.setBuyRecommendCount(0);
        drTeamVO.setRecommendCount(0);
        drTeamVO.setSales(BigDecimal.ZERO);
        drTeamVO.setBuyRecommendedCount(0);

        DrTeamVO drTeamData = dataAnalyMapper.selectTeamData(drTeam.getId(), month, type);

        if (null != drTeamData) {
            drTeamVO.setPatientCount(drTeamData.getPatientCount());
            drTeamVO.setConsultSessionCount(drTeamData.getConsultSessionCount());
            drTeamVO.setBuyRecommendCount(drTeamData.getBuyRecommendCount());
            drTeamVO.setRecommendCount(drTeamData.getRecommendCount());
            drTeamVO.setSales(drTeamData.getSales());
            drTeamVO.setBuyRecommendedCount(drTeamData.getBuyRecommendedCount());
        }
        //医生头像 ，顺便返回
        Doctor doctor = doctorMapper.selectById(doctorId);
//        Doctor doctor = doctorDao.get(doctorId);
        drTeamVO.setDoctorHeadImage(ConfigUtil.getString("img.file.url") + doctor.getHeadUrl());
        //医生职称
        drTeamVO.setTitleName(TitleUtil.getTitle(doctor.getTitleId()));

        //团队数据
        DoctorTeamDataRequest doctorTeamDataRequest = new DoctorTeamDataRequest();
        doctorTeamDataRequest.setTeamId(drTeamVO.getId());
        drTeamVO.setTeamDataResponse(getTeamData(doctorTeamDataRequest));

        drTeamVO.setTeamNoticeFlag(YesNoEnum.YES.getValue());


        drTeamVO.setPatientSpearCode(generateTeamSpreadCode(drTeamVO));
        return drTeamVO;
    }

    private String generateTeamSpreadCode(DrTeamVO drTeamVO) {
        DrRecordRelation drRecordRelation = doctorRecordRelationDao.getRecordRelationByDoctorId(drTeamVO.getTeamLeaderId());
        String spreadCode = drTeamSpreadCodeCacheManager.getSpreadCode(drTeamVO.getId(), drRecordRelation.getAgencyId());
        if (CharSequenceUtil.isEmpty(spreadCode)) {
            spreadCode = patientFeignClient.generateQrcodeSaas(PaQrCodeEnum.DR_TEAM.getValue(), String.valueOf(drTeamVO.getId()), drRecordRelation.getAgencyId(), UcUserSourceEnum.WECHAT_DOCTOR_TEAM_CODE.getValue());
            drTeamSpreadCodeCacheManager.setSpreadCode(drTeamVO.getId(), drRecordRelation.getAgencyId(), spreadCode);
        }
        return spreadCode;
    }


    /**
     * 医生加入团队
     *
     * @param memberId
     * @param teamId
     * @param isNeedApproval
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public DrTeamVO joinTeam(Long memberId, String teamId, Integer type, Integer isNeedApproval) throws BusinessException {
        //校验本次扫描是否新客户端版本
        if (!StringUtils.isBlank(teamId)) {
            boolean contains = teamId.contains("teamId");
            if (contains) {
                throw new BusinessException(ExceptionCodes.PT_MANDATORY_UPGRADE);
            }
        }
        DrTeamVO teamVO = new DrTeamVO();
        //逻辑校验
        DrTeamVO validate = validate(memberId, teamId, teamVO, type);
        if (null != validate.getStatus()) {
            return teamVO;
        }
        GroupOperateRecordDTO groupOperateRecordDTO = new GroupOperateRecordDTO();
        DrTeam team = drTeamMapper.selectById(teamId);
        //获取群聊id
        String groupId = team.getGroupId();
        groupOperateRecordDTO.setGroupId(groupId);
        groupOperateRecordDTO.setCreatedUserId(memberId);
        groupOperateRecordDTO.setEventType(2);
        //设置发起人类型 1 医生 2 医助
        if (type == 1) {
            // 20250109 医生团队功能需要取消，根据配置来决定  老类型的医生团队 需要根据配置关闭入口  新类型不限制
            if (team.getTeamType()  == 1 && !joinTeamConfig.allowJoinTeam()) {
                throw new BusinessException(ExceptionCodes.NOT_SUPPORTED, "暂不支持加入团队");
            }

            log.info("医生加入团队, teamId={}, teamType={}, memberId={}", teamId, team.getTeamType(), memberId);
            Doctor doctor = doctorMapper.selectById(memberId);
//            Doctor doctor = doctorDao.get(memberId);
            if (DoctorConstants.SETTLEMENT_USER_REAL_NAME_STATUS_PASS != doctor.getStatus() || !DoctorConstants.USE_INNER_EXTERNAL.equals(doctor.getRecordStatus())) {
                throw new BusinessException(ExceptionCodes.NO_RECORD);
            }
            groupOperateRecordDTO.setCreatedUserType(UserTypeEnum.DOCTOR.getValue());
            groupOperateRecordDTO.setCreatedUsername(doctor.getName());
            groupOperateRecordDTO.setCreatedBy(doctor.getUcUserId());
            groupOperateRecordDTO.setNoticeHeadUrl(ConfigUtil.getString("img.file.url") + doctor.getHeadUrl());
        } else {
            BsUserInfo bsUserInfo = bsUserInfoDao.getBsUserInfoByUcId(memberId);
            groupOperateRecordDTO.setCreatedUserType(UserTypeEnum.ASSISTANT.getValue());
            groupOperateRecordDTO.setCreatedUsername(bsUserInfo.getUserName());
            groupOperateRecordDTO.setCreatedBy(bsUserInfo.getUcUserId());
        }
        //发起申请
        log.info("发起申请:{}", JSON.toJSONString(groupOperateRecordDTO));

        CommonResponse<JoinGroupApplyRecordVO> joinGroupApplyRecordVOCommonResponse = imDoctorGroupApi.applyJoinGroup(groupOperateRecordDTO);
        if (!joinGroupApplyRecordVOCommonResponse.isSuccess()) {
            log.error("申请返回参数:{}", joinGroupApplyRecordVOCommonResponse);
            throw new BusinessException(500, "发起申请异常");
        }
        JoinGroupApplyRecordVO data = joinGroupApplyRecordVOCommonResponse.getData();
        if (data.getType() == 1) {
            throw new BusinessException(ExceptionCodes.APPLY_REPEAT);
        }
        //允许多个入群申请
//        else if (data.getType() == 2) {
//            throw new BusinessException(ExceptionCodes.APPLY_REPEAT_ELSE);
//        }

        return teamVO;
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<DrTeamVO> joinTeamV3(Long memberId, String teamId, Integer type, Integer isNeedApproval) throws BusinessException {
        //校验本次扫描是否新客户端版本
        if (!StringUtils.isBlank(teamId)) {
            boolean contains = teamId.contains("teamId");
            if (contains) {
                throw new BusinessException(ExceptionCodes.PT_MANDATORY_UPGRADE);
            }
        }
        DrTeamVO teamVO = new DrTeamVO();
        //逻辑校验
        DrTeamVO validate = validate(memberId, teamId, teamVO, type);
        if (null != validate.getStatus()) {
            return Result.success(teamVO);
        }
        GroupOperateRecordDTO groupOperateRecordDTO = new GroupOperateRecordDTO();
        //获取群聊id
        DrTeam team = drTeamMapper.selectById(teamId);
        String groupId = team.getGroupId();
        groupOperateRecordDTO.setGroupId(groupId);
        groupOperateRecordDTO.setCreatedUserId(memberId);
        groupOperateRecordDTO.setEventType(2);
        //设置发起人类型 1 医生 2 医助
        if (type == 1) {
            Doctor doctor = doctorMapper.selectById(memberId);
            if (DoctorConstants.SETTLEMENT_USER_REAL_NAME_STATUS_PASS != doctor.getStatus() || !DoctorConstants.USE_INNER_EXTERNAL.equals(doctor.getRecordStatus())) {
                return Result.failed(DoctorTeamResultEnum.NO_RECORD);
            }
            groupOperateRecordDTO.setCreatedUserType(UserTypeEnum.DOCTOR.getValue());
            groupOperateRecordDTO.setCreatedUsername(doctor.getName());
            groupOperateRecordDTO.setCreatedBy(doctor.getUcUserId());
            groupOperateRecordDTO.setNoticeHeadUrl(ConfigUtil.getString("img.file.url") + doctor.getHeadUrl());
        } else {
            BsUserInfo bsUserInfo = bsUserInfoDao.getBsUserInfoByUcId(memberId);
            groupOperateRecordDTO.setCreatedUserType(UserTypeEnum.ASSISTANT.getValue());
            groupOperateRecordDTO.setCreatedUsername(bsUserInfo.getUserName());
            groupOperateRecordDTO.setCreatedBy(bsUserInfo.getUcUserId());
        }
        //发起申请
        log.info("发起申请:{}", JSON.toJSONString(groupOperateRecordDTO));
        CommonResponse<JoinGroupApplyRecordVO> joinGroupApplyRecordVOCommonResponse = imDoctorGroupApi.applyJoinGroup(groupOperateRecordDTO);
        if (!joinGroupApplyRecordVOCommonResponse.isSuccess()) {
            log.error("申请返回参数:{}", joinGroupApplyRecordVOCommonResponse);
            return Result.failed(DoctorTeamResultEnum.IM_APPLY_ERROR);
        }
        JoinGroupApplyRecordVO data = joinGroupApplyRecordVOCommonResponse.getData();
        if (data.getType() == 1) {
            throw new BusinessException(ExceptionCodes.APPLY_REPEAT);
        } else if (data.getType() == 2) {
            throw new BusinessException(ExceptionCodes.APPLY_REPEAT_ELSE);
        }
        //成功的话返回0
        if(null==teamVO.getStatus()){
            teamVO.setStatus(0);
        }
        return Result.success(teamVO);
    }

    @Override
    public DrTeamVO joinedTeamDetail(Long doctorId, Long teamId) {
        //根据成员Id获取团队详情
        DrTeamVO teamVO = new DrTeamVO();
        DrTeam drTeam = drTeamMapper.selectByUserId(doctorId, teamId, null);
        if (drTeam == null) {
            return teamVO;
        }
        //去除解散的团队
        BeanUtils.copyProperties(drTeam, teamVO);/**/
        teamVO.setTeamType(drTeam.getTeamType());
        //获取管理员
        List<DrTeamMember> teamManagers = getTeamManagers(drTeam.getId());
//        DrTeamMember teamManager = getTeamManager(drTeam.getId());
        // 判断当前用户是否为管理员
        boolean isManager = teamManagers.stream().anyMatch(manager -> Objects.equals(UserUtil.getUserId(), manager.getUcMemberId()));
        //管理员Flag
        if (isManager) {
            teamVO.setTeamNoticeFlag(YesNoEnum.YES.getValue());
        }
        Doctor doctor = doctorMapper.selectById(drTeam.getTeamLeaderId());
//        Doctor doctor = doctorDao.get(drTeam.getTeamLeaderId());
        teamVO.setDoctorHeadImage(ConfigUtil.getString("img.file.url") + doctor.getHeadUrl());
        teamVO.setTitleName(TitleUtil.getTitle(doctor.getTitleId()));
        //设置团队成员数量
        QueryWrapper<DrTeamMember> drTeamMemberQuery = new QueryWrapper<>();
        drTeamMemberQuery.eq("team_id", drTeam.getId());
        drTeamMemberQuery.eq("exit_flag", false);
        drTeamMemberQuery.eq("delete_flag", false);
        drTeamMemberQuery.eq("is_deleted", false);
        drTeamMemberQuery.eq("member_type", UserTypeEnum.DOCTOR.getLongValue());
        Integer integer = drTeamMemberMapper.selectCount(drTeamMemberQuery);
        teamVO.setMemberCount(integer);

        //团队数据
        DoctorTeamDataRequest doctorTeamDataRequest = new DoctorTeamDataRequest();
        doctorTeamDataRequest.setTeamId(teamVO.getId());
        teamVO.setTeamDataResponse(getTeamData(doctorTeamDataRequest));


        teamVO.setPatientSpearCode(generateTeamSpreadCode(teamVO));
        return teamVO;
    }

    @Override
    public DrTeamVO joinedTeamDetailByAssistant(Long userId, Long teamId, Integer verificationIdentity) {
        //根据成员Id获取团队详情
        DrTeamVO teamVO = new DrTeamVO();

        DrTeam drTeam = drTeamMapper.selectByUserIdAndTeamId(userId, teamId, verificationIdentity);
        if (drTeam == null) {
            return teamVO;
        }
        if (drTeam.getDismissFlag()) {
            throw new BusinessException(500, drTeam.getTeamLeaderName() + "的团队已经解散，您已被移除");
        }
        if (YesNoEnum.isYes(verificationIdentity)) {
            List<DrTeamMember> members = drTeamMemberMapper.selectAssistantByTeamId(teamId);
            List<Long> collect = members.stream().map(DrTeamMember::getMemberId).collect(Collectors.toList());
            if (!collect.contains(userId)) {
                throw new BusinessException(500, "你已不在团队中，无法查看");
            }
        }
        //去除解散的团队
        BeanUtils.copyProperties(drTeam, teamVO);/**/
        //获取管理员
        List<DrTeamMember> teamManagers = getTeamManagers(drTeam.getId());
//        DrTeamMember teamManager = getTeamManager(drTeam.getId());
        // 判断当前用户是否为管理员
        boolean isManager = teamManagers.stream().anyMatch(manager -> Objects.equals(UserUtil.getUserId(), manager.getUcMemberId()));
        //管理员Flag
        if (isManager) {
            teamVO.setTeamNoticeFlag(YesNoEnum.YES.getValue());
        }
        Doctor doctor = doctorMapper.selectById(drTeam.getTeamLeaderId());
//        Doctor doctor = doctorDao.get(drTeam.getTeamLeaderId());
        teamVO.setDoctorHeadImage(ConfigUtil.getString("img.file.url") + doctor.getHeadUrl());
        teamVO.setTitleName(TitleUtil.getTitle(doctor.getTitleId()));
        //设置团队成员数量
        QueryWrapper<DrTeamMember> drTeamMemberQuery = new QueryWrapper<>();
        drTeamMemberQuery.eq("team_id", drTeam.getId());
        drTeamMemberQuery.eq("exit_flag", false);
        drTeamMemberQuery.eq("delete_flag", false);
        drTeamMemberQuery.eq("is_deleted", false);
        drTeamMemberQuery.eq("member_type", UserTypeEnum.DOCTOR.getLongValue());
        Integer integer = drTeamMemberMapper.selectCount(drTeamMemberQuery);
        teamVO.setMemberCount(integer);

        //团队数据
        teamVO.setTeamDataResponse(getTeamDataByAssistant(teamId));

        // 新增查询锦旗和满意度
        doHandleSetTeamData(teamId, teamVO);

        return teamVO;
    }

    private void doHandleSetTeamData(Long teamId, DrTeamVO teamVO) {
        log.info("doHandleSetTeamData teamId={}", teamId);
        DoctorTeamDataRequest doctorTeamDataRequest = new DoctorTeamDataRequest();
        doctorTeamDataRequest.setTeamId(teamId);
        TeamDataResponse teamData = getTeamData(doctorTeamDataRequest);
        log.info("doHandleSetTeamData satisfactionCnt={}, flagCnt={}, teamData={}", teamVO.getSatisfactionCnt(), teamVO.getFlagCnt(), teamData);
        if (teamData != null) {
            teamVO.setSatisfactionCnt(teamData.getSatisfactionCnt());
            teamVO.setFlagCnt(teamData.getFlagCnt());
        }
    }

    @Override
    public List<DrTeamMemberVO> memberList(Long id, Integer pageNo, Integer pageSize, Integer type) {

        //处理分页数据
        //创建Page对象
        QueryWrapper<DrTeamMember> drTeamMemberQuery = new QueryWrapper<>();
        drTeamMemberQuery.eq("team_id", id);
        drTeamMemberQuery.eq("is_deleted", false);
        drTeamMemberQuery.eq("exit_flag", false);
        drTeamMemberQuery.eq("delete_flag", false);
        drTeamMemberQuery.orderByAsc("id");
        List<DrTeamMember> drTeamMemberList = drTeamMemberMapper.selectList(drTeamMemberQuery);
        //获取团长信息，再获取团长头像
        DrTeam drTeam = drTeamMapper.selectById(id);
        PinYinUtil pinYinUtil = PinYinUtil.getInstance();
        //组装团长数据
        DrTeamMemberVO drTeamMemberVO = packageTeamer(drTeam, pinYinUtil);
        List<DrTeamMemberVO> voList = new ArrayList<>(16);
        voList.add(drTeamMemberVO);
        //组装数据，团长放第一位
        List<DrTeamMemberVO> endVOList = new ArrayList<>(drTeamMemberList.size());
        //组装数据
        if (!CollectionUtils.isEmpty(drTeamMemberList)) {
            for (DrTeamMember drTeamMember : drTeamMemberList) {
                DrTeamMemberVO memberVO = new DrTeamMemberVO();
                memberVO.setIsLeader(false);
                BeanUtils.copyProperties(drTeamMember, memberVO);
                if (memberVO.getMemberType() == 6) {
                    memberVO.setMemberName("医助" + memberVO.getMemberName());
                }
                memberVO.setNameAlphabet(pinYinUtil.translateNoMark((drTeamMember.getMemberName()).toLowerCase()));
                endVOList.add(memberVO);
            }
            if (null != type && 1 == type) {
                //type为1的话按照拼音排序
                endVOList = endVOList.stream().sorted(Comparator.comparing(DrTeamMemberVO::getNameAlphabet)).collect(Collectors.toList());
            }

            voList.addAll(endVOList);
        }
        return voList;
    }


    @Override
    public DoctorTeamMemberV3VO memberListV3(Long id, Integer pageNo, Integer pageSize, Integer type, String searchName) {
        // 需要处理成 空字符串时返回空
        if (Objects.equals(searchName, StrUtil.EMPTY)) {
            DoctorTeamMemberV3VO vo  = new DoctorTeamMemberV3VO();
            vo.setMembers(new ArrayList<>());
            vo.setManagers(new ArrayList<>());
            vo.setMemberSize(0);
            return vo;
        }
        Long userId = UserUtil.getUserId();

        DoctorTeamMemberV3VO result = new DoctorTeamMemberV3VO();
        //一次查询 成员及管理员
        LambdaQueryWrapper<DrTeamMember> memberQueryWrapper =   Wrappers.<DrTeamMember>lambdaQuery()
                .eq(DrTeamMember::getTeamId, id)
                .eq(DrTeamMember::getExitFlag, false)
                .eq(DrTeamMember::getDeleteFlag, false)
                .eq(DrTeamMember::getIsDeleted, false);
        if (Objects.nonNull(type) && type == DoctorTeamMemberV3VO.DESC_ORDER){
            memberQueryWrapper.orderByDesc(DrTeamMember::getId);
        }else {
            memberQueryWrapper.orderByAsc(DrTeamMember::getId);
        }
        List<DrTeamMember> drTeamMemberList = drTeamMemberMapper.selectList(memberQueryWrapper);

        //获取团长信息，再获取团长头像
        DrTeam drTeam = drTeamMapper.selectById(id);
        PinYinUtil pinYinUtil = PinYinUtil.getInstance();
        //组装团长数据
        DrTeamMemberVO drTeamMemberVO = packageTeamer(drTeam, pinYinUtil);

        List<DrTeamMemberVO> managerList = new ArrayList<>();
        managerList.add(drTeamMemberVO);

        List<DrTeamMemberVO> memberList = new ArrayList<>(drTeamMemberList.size());
        //组装数据
        if (!CollectionUtils.isEmpty(drTeamMemberList)) {
            for (DrTeamMember drTeamMember : drTeamMemberList) {
                DrTeamMemberVO memberVO = new DrTeamMemberVO();
                memberVO.setIsLeader(false);
                BeanUtils.copyProperties(drTeamMember, memberVO);
                memberVO.setNameAlphabet(pinYinUtil.translateNoMark((drTeamMember.getMemberName()).toLowerCase()));


                //处理标签  根据当前登录人区分
                if (Objects.equals(userId, drTeam.getUcTeamLeaderId())){
                    //团长查看
                    memberVO.setRemove(DrTeamMemberVO.SHOW);
                    if (DoctorTeamRoleEnum.isManager(memberVO.getGroupRole())){
                        memberVO.setManager(DrTeamMemberVO.CANCEL_MANAGER);
                    }else if(DoctorTeamRoleEnum.isInstructor(memberVO.getGroupRole())) {
                        memberVO.setManager(DrTeamMemberVO.NOT_SHOW);
                    } else {
                        memberVO.setManager(DrTeamMemberVO.ADD_MANAGER);
                    }
                }else {
                    //非团长
                    memberVO.setManager(DrTeamMemberVO.NOT_SHOW);
                }
                memberList.add(memberVO);
            }
            if (null != type && 1 == type) {
                //type为1的话按照拼音排序
                memberList = memberList.stream().sorted(Comparator.comparing(DrTeamMemberVO::getNameAlphabet)).collect(Collectors.toList());
            }
        }

        List<DrTeamMemberVO> manager = memberList.stream().filter(member -> DoctorTeamRoleEnum.isManager(member.getGroupRole()) || DoctorTeamRoleEnum.isInstructor(member.getGroupRole())).collect(Collectors.toList());
        memberList = memberList.stream().filter(member -> DoctorTeamRoleEnum.isMember(member.getGroupRole())).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(manager)){
            //存在管理员，校验当前登录人是否为管理，设置移除标签  上级专家无移除权限
            if (manager.stream().filter(member -> !DoctorTeamRoleEnum.isInstructor(member.getGroupRole())).map(DrTeamMemberVO::getUcMemberId).collect(Collectors.toList()).contains(userId)){
                memberList.stream().forEach(member -> member.setRemove(DrTeamMemberVO.SHOW));
            }
            managerList.addAll(manager);
        }

        result.setManagers(managerList);
        result.setMembers(memberList);
        result.setMemberSize(memberList.size());

        // 处理搜索团队成员
        doHandleSearchMember(searchName, result);
        return result;
    }

    private void doHandleSearchMember(String searchName, DoctorTeamMemberV3VO result) {
        if (StringUtils.isBlank(searchName)) {
            return;
        }

        List<DrTeamMemberVO> finalManagers = result.getManagers().stream().filter(manager -> manager.getMemberName().contains(searchName)).collect(Collectors.toList());
        List<DrTeamMemberVO> finalMembers = result.getMembers().stream().filter(manager -> manager.getMemberName().contains(searchName)).collect(Collectors.toList());
        result.setMembers(finalMembers);
        result.setManagers(finalManagers);
        result.setMemberSize(finalMembers.size());
    }

    /**
     * 组装团长数据
     *
     * @return
     */
    private DrTeamMemberVO packageTeamer(DrTeam drTeam, PinYinUtil pinYinUtil) {
        Doctor doctor = doctorMapper.selectById(drTeam.getTeamLeaderId());
//        Doctor doctor = doctorDao.get(drTeam.getTeamLeaderId());
        DrTeamMemberVO drTeamMemberVO = new DrTeamMemberVO();
        drTeamMemberVO.setDoctorHeadImg(ConfigUtil.getString("img.file.url") + doctor.getHeadUrl());
        drTeamMemberVO.setDoctorName(doctor.getName());
        drTeamMemberVO.setIsLeader(true);
        drTeamMemberVO.setDoctorId(doctor.getId());
        drTeamMemberVO.setMemberId(doctor.getId());
        drTeamMemberVO.setMemberName(doctor.getName());
        drTeamMemberVO.setMemberType(UserTypeEnum.DOCTOR.getValue());
        drTeamMemberVO.setMemberHeadUrl(ConfigUtil.getString("img.file.url") + doctor.getHeadUrl());
        //获取部门名称
        Department department = departmentDao.get(doctor.getDepartmentId());
        if (department != null) {
            drTeamMemberVO.setDepartmentName(department.getName());
        }
        //获取医院名称
        Hospital hospital = hospitalDao.get(doctor.getHospitalId());
        drTeamMemberVO.setHospitalName(hospital.getName());
        //组装团长数据
        drTeamMemberVO.setTitleName(TitleUtil.getTitle(doctor.getTitleId()));
        drTeamMemberVO.setNameAlphabet(pinYinUtil.translateNoMark((doctor.getName())));

        drTeamMemberVO.setManager(DrTeamMemberVO.NOT_SHOW);
        drTeamMemberVO.setRemove(DrTeamMemberVO.NOT_SHOW);
        drTeamMemberVO.setJoinTime(drTeam.getCreatedAt());
        drTeamMemberVO.setGroupRole(DrTeamMemberVO.ROLE_LEADER);
        return drTeamMemberVO;
    }

    /**
     * 成员详情
     *
     * @param id
     * @param type
     * @param teamId
     * @return
     */
    @Override
    public DrTeamMemberVO memberDetail(Long id, Integer type, Long teamId, Integer memberType, Long userId) {

        QueryWrapper<DrTeamMember> drTeamMemberQuery = new QueryWrapper<>();
        drTeamMemberQuery.eq("member_id", id);
        drTeamMemberQuery.eq("team_id", teamId);
        drTeamMemberQuery.eq("exit_flag", false);
        drTeamMemberQuery.eq("delete_flag", false);
        drTeamMemberQuery.eq("is_deleted", false);
        DrTeamMember drTeamMember = drTeamMemberMapper.selectOne(drTeamMemberQuery);
        DrTeamMemberVO memberVO = new DrTeamMemberVO();
        if (drTeamMember != null) {
            memberVO.setIsShowData(false);
            memberVO.setIsLeader(false);
            //是团员的话要显示数据
            BeanUtils.copyProperties(drTeamMember, memberVO);
            if (drTeamMember.getMemberType() == 6) {
                memberVO.setMemberName("医助" + memberVO.getMemberName());
            }
            log.info("成员详情:{}", JSON.toJSONString(drTeamMember));
        }
        //成员找不到信息,那就返回团长信息
        if (null == drTeamMember) {
            log.info("返回团长信息");
            QueryWrapper<DrTeam> drTeamMQuery = new QueryWrapper<>();
            drTeamMQuery.eq("team_leader_id", id);
            drTeamMQuery.eq("dismiss_flag", false);
            drTeamMQuery.eq("is_deleted", false);
            drTeamMQuery.eq("delete_flag", false);
            DrTeam drTeam = drTeamMapper.selectOne(drTeamMQuery);
            if (drTeam != null) {
                memberVO.setIsShowData(false);
                memberVO.setIsLeader(true);
                memberVO.setHospitalName(drTeam.getHospitalName());
                memberVO.setDepartmentName(drTeam.getDepartmentName());
                memberVO.setMemberType(UserTypeEnum.DOCTOR.getValue());
                memberVO.setMemberName(drTeam.getTeamLeaderName());
                memberVO.setDoctorName(drTeam.getTeamLeaderName());
                memberVO.setDoctorId(drTeam.getTeamLeaderId());
            }
        }
        //判断是否本团 团长 团长的话有权限查看数据
        if (userId != null) {
            QueryWrapper<DrTeam> drTeamMQuery = new QueryWrapper<>();
            drTeamMQuery.eq("team_leader_id", userId);
            drTeamMQuery.eq("dismiss_flag", false);
            drTeamMQuery.eq("is_deleted", false);
            drTeamMQuery.eq("delete_flag", false);
            drTeamMQuery.eq("id", teamId);
            DrTeam drTeam = drTeamMapper.selectOne(drTeamMQuery);
            if (drTeam != null || id.equals(userId)) {
                memberVO.setIsShowData(true);
            }
        }
        //获取本月
        String month ="";
        if (type != null && type == 1) {
            month = DateUtil.getMonth();
        }
        if (type != null && type == 2) {
            month = DateUtil.getLastMonth();
        }
        //初始化数据
        memberVO.setPatientCount(0);
        memberVO.setConsultSessionCount(0);
        memberVO.setBuyRecommendCount(0);
        memberVO.setRecommendCount(0);
        memberVO.setSales(BigDecimal.ZERO);
        memberVO.setBuyRecommendedCount(0);
        //从大数据获取数据
        //患者数  来源大数据
        if (drTeamMember != null) {
            DrTeamMemberVO drTeamMemberVO = dataAnalyMapper.selectTeamMemberData(teamId, month, type, drTeamMember.getMemberId());
            if (null != drTeamMemberVO) {
                //患者数，处方数。已购处方数，咨询数
                memberVO.setPatientCount(drTeamMemberVO.getPatientCount());
                memberVO.setConsultSessionCount(drTeamMemberVO.getConsultSessionCount());
                memberVO.setBuyRecommendCount(drTeamMemberVO.getBuyRecommendCount());
                memberVO.setRecommendCount(drTeamMemberVO.getRecommendCount());
                memberVO.setSales(drTeamMemberVO.getSales());
                memberVO.setBuyRecommendedCount(drTeamMemberVO.getBuyRecommendedCount());
            }
        }

        // 医生新增擅长 专业及简介
        if ((memberVO.getMemberType() != null && memberVO.getMemberType() == 1) || memberVO.getIsLeader() == null) {

            if (UserTypeEnum.DOCTOR.getValue().equals(memberType)) {
                Doctor doctor = doctorMapper.selectById(id);
//                Doctor doctor = doctorDao.get(id);
                memberVO.setExpertise(doctor.getExpertise());
                memberVO.setIntroduction(doctor.getIntroduction());
                memberVO.setDoctorId(doctor.getId());
                memberVO.setDoctorName(doctor.getName());
                memberVO.setDoctorHeadImg(ConfigUtil.getString("img.file.url") + doctor.getHeadUrl());
                memberVO.setMemberType(UserTypeEnum.DOCTOR.getValue());
                memberVO.setTitleName(TitleUtil.getTitle(doctor.getTitleId()));
                memberVO.setMemberName(doctor.getName());
                memberVO.setMemberId(doctor.getId());
                Department department = departmentDao.get(doctor.getDepartmentId());
                if (department != null) {
                    memberVO.setDepartmentName(department.getName());
                }
                //获取医院名称
                Hospital hospital = hospitalDao.get(doctor.getHospitalId());
                memberVO.setHospitalName(hospital.getName());
            } else {
                BsUserInfo bsUserInfo = bsUserInfoDao.getBsUserInfoByUcId(id);
                memberVO.setMemberType(UserTypeEnum.ASSISTANT.getValue());
                memberVO.setDoctorName("医助" + bsUserInfo.getUserName());
                memberVO.setMemberName("医助" + bsUserInfo.getUserName());
                memberVO.setMemberId(bsUserInfo.getUcUserId());
            }
        }

        return memberVO;
    }


    @Override
    public DrTeamMemberVO memberGroupDetail(String memberId, Long groupId, Integer type, Integer memberType, Long userId) {
        LOGGER.info("成员详情,doctorId:{},teamId:{}", memberId);
        //截取环信Id
        if(memberId.startsWith("a")){
            memberId=memberId.substring(1, memberId.length());
        }
        Long doctorId=Long.valueOf(memberId);
        QueryWrapper<DrTeam> wrapper = new QueryWrapper<>();
        wrapper.eq("group_id", groupId);
        DrTeam team = drTeamMapper.selectOne(wrapper);
        return memberDetail(doctorId, type, team.getId(),memberType,userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeMember(Long userId, Integer userType, Long memberId, Integer memberType, Long teamId) throws BusinessException {
        //维护count字段
        DrTeam drTeam = drTeamMapper.selectById(teamId);
        // 获取所有管理员
        List<DrTeamMember> teamManagers = getTeamManagers(drTeam.getId());
//        DrTeamMember teamManager = getTeamManager(drTeam.getId());
        Long ucUserId = UserUtil.getUserId();
        // 是否是团长
        boolean isLeader = Objects.equals(ucUserId, drTeam.getUcTeamLeaderId());

        // 是否是管理员（多个）
        boolean isManager = teamManagers.stream().anyMatch(manager -> Objects.equals(ucUserId, manager.getUcMemberId()));
        if (!isLeader && !isManager) {
            //非团长、非管理员
            throw new BusinessException(Integer.valueOf(DoctorTeamResultEnum.NO_PERMISSION.getCode()), DoctorTeamResultEnum.NO_PERMISSION.getMessage());
        }

        //更新团员数据
        DrTeam team = new DrTeam();
        team.setId(drTeam.getId());
        team.setMemberCount(drTeam.getMemberCount() - 1);
        if(UserTypeEnum.DOCTOR.getLongValue().equals(memberType)){
            drTeamMapper.updateById(team);
        }
        //更新团员状态
        String memberHeadUrl = updateTeam(teamId, memberId, memberType);
        if (Objects.isNull(memberHeadUrl)){
            throw new BusinessException(Integer.valueOf(DoctorTeamResultEnum.MEMBER_NOT_EXIST.getCode()), DoctorTeamResultEnum.MEMBER_NOT_EXIST.getMessage());
        }

        //通知im服务 发送通知
        GroupOperateRecordDTO groupOperateRecordDTO = new GroupOperateRecordDTO();
        //发起人角色
        Integer createRole = DoctorTeamRoleEnum.LEADER.getCode();
        if (isManager){
            createRole =  DoctorTeamRoleEnum.MANAGER.getCode();
            groupOperateRecordDTO.setLeaderName(drTeam.getTeamLeaderName());
        }
        groupOperateRecordDTO.setGroupId(drTeam.getGroupId());
        groupOperateRecordDTO.setNoticeHeadUrl(drTeam.getHeadImage());
        groupOperateRecordDTO.setCreatedUserId(userId);
        groupOperateRecordDTO.setTargetUserId(memberId);
        groupOperateRecordDTO.setEventType(5);
        groupOperateRecordDTO.setCreatedUserRole(createRole);
        groupOperateRecordDTO.setMemberHeadUrl(memberHeadUrl);
        //获取用户中心Id.先判断是医生还是医助,设置 发起人和处理人用户中心Id
        if (UserTypeEnum.DOCTOR.getValue().equals(userType)) {
            Doctor doctor = doctorMapper.selectById(userId);
//            Doctor doctor = doctorDao.get(userId);
            groupOperateRecordDTO.setCreatedBy(doctor.getUcUserId());
            groupOperateRecordDTO.setCreatedUserType(UserTypeEnum.DOCTOR.getValue());
            groupOperateRecordDTO.setCreatedUsername(doctor.getName());
        }
        if (UserTypeEnum.ASSISTANT.getValue().equals(userType)) {
            BsUserInfo bsUserInfo = bsUserInfoDao.getBsUserInfoByUcId(userId);
            groupOperateRecordDTO.setCreatedBy(bsUserInfo.getUcUserId());
            groupOperateRecordDTO.setCreatedUserType(UserTypeEnum.ASSISTANT.getValue());
            groupOperateRecordDTO.setCreatedUsername(bsUserInfo.getUserName());
        }
        //设置处理人用户中心id和类型
        if (UserTypeEnum.DOCTOR.getValue().equals(memberType)) {
            Doctor doctor = doctorMapper.selectById(memberId);
//            Doctor doctor = doctorDao.get(memberId);
            groupOperateRecordDTO.setTargetUcUserId(doctor.getUcUserId());
            groupOperateRecordDTO.setTargetUserType(UserTypeEnum.DOCTOR.getValue());
            groupOperateRecordDTO.setTargetUsername(doctor.getName());
        }
        if (UserTypeEnum.ASSISTANT.getValue().equals(memberType)) {
            BsUserInfo bsUserInfo = bsUserInfoDao.getBsUserInfoByUcId(memberId);
            groupOperateRecordDTO.setTargetUcUserId(bsUserInfo.getUcUserId());
            groupOperateRecordDTO.setTargetUserType(UserTypeEnum.ASSISTANT.getValue());
            groupOperateRecordDTO.setTargetUsername(bsUserInfo.getUserName());
        }
        log.info("移除群聊参数:{}", JSON.toJSONString(groupOperateRecordDTO));
        CommonResponse<Void> voidCommonResponse = imDoctorGroupApi.removeGroupMember(groupOperateRecordDTO);
        if (!voidCommonResponse.isSuccess()) {
            throw new BusinessException(500, voidCommonResponse.getMsg());
        }
        log.info("移除群聊返回参数:{}", voidCommonResponse);

    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result removeMemberV3(Long userId, Integer userType, Long memberId, Integer memberType, Long teamId) throws BusinessException {
        //维护count字段
        DrTeam drTeam = drTeamMapper.selectById(teamId);
        //权限校验
        Result<DrTeamMember> checkPermission = checkPermission(drTeam);
        if (!checkPermission.isSuccess()){
            //非团长、非管理员
            return checkPermission;
        }

        //更新团员数据
        DrTeam team = new DrTeam();
        team.setId(drTeam.getId());
        team.setMemberCount(drTeam.getMemberCount() - 1);
        if(UserTypeEnum.DOCTOR.getValue().equals(memberType)){
            drTeamMapper.updateById(team);
        }
        //更新团员状态
        String memberHeadUrl = updateTeam(teamId, memberId, memberType);
        if (Objects.isNull(memberHeadUrl)){
            return Result.failed(DoctorTeamResultEnum.MEMBER_NOT_EXIST, 1, Arrays.asList(Result.POPUP_I_GET_IT));
        }

        //通知im服务 发送通知
        GroupOperateRecordDTO groupOperateRecordDTO = new GroupOperateRecordDTO();

        //发起人角色
        Integer createRole = DoctorTeamRoleEnum.LEADER.getCode();
        if (Objects.nonNull(checkPermission.getData()) && !Objects.equals(UserUtil.getUserId(), checkPermission.getData().getUcMemberId())){
            createRole =  DoctorTeamRoleEnum.MANAGER.getCode();
            groupOperateRecordDTO.setLeaderName(drTeam.getTeamLeaderName());
        }

        groupOperateRecordDTO.setTeamId(teamId);
        groupOperateRecordDTO.setGroupId(drTeam.getGroupId());
        groupOperateRecordDTO.setNoticeHeadUrl(drTeam.getHeadImage());
        groupOperateRecordDTO.setCreatedUserId(userId);
        groupOperateRecordDTO.setTargetUserId(memberId);
        groupOperateRecordDTO.setEventType(5);
        groupOperateRecordDTO.setCreatedUserRole(createRole);
        groupOperateRecordDTO.setMemberHeadUrl(memberHeadUrl);
        //获取用户中心Id.先判断是医生还是医助,设置 发起人和处理人用户中心Id
        if (UserTypeEnum.DOCTOR.getValue().equals(userType)) {
            Doctor doctor = doctorMapper.selectById(userId);
//            Doctor doctor = doctorDao.get(userId);
            groupOperateRecordDTO.setCreatedBy(doctor.getUcUserId());
            groupOperateRecordDTO.setCreatedUserType(UserTypeEnum.DOCTOR.getValue());
            groupOperateRecordDTO.setCreatedUsername(doctor.getName());
        }
        if (UserTypeEnum.ASSISTANT.getValue().equals(userType)) {
            BsUserInfo bsUserInfo = bsUserInfoDao.getBsUserInfoByUcId(userId);
            groupOperateRecordDTO.setCreatedBy(bsUserInfo.getUcUserId());
            groupOperateRecordDTO.setCreatedUserType(UserTypeEnum.ASSISTANT.getValue());
            groupOperateRecordDTO.setCreatedUsername(bsUserInfo.getUserName());
        }
        //设置处理人用户中心id和类型
        Doctor doctor = null;
        if (UserTypeEnum.DOCTOR.getValue().equals(memberType)) {
            doctor = doctorMapper.selectById(memberId);
            groupOperateRecordDTO.setTargetUcUserId(doctor.getUcUserId());
            groupOperateRecordDTO.setTargetUserType(UserTypeEnum.DOCTOR.getValue());
            groupOperateRecordDTO.setTargetUsername(doctor.getName());
        }
        if (UserTypeEnum.ASSISTANT.getValue().equals(memberType)) {
            BsUserInfo bsUserInfo = bsUserInfoDao.getBsUserInfoByUcId(memberId);
            groupOperateRecordDTO.setTargetUcUserId(bsUserInfo.getUcUserId());
            groupOperateRecordDTO.setTargetUserType(UserTypeEnum.ASSISTANT.getValue());
            groupOperateRecordDTO.setTargetUsername(bsUserInfo.getUserName());
        }
        log.info("移除群聊参数:{}", JSON.toJSONString(groupOperateRecordDTO));
        CommonResponse<Void> voidCommonResponse = imDoctorGroupApi.removeGroupMember(groupOperateRecordDTO);
        if (!voidCommonResponse.isSuccess()) {
            log.error("调用IM移除群聊失败 response:{}", voidCommonResponse);
            return Result.failed(DoctorTeamResultEnum.MEMBER_NOT_EXIST);
        }
        log.info("移除群聊返回参数:{}", voidCommonResponse);


        // 处理人是医生时，记录医生团队变更记录
        if (UserTypeEnum.DOCTOR.getValue().equals(memberType) && doctor != null) {
            affiliationChangeLogHandler.doHandleRecordDoctorTeamChange(null, Arrays.asList(doctor.getUcUserId()), teamId, groupOperateRecordDTO.getCreatedBy(), DoctorConstants.REMOVE_DOCTOR_TEAM_MEMBER);
        }
        return Result.success();
    }


    private Result<DrTeamMember> checkPermission(DrTeam drTeam){
        //获取管理员
        List<DrTeamMember> teamManagers = getTeamManagers(drTeam.getId());
//        DrTeamMember teamManager = getTeamManager(drTeam.getId());
        Long ucUserId = UserUtil.getUserId();
        Set<Long> managerUcIds = teamManagers.stream().map(DrTeamMember::getUcMemberId).collect(Collectors.toSet());
        LOGGER.info("校验权限：当前登录人：{}, 团长名称：{}, 团长Id：{}, 管理员managerUcIds：{}", ucUserId, drTeam.getTeamLeaderName(), drTeam.getUcTeamLeaderId(), managerUcIds);

        //当前登录人非管理员非团长时无权限
        if (!Objects.equals(ucUserId, drTeam.getUcTeamLeaderId())){

            //当前登录人已不再团队中
            List<DrTeamMember> drTeamMembers = getDrTeamMembers(drTeam);
            if (CollUtil.isEmpty(drTeamMembers)){
                LOGGER.error("userId:{}, 当前登录人已不再团队中，无权限处理", ucUserId);
                return Result.failed(DoctorTeamResultEnum.YOU_NOT_EXIST, 1, Arrays.asList(Result.POPUP_I_GET_IT));
            }

            // 是否是管理员（多个）
            List<DrTeamMember> currentPermission = teamManagers.stream().filter(manager -> Objects.equals(ucUserId, manager.getUcMemberId())).collect(Collectors.toList());
            if (CollectionUtil.isEmpty(currentPermission)) {
                LOGGER.error("userId:{}, 当前登录人非管理员，无权限处理", ucUserId);
                return Result.failed(DoctorTeamResultEnum.NO_PERMISSION, 1, Arrays.asList(Result.POPUP_I_GET_IT));
            }
            return Result.success(currentPermission.get(0));

//            if (Objects.isNull(teamManager)){
//                LOGGER.error("userId:{}, 当前团队已无管理员，无权限处理", ucUserId);
//                return Result.failed(DoctorTeamResultEnum.NO_PERMISSION, 1, Arrays.asList(Result.POPUP_I_GET_IT));
//            }
//            if (!Objects.equals(ucUserId, teamManager.getUcMemberId())){
//                LOGGER.error("userId:{}, 当前登录人非管理员，无权限处理", ucUserId);
//                return Result.failed(DoctorTeamResultEnum.NO_PERMISSION, 1, Arrays.asList(Result.POPUP_I_GET_IT));
//            }
        }
        return Result.success((DrTeamMember) null);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> setManager(Integer action, Long memberId, Long teamId, Integer override) throws BusinessException {

        DrTeam drTeam = drTeamMapper.selectById(teamId);
        if (Objects.isNull(drTeam)){
            return Result.failed(DoctorTeamResultEnum.TEAM_NOT_EXIST, 1, Arrays.asList(Result.POPUP_I_GET_IT));
        }


        //获取操作管理员
        LambdaQueryWrapper<DrTeamMember> memberQueryWrapper =   Wrappers.<DrTeamMember>lambdaQuery()
                .eq(DrTeamMember::getTeamId, teamId)
                .eq(DrTeamMember::getMemberId, memberId)
                .eq(DrTeamMember::getExitFlag, false)
                .eq(DrTeamMember::getDeleteFlag, false)
                .eq(DrTeamMember::getIsDeleted, false)
                .last("limit 1");
        DrTeamMember newManager = drTeamMemberMapper.selectOne(memberQueryWrapper);
        if (Objects.isNull(newManager)){
            log.error("当前成员已不在团队, id:{}, teamId:{}", memberId, teamId);
            return Result.failed(DoctorTeamResultEnum.MEMBER_NOT_EXIST, 1, Arrays.asList(Result.POPUP_I_GET_IT));
        }

        //设置管理员
        if (action == 1){
            return addManger(teamId, override, newManager, drTeam);
        }
        //取消管理员
       return cancelManager(newManager, drTeam);
    }


    private Result addManger(Long teamId, Integer override, DrTeamMember newManager, DrTeam drTeam){

        // 处理当前成员已是管理员的情况
        if (Objects.equals(newManager.getGroupRole(), DoctorTeamRoleEnum.MANAGER.getCode())) {
            return Result.failed(DoctorTeamResultEnum.SET_MANAGER_OVERRIDE.getCode(), "当前成员已是管理员，无需重复设置");
        }
        if (Objects.equals(newManager.getGroupRole(), DoctorTeamRoleEnum.INSTRUCTOR.getCode())) {
            return Result.failed(DoctorTeamResultEnum.SET_MANAGER_OVERRIDE.getCode(), "不能同时设置为上级专家和管理员");
        }

        // 上限检验
//        DrTeamMember manager = getTeamManager(teamId);
        List<DrTeamMember> teamManagers = getTeamManagers(teamId);
        if (CollectionUtil.isNotEmpty(teamManagers) && teamManagers.size() >= joinTeamConfig.getTeamMaxCountManager()) {
            return Result.failed(DoctorTeamResultEnum.OVER_LIMIT, 1, Arrays.asList(Result.POPUP_OK));
        }

//        if (Objects.nonNull(manager) && Objects.isNull(override)) {
//            return Result.failed(DoctorTeamResultEnum.SET_MANAGER_OVERRIDE);
//        }

//        if (Objects.nonNull(manager) && Objects.nonNull(override) && YesNoEnum.isYes(override)){
//            //取消原管理员
//            cancelManager(manager, drTeam);
//        }

        //设置新管理员
        newManager.setGroupRole(DoctorTeamRoleEnum.MANAGER.getCode());
        drTeamMemberMapper.updateById(newManager);

        //同步IM、发送消息
        //TODO plus
        imDoctorGroupApi.setAdmin(GroupAdminSetDTO.builder()
                .adminName(newManager.getMemberName())
                .adminUserType(newManager.getMemberType())
                .adminUcUserId(newManager.getUcMemberId())
                .adminUserId(newManager.getMemberId())
                .groupId(drTeam.getGroupId())
                .leaderId(drTeam.getTeamLeaderId())
                .leaderUcId(drTeam.getUcTeamLeaderId())
                .leaderName(drTeam.getTeamLeaderName())
                .noticeHeadUrl(newManager.getMemberHeadUrl())
                //8-设置管理员 9-取消管理员
                .eventType(8).build());
        return Result.success();
    }


    private Result cancelManager(DrTeamMember admin, DrTeam drTeam){
        admin.setGroupRole(DoctorTeamRoleEnum.MEMBER.getCode());
        drTeamMemberMapper.updateById(admin);
        //同步IM、发送消息
        imDoctorGroupApi.setAdmin(GroupAdminSetDTO.builder()
                .adminName(admin.getMemberName())
                .adminUserType(admin.getMemberType())
                .adminUcUserId(admin.getUcMemberId())
                .adminUserId(admin.getMemberId())
                .groupId(drTeam.getGroupId())
                .leaderId(drTeam.getTeamLeaderId())
                .leaderUcId(drTeam.getUcTeamLeaderId())
                .leaderName(drTeam.getTeamLeaderName())
                .noticeHeadUrl(admin.getMemberHeadUrl())
                //8-设置管理员 9-取消管理员
                .eventType(9).build());
        return Result.success();
    }

    private DrTeamMember getTeamManager(Long teamId){
        LambdaQueryWrapper<DrTeamMember> managerQueryWrapper =   Wrappers.<DrTeamMember>lambdaQuery()
                .eq(DrTeamMember::getTeamId, teamId)
                .eq(DrTeamMember::getGroupRole, DoctorTeamRoleEnum.MANAGER.getCode())
                .eq(DrTeamMember::getExitFlag, false)
                .eq(DrTeamMember::getDeleteFlag, false)
                .eq(DrTeamMember::getIsDeleted, false)
                .last("limit 1");
        return drTeamMemberMapper.selectOne(managerQueryWrapper);
    }

    private List<DrTeamMember> getTeamManagers(Long teamId){
        LambdaQueryWrapper<DrTeamMember> managerQueryWrapper =  Wrappers.<DrTeamMember>lambdaQuery()
                .eq(DrTeamMember::getTeamId, teamId)
                .eq(DrTeamMember::getGroupRole, DoctorTeamRoleEnum.MANAGER.getCode())
                .eq(DrTeamMember::getExitFlag, false)
                .eq(DrTeamMember::getDeleteFlag, false)
                .eq(DrTeamMember::getIsDeleted, false);
        return drTeamMemberMapper.selectList(managerQueryWrapper);
    }

    private List<DrTeamMember> getDrTeamMembers(DrTeam team) {
        //校验当前登录人是否在群里
        LambdaQueryWrapper<DrTeamMember> checkQuery = Wrappers.<DrTeamMember>lambdaQuery()
                .eq(DrTeamMember::getUcMemberId, UserUtil.getUserId())
                .eq(DrTeamMember::getTeamId, team.getId())
                .eq(DrTeamMember::getExitFlag, false)
                .eq(DrTeamMember::getDeleteFlag, false)
                .eq(DrTeamMember::getIsDeleted, false);
        return drTeamMemberMapper.selectList(checkQuery);
    }

    /**
     * 团员变化时候 团队更新
     *
     * @param memberId
     * @param teamId
     */
    private String updateTeam(Long teamId, Long memberId, Integer userType) {
        QueryWrapper<DrTeamMember> drTeamMQuery = new QueryWrapper<>();
        drTeamMQuery.eq("member_id", memberId);
        drTeamMQuery.eq("member_type", userType);
        drTeamMQuery.eq("team_id", teamId);
        drTeamMQuery.eq("exit_flag", false);
        drTeamMQuery.eq("delete_flag", false);
        drTeamMQuery.eq("is_deleted", false);
        DrTeamMember drTeamMember = drTeamMemberMapper.selectOne(drTeamMQuery);

        if (Objects.isNull(drTeamMember)){
            return null;
        }

        DrTeamMember teamMember = new DrTeamMember();
        teamMember.setId(drTeamMember.getId());
        teamMember.setExitFlag(1);
        teamMember.setExitTime(new Date());
        teamMember.setDeleteFlag(1);
        drTeamMemberMapper.updateById(teamMember);
        return drTeamMember.getMemberHeadUrl();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleApply(Integer noticeId, Integer result, String groupId, Integer type, Long userId) throws BusinessException {

        Long currentUcUserId = UserUtil.getUserId();
        QueryWrapper<DrTeam> drTeamLeaderQuery = new QueryWrapper<>();
        drTeamLeaderQuery.eq("group_id", groupId);
        drTeamLeaderQuery.eq("dismiss_flag", false);
        DrTeam team = drTeamMapper.selectOne(drTeamLeaderQuery);

        if(Objects.isNull(team)){
            throw new BusinessException(Integer.valueOf(DoctorTeamResultEnum.TEAM_NOT_EXIST.getCode()), DoctorTeamResultEnum.TEAM_NOT_EXIST.getMessage());
        }

        //权限校验
        Result<DrTeamMember> checkPermission = checkPermission(team);
        if (!checkPermission.isSuccess()){
            //非团长、非管理员
            throw new BusinessException(Integer.valueOf(DoctorTeamResultEnum.NO_PERMISSION.getCode()), DoctorTeamResultEnum.NO_PERMISSION.getMessage());
        }

        //校验是否加入过团队
        //获取审批人信息
        GroupNoticeVO groupNoticeVO = imDoctorGroupApi.noticeDetail(Long.valueOf(noticeId)).getData();
        if (Objects.isNull(groupNoticeVO)){
            throw new BusinessException(Integer.valueOf(DoctorTeamResultEnum.NOTICE_NOT_EXIST.getCode()), DoctorTeamResultEnum.NOTICE_NOT_EXIST.getMessage());
        }
        Result joinTeamCheck = checkJoinTeam(Long.valueOf(noticeId), groupNoticeVO.getFromUcId(), type, team.getId());
        if(!joinTeamCheck.isSuccess()){
            throw new BusinessException(Integer.valueOf(joinTeamCheck.getCode()), joinTeamCheck.getMsg());
        }

        //如果医生需要校验团员数量50人,医助
        if (type == 1) {
            checkCount(team.getId());
        }else if(type==6) {
            //校验团长和医助是否有绑定关系
            BsUserInfo bsUserInfoByUcId = bsUserInfoDao.getBsUserInfoByUcId(userId);
            if (bsUserInfoByUcId == null) {
                //通知无效
                imDoctorGroupApi.makeNoticeInvalid(Long.valueOf(noticeId));
                throw new BusinessException(-1,"不存在该医助");
            }
            QueryWrapper<BsUserDoctor> memberQueryWrapper = new QueryWrapper<>();
            memberQueryWrapper.eq("doctor_id", team.getTeamLeaderId());
            memberQueryWrapper.eq("business_id", bsUserInfoByUcId.getId());
            memberQueryWrapper.eq("ud_status", 0);
            Integer count = bsUserDoctorMapper.selectCount(memberQueryWrapper);
            if (count < 1) {
                //通知无效
                imDoctorGroupApi.makeNoticeInvalid(Long.valueOf(noticeId));
                throw new BusinessException(-1,"医助已换绑,通知无效");
            }
        }
        DrTeam drTeam = drTeamMapper.selectById(team.getId());
        //开始发申请处理到Im
        log.info("开始发申请处理到Im:{} {} {}:", noticeId, result, team.getHeadImage());

        CommonResponse<AgreeGroupMemberJoinVO> agreeGroupMemberJoinVOCommonResponse
                = imDoctorGroupApi.handleApply(noticeId, result, team.getHeadImage());
        if (!agreeGroupMemberJoinVOCommonResponse.isSuccess()) {
            throw new BusinessException(500, agreeGroupMemberJoinVOCommonResponse.getMsg());
        }
        log.info("同意申请im返回数据:{}", JSON.toJSONString(agreeGroupMemberJoinVOCommonResponse));

        Doctor doctor = null;
        //如果是同意的话还要插入成员拿数据
        if (result == 2) {
            //如果是医生的话,团队成员+1
            if(type==1){
                drTeam.setMemberCount(drTeam.getMemberCount() + 1);
            }
            drTeamMapper.updateById(drTeam);
            AgreeGroupMemberJoinVO data = agreeGroupMemberJoinVOCommonResponse.getData();
            Long memberId = data.getMemberId();
            Integer memberType = data.getMemberType();
            DrTeamMember drTeamMember = new DrTeamMember();
            drTeamMember.setTeamId(team.getId());
            drTeamMember.setChangedAt(new Date());
            drTeamMember.setCreatedAt(new Date());
            drTeamMember.setMemberId(memberId);
            drTeamMember.setGroupRole(1);
            drTeamMember.setJoinTime(new Date());
            drTeamMember.setExitFlag(0);
            if (UserTypeEnum.DOCTOR.getValue().equals(memberType)) {
                doctor = doctorMapper.selectById(memberId);
//                Doctor doctor = doctorDao.get(memberId);
                //只有认证备案的的才能使用团队功能
                if (DoctorConstants.SETTLEMENT_USER_REAL_NAME_STATUS_PASS != doctor.getStatus() || !DoctorConstants.USE_INNER_EXTERNAL.equals(doctor.getRecordStatus())) {
                    throw new BusinessException(ExceptionCodes.NO_RECORD);
                }
                //兼容老数据
                //获取部门名称
                Department department = departmentDao.get(doctor.getDepartmentId());
                //获取医院名称
                Hospital hospital = hospitalDao.get(doctor.getHospitalId());
                //新增成员
                drTeamMember.setDoctorId(doctor.getId());
                drTeamMember.setDoctorName(doctor.getName());
                drTeamMember.setDoctorHeadImg(ConfigUtil.getString("img.file.url") + doctor.getHeadUrl());
                drTeamMember.setDepartmentId(department.getId());
                drTeamMember.setDepartmentName(department.getName());
                drTeamMember.setHospitalId(hospital.getId());
                drTeamMember.setHospitalName(hospital.getName());
                drTeamMember.setTitleId(doctor.getTitleId());
                drTeamMember.setMemberType(UserTypeEnum.DOCTOR.getValue());
                drTeamMember.setUcMemberId(doctor.getUcUserId());
                drTeamMember.setMemberName(doctor.getName());
                drTeamMember.setMemberHeadUrl(ConfigUtil.getString("img.file.url") + doctor.getHeadUrl());
            } else {
                BsUserInfo bsUserInfo = bsUserInfoDao.getBsUserInfoByUcId(memberId);
                drTeamMember.setMemberType(UserTypeEnum.ASSISTANT.getValue());
                drTeamMember.setUcMemberId(bsUserInfo.getUcUserId());
                drTeamMember.setMemberName(bsUserInfo.getUserName());
            }
            drTeamMember.setChangedBy("system");
            drTeamMember.setCreatedBy("system");
            drTeamMemberMapper.insert(drTeamMember);
        }

        if (type == 1 && doctor != null) {
            // 类型为医生时 才处理
            affiliationChangeLogHandler.doHandleRecordDoctorTeamChange(Arrays.asList(doctor.getUcUserId()), null, team.getId(), currentUcUserId, DoctorConstants.TEAM_MEMBER_APPLY);
        }

    }



    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result handleApplyV3(Long noticeId, Integer result, String groupId, Integer type, Long userId) throws BusinessException {

        QueryWrapper<DrTeam> drTeamLeaderQuery = new QueryWrapper<>();
        drTeamLeaderQuery.eq("group_id", groupId);
        drTeamLeaderQuery.eq("dismiss_flag", false);
        DrTeam team = drTeamMapper.selectOne(drTeamLeaderQuery);

        if(Objects.isNull(team)){
            //失效通知
            imDoctorGroupApi.makeNoticeInvalid(noticeId);
            return Result.failed(DoctorTeamResultEnum.TEAM_NOT_EXIST, 1, Arrays.asList(Result.POPUP_I_GET_IT));
        }

        Long currentUcUserId = UserUtil.getUserId();
        if (!Objects.equals(currentUcUserId, team.getUcTeamLeaderId())) {
            List<DrTeamMember> drTeamMembers = getDrTeamMembers(team);
            if (CollectionUtils.isEmpty(drTeamMembers)) {
                //失效通知
                imDoctorGroupApi.makeNoticeInvalid(noticeId);
                return Result.failed(DoctorTeamResultEnum.YOU_NOT_EXIST, 1, Arrays.asList(Result.POPUP_I_GET_IT));
            }
        }

        //权限校验
        Result<DrTeamMember> checkPermission = checkPermission(team);
        if (!checkPermission.isSuccess()){
            //失效通知
            imDoctorGroupApi.makeNoticeInvalid(Long.valueOf(noticeId));
            //非团长、非管理员
            return checkPermission;
        }


        //校验是否加入过团队
        //获取审批人信息
        GroupNoticeVO groupNoticeVO = imDoctorGroupApi.noticeDetail(noticeId).getData();
        if (Objects.isNull(groupNoticeVO)){
            return Result.failed(DoctorTeamResultEnum.NOTICE_NOT_EXIST);
        }

        if (groupNoticeVO.getNoticeStatus() == 2 || groupNoticeVO.getNoticeStatus() == 3){
            return Result.failed(DoctorTeamResultEnum.APPLY_PROCESSED, 1, Arrays.asList(Result.POPUP_I_GET_IT));
        }

        if (groupNoticeVO.getNoticeStatus() == 4){
            return Result.failed(DoctorTeamResultEnum.NOTICE_NOT_EXIST, 1, Arrays.asList(Result.POPUP_I_GET_IT));
        }
        Result joinTeamCheck = checkJoinTeam(noticeId, groupNoticeVO.getFromUcId(), type, team.getId());
        if(!joinTeamCheck.isSuccess()){
            LOGGER.info("userId:{}, 审批异常:{}", currentUcUserId, joinTeamCheck.getMsg());
            return joinTeamCheck;
        }

        //如果医生需要校验团员数量50人,医助
        if (type == 1) {
            checkCount(team.getId());
        }else if(type==6) {
            //校验团长和医助是否有绑定关系
            BsUserInfo bsUserInfoByUcId = bsUserInfoDao.getBsUserInfoByUcId(userId);
            if (bsUserInfoByUcId == null) {
                //通知无效
                imDoctorGroupApi.makeNoticeInvalid(Long.valueOf(noticeId));
                throw new BusinessException(-1,"不存在该医助");
            }
            QueryWrapper<BsUserDoctor> memberQueryWrapper = new QueryWrapper<>();
            memberQueryWrapper.eq("doctor_id", team.getTeamLeaderId());
            memberQueryWrapper.eq("business_id", bsUserInfoByUcId.getId());
            memberQueryWrapper.eq("ud_status", 0);
            Integer count = bsUserDoctorMapper.selectCount(memberQueryWrapper);
            if (count < 1) {
                //通知无效
                imDoctorGroupApi.makeNoticeInvalid(Long.valueOf(noticeId));
                throw new BusinessException(-1,"医助已换绑,通知无效");
            }
        }
        DrTeam drTeam = drTeamMapper.selectById(team.getId());
        //开始发申请处理到Im
        log.info("开始发申请处理到Im:{} {} {}:", noticeId, result, team.getHeadImage());

        CommonResponse<AgreeGroupMemberJoinVO> agreeGroupMemberJoinVOCommonResponse
                = imDoctorGroupApi.handleApply(noticeId.intValue(), result, team.getHeadImage());
        if (!agreeGroupMemberJoinVOCommonResponse.isSuccess()) {
            throw new BusinessException(500, agreeGroupMemberJoinVOCommonResponse.getMsg());
        }
        log.info("同意申请im返回数据:{}", JSON.toJSONString(agreeGroupMemberJoinVOCommonResponse));

        Doctor doctor = null;
        //如果是同意的话还要插入成员拿数据
        if (result == 2) {
            //如果是医生的话,团队成员+1
            if(type==1){
                drTeam.setMemberCount(drTeam.getMemberCount() + 1);
            }
            drTeamMapper.updateById(drTeam);
            AgreeGroupMemberJoinVO data = agreeGroupMemberJoinVOCommonResponse.getData();
            Long memberId = data.getMemberId();
            Integer memberType = data.getMemberType();
            DrTeamMember drTeamMember = new DrTeamMember();
            drTeamMember.setTeamId(team.getId());
            drTeamMember.setChangedAt(new Date());
            drTeamMember.setCreatedAt(new Date());
            drTeamMember.setMemberId(memberId);
            drTeamMember.setGroupRole(1);
            drTeamMember.setJoinTime(new Date());
            drTeamMember.setExitFlag(0);
            if (UserTypeEnum.DOCTOR.getValue().equals(memberType)) {
                doctor = doctorMapper.selectById(memberId);
//                Doctor doctor = doctorDao.get(memberId);
                //只有认证备案的的才能使用团队功能
                if (DoctorConstants.SETTLEMENT_USER_REAL_NAME_STATUS_PASS != doctor.getStatus() || !DoctorConstants.USE_INNER_EXTERNAL.equals(doctor.getRecordStatus())) {
                    throw new BusinessException(ExceptionCodes.NO_RECORD);
                }
                //兼容老数据
                //获取部门名称
                Department department = departmentDao.get(doctor.getDepartmentId());
                //获取医院名称
                Hospital hospital = hospitalDao.get(doctor.getHospitalId());
                //新增成员
                drTeamMember.setDoctorId(doctor.getId());
                drTeamMember.setDoctorName(doctor.getName());
                drTeamMember.setDoctorHeadImg(ConfigUtil.getString("img.file.url") + doctor.getHeadUrl());
                drTeamMember.setDepartmentId(department.getId());
                drTeamMember.setDepartmentName(department.getName());
                drTeamMember.setHospitalId(hospital.getId());
                drTeamMember.setHospitalName(hospital.getName());
                drTeamMember.setTitleId(doctor.getTitleId());
                drTeamMember.setMemberType(UserTypeEnum.DOCTOR.getValue());
                drTeamMember.setUcMemberId(doctor.getUcUserId());
                drTeamMember.setMemberName(doctor.getName());
                drTeamMember.setMemberHeadUrl(ConfigUtil.getString("img.file.url") + doctor.getHeadUrl());
            } else {
                BsUserInfo bsUserInfo = bsUserInfoDao.getBsUserInfoByUcId(memberId);
                drTeamMember.setMemberType(UserTypeEnum.ASSISTANT.getValue());
                drTeamMember.setUcMemberId(bsUserInfo.getUcUserId());
                drTeamMember.setMemberName(bsUserInfo.getUserName());
            }
            drTeamMember.setChangedBy("system");
            drTeamMember.setCreatedBy("system");
            drTeamMemberMapper.insert(drTeamMember);
        }

        if (type == 1 && doctor != null) {
            // 类型为医生时 才处理
            affiliationChangeLogHandler.doHandleRecordDoctorTeamChange(Arrays.asList(doctor.getUcUserId()), null, team.getId(), currentUcUserId, DoctorConstants.TEAM_MEMBER_APPLY_PASS);
        }
        return Result.success();
    }

    private Result checkJoinTeam(Long noticeId,  Long fromUcId, Integer type, Long teamId) {

        LambdaQueryWrapper<DrTeamMember> memberQueryWrapper =   Wrappers.<DrTeamMember>lambdaQuery()
                .eq(DrTeamMember::getUcMemberId, fromUcId)
                .eq(DrTeamMember::getMemberType, type)
                .eq(DrTeamMember::getExitFlag, false)
                .eq(DrTeamMember::getDeleteFlag, false)
                .eq(DrTeamMember::getIsDeleted, false);
        List<DrTeamMember> drTeamMemberList = drTeamMemberMapper.selectList(memberQueryWrapper);
        if (!CollectionUtils.isEmpty(drTeamMemberList)){
            List<Long> teamIds = drTeamMemberList.stream().map(DrTeamMember::getTeamId).collect(Collectors.toList());
            if (teamIds.contains(teamId)){
                //更新通知
                imDoctorGroupApi.updateNoticeStatus(noticeId, 2);
                return Result.failed(DoctorTeamResultEnum.APPLY_PROCESSED, 1, Arrays.asList(Result.POPUP_I_GET_IT));
            }
            //医生仅可加入一个团队
            if (Objects.equals(type, UserTypeEnum.DOCTOR.getValue())){
                //失效通知
                imDoctorGroupApi.makeNoticeInvalid(noticeId);
                return Result.failed(DoctorTeamResultEnum.APPLY_JOIN_OTHER_TEAM, 1, Arrays.asList(Result.POPUP_I_GET_IT));
            }
        }
        return Result.success();
    }

    /**
     * 校验团员数量
     *
     * @param teamId
     * @throws BusinessException
     */
    private void checkCount(Long teamId) throws BusinessException {
        //校验团队上限50人
        QueryWrapper<DrTeamMember> drTeamQuery = new QueryWrapper<>();
        drTeamQuery.eq("is_deleted", false);
        drTeamQuery.eq("member_type", UserTypeEnum.DOCTOR.getLongValue());
        drTeamQuery.eq("team_id", teamId);
        drTeamQuery.eq("exit_flag", false);
        drTeamQuery.eq("delete_flag", false);
        List<DrTeamMember> drTeamMember = drTeamMemberMapper.selectList(drTeamQuery);
        log.info("团队人员数:{}", drTeamMember.size());
        if (drTeamMember.size() >= teamMemberLimit) {
            throw new BusinessException(ExceptionCodes.MEMBER_LIMIT);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void dismissTeam(Long doctorId, Long teamId) throws BusinessException {
        DrTeam team = drTeamMapper.selectById(teamId);
        team.setDismissFlag(true);
        team.setChangedAt(new Date());
        drTeamMapper.updateById(team);
        //团员状态批量设置退团
        QueryWrapper<DrTeamMember> drTeamQuery = new QueryWrapper<>();
        drTeamQuery.eq("is_deleted", false);
        drTeamQuery.eq("team_id", teamId);
        drTeamQuery.eq("exit_flag", false);
        drTeamQuery.eq("delete_flag", false);
        List<DrTeamMember> drTeamMembers = drTeamMemberMapper.selectList(drTeamQuery);
        if(!CollectionUtils.isEmpty(drTeamMembers)){
            for (DrTeamMember drTeamMember : drTeamMembers) {
                drTeamMember.setExitFlag(1);
                drTeamMember.setExitTime(new Date());
            }
            drTeamImpl.updateBatchById(drTeamMembers);
        }

        //组装数据发送im通知到其他服务
        Doctor doctor = doctorMapper.selectById(doctorId);
//        Doctor doctor = doctorDao.get(doctorId);
        GroupOperateRecordDTO groupOperateRecordDTO = new GroupOperateRecordDTO();
        groupOperateRecordDTO.setEventType(7);
        groupOperateRecordDTO.setCreatedUserId(doctorId);
        groupOperateRecordDTO.setCreatedBy(doctor.getUcUserId());
        groupOperateRecordDTO.setNoticeHeadUrl(team.getHeadImage());
        groupOperateRecordDTO.setCreatedUserType(UserTypeEnum.DOCTOR.getValue());
        groupOperateRecordDTO.setGroupId(team.getGroupId());
        groupOperateRecordDTO.setCreatedUsername(doctor.getName());
        groupOperateRecordDTO.setTeamId(teamId);
        log.info("医生发送消息到im,参数:{}", JSON.toJSONString(groupOperateRecordDTO));
        CommonResponse<Void> voidCommonResponse = imDoctorGroupApi.dismissGroup(groupOperateRecordDTO);
        if (!voidCommonResponse.isSuccess()) {
            throw new BusinessException(500, voidCommonResponse.getMsg());
        }

        // 过滤出需要处理的医生ucUserIds  需要加上团长
        List<Long> ucDoctorIds = drTeamMembers.stream().filter(i -> i.getMemberType().equals(UserTypeEnum.DOCTOR.getValue())).map(DrTeamMember::getUcMemberId).collect(Collectors.toList());
        ucDoctorIds.add(team.getUcTeamLeaderId());
        if (CollectionUtil.isNotEmpty(ucDoctorIds)) {
            affiliationChangeLogHandler.doHandleRecordDoctorTeamChange(null, ucDoctorIds, teamId, groupOperateRecordDTO.getCreatedBy(), DoctorConstants.TEAM_DISMISS);
        }
    }

    @Override
    public PageResult<GroupNoticeVO> pageMyNotice(Long ucUserId, Integer userType, Integer current, Integer size) {
        CommonResponse<PageResult<GroupNoticeVO>> pageResultCommonResponse = imDoctorGroupApi.pageMyNotice(current, size, userType, ucUserId);
        return pageResultCommonResponse.getData();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void exitGroup(Long memberId, Long teamId, Integer memberType) throws BusinessException {
        //更新团员数据
        DrTeam drTeam = drTeamMapper.selectById(teamId);
        drTeam.setMemberCount(drTeam.getMemberCount() - 1);
        if(UserTypeEnum.DOCTOR.getLongValue().equals(memberType)){
            drTeamMapper.updateById(drTeam);
        }
        //更新团员状态,返回成员头像
        String headUrl = updateTeam(teamId, memberId, memberType);
        if (Objects.isNull(headUrl)){
            throw new BusinessException(Integer.valueOf(DoctorTeamResultEnum.MEMBER_NOT_EXIST.getCode()), DoctorTeamResultEnum.MEMBER_NOT_EXIST.getMessage());
        }
        GroupOperateRecordDTO groupOperateRecordDTO = new GroupOperateRecordDTO();
        groupOperateRecordDTO.setGroupId(drTeam.getGroupId());
        //团员头像
        groupOperateRecordDTO.setNoticeHeadUrl(headUrl);
        groupOperateRecordDTO.setCreatedUserId(memberId);
        groupOperateRecordDTO.setEventType(6);
        //设置 退群idm参数
        if (UserTypeEnum.DOCTOR.getValue().equals(memberType)) {
            Doctor doctor = doctorMapper.selectById(memberId);
//            Doctor doctor = doctorDao.get(memberId);
            groupOperateRecordDTO.setCreatedBy(doctor.getUcUserId());
            groupOperateRecordDTO.setCreatedUserType(UserTypeEnum.DOCTOR.getValue());
            groupOperateRecordDTO.setCreatedUsername(doctor.getName());
        }
        if (UserTypeEnum.ASSISTANT.getValue().equals(memberType)) {
            BsUserInfo bsUserInfo = bsUserInfoDao.getBsUserInfoByUcId(memberId);
            groupOperateRecordDTO.setCreatedBy(bsUserInfo.getUcUserId());
            groupOperateRecordDTO.setCreatedUserType(UserTypeEnum.ASSISTANT.getValue());
            groupOperateRecordDTO.setCreatedUsername(bsUserInfo.getUserName());
        }
        log.info("主动退群参数:{}", JSON.toJSONString(groupOperateRecordDTO));
        CommonResponse<Void> voidCommonResponse = imDoctorGroupApi.exitGroup(groupOperateRecordDTO);
        if (!voidCommonResponse.isSuccess()) {
            throw new BusinessException(500, voidCommonResponse.getMsg());
        }

    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result exitGroupV3(Long memberId, Long teamId, Integer memberType) throws BusinessException{
        //更新团员数据
        DrTeam drTeam = drTeamMapper.selectById(teamId);
        drTeam.setMemberCount(drTeam.getMemberCount() - 1);
        if(UserTypeEnum.DOCTOR.getLongValue().equals(memberType)){
            drTeamMapper.updateById(drTeam);
        }
        //更新团员状态,返回成员头像
        String headUrl = updateTeam(teamId, memberId, memberType);
        if (Objects.isNull(headUrl)){
            return Result.failed(DoctorTeamResultEnum.YOU_NOT_IN_TEAM, 1, Arrays.asList(Result.POPUP_I_GET_IT));
        }
        GroupOperateRecordDTO groupOperateRecordDTO = new GroupOperateRecordDTO();
        groupOperateRecordDTO.setGroupId(drTeam.getGroupId());
        //团员头像
        groupOperateRecordDTO.setNoticeHeadUrl(headUrl);
        groupOperateRecordDTO.setCreatedUserId(memberId);
        groupOperateRecordDTO.setEventType(6);
        //设置 退群idm参数
        Doctor doctor = null;
        if (UserTypeEnum.DOCTOR.getValue().equals(memberType)) {
            doctor = doctorMapper.selectById(memberId);
//            Doctor doctor = doctorDao.get(memberId);
            groupOperateRecordDTO.setCreatedBy(doctor.getUcUserId());
            groupOperateRecordDTO.setCreatedUserType(UserTypeEnum.DOCTOR.getValue());
            groupOperateRecordDTO.setCreatedUsername(doctor.getName());
        }
        if (UserTypeEnum.ASSISTANT.getValue().equals(memberType)) {
            BsUserInfo bsUserInfo = bsUserInfoDao.getBsUserInfoByUcId(memberId);
            groupOperateRecordDTO.setCreatedBy(bsUserInfo.getUcUserId());
            groupOperateRecordDTO.setCreatedUserType(UserTypeEnum.ASSISTANT.getValue());
            groupOperateRecordDTO.setCreatedUsername(bsUserInfo.getUserName());
        }
        log.info("主动退群参数:{}", JSON.toJSONString(groupOperateRecordDTO));
        CommonResponse<Void> voidCommonResponse = imDoctorGroupApi.exitGroup(groupOperateRecordDTO);
        if (!voidCommonResponse.isSuccess()) {
//            throw new BusinessException(500, voidCommonResponse.getMsg());
            return Result.failed(DoctorTeamResultEnum.YOU_NOT_IN_TEAM, 1, Arrays.asList(Result.POPUP_I_GET_IT));
        }

        // 医生退团时
        if (UserTypeEnum.DOCTOR.getValue().equals(memberType) && doctor != null) {
            affiliationChangeLogHandler.doHandleRecordDoctorTeamChange(null, Arrays.asList(doctor.getUcUserId()), teamId, groupOperateRecordDTO.getCreatedBy(), DoctorConstants.TEAM_MEMBER_QUIT);
        }
        return Result.success();
    }

    @Override
    public DrTeamNoReadCountVO unReadMessageCount(Long doctorId) {
        Doctor doctor = doctorMapper.selectById(doctorId);
//        Doctor doctor = doctorDao.get(doctorId);
        CommonResponse<Integer> integerCommonResponse = imDoctorGroupApi.countMyUnreadNotice(1, doctor.getUcUserId());
        log.info("未读消息返回参数:{}", integerCommonResponse);
        QueryWrapper<DrTeam> drTeamMQuery = new QueryWrapper<>();
        drTeamMQuery.eq("team_leader_id", doctorId);
        drTeamMQuery.eq("dismiss_flag", false);
        drTeamMQuery.eq("is_deleted", false);
        drTeamMQuery.eq("delete_flag", false);
        DrTeam drTeam = drTeamMapper.selectOne(drTeamMQuery);
        //获取自己加入的团id
        DrTeam team = drTeamMapper.selectByUserId(doctorId, null, UserTypeEnum.DOCTOR.getLongValue());
        DrTeamNoReadCountVO drTeamNoReadCountVO = new DrTeamNoReadCountVO();
        if (drTeam != null) {
            drTeamNoReadCountVO.setOwnGroupId(drTeam.getGroupId());
        }
        if (team != null) {
            drTeamNoReadCountVO.setJoinGroupId(team.getGroupId());
        }
        drTeamNoReadCountVO.setNoReadCount(integerCommonResponse.getData().longValue());

        return drTeamNoReadCountVO;
    }

    @Override
    public List<DrTeamDataVO> teamDataDoctorList(Long teamId, Integer datatype, Integer type) {
        //获取本月
        String month ="";
        if (type != null && type == 1) {
            month = DateUtil.getMonth();
        }
        if (type != null && type == 2) {
            month = DateUtil.getLastMonth();
        }
        List<DrTeamDataVO> list = dataAnalyMapper.teamDataDoctorList(teamId, datatype, month, type);
        return list;
    }


    /**
     * 加团逻辑校验
     *
     * @param memberId
     * @param teamId
     * @param teamVO
     */
    private DrTeamVO validate(Long memberId, String teamId, DrTeamVO teamVO, Integer type) throws BusinessException {
        //校验二维码是否正确
        if (null == teamId) {
            throw new BusinessException(ExceptionCodes.QR_ENABLED);
        }
        //字符串形式的二维码报空
        try {
            Long.valueOf(teamId);
        } catch (Exception e) {
            throw new BusinessException(ExceptionCodes.QR_ENABLED);
        }
        DrTeam team = drTeamMapper.selectById(teamId);
        if (null == team) {
            throw new BusinessException(ExceptionCodes.QR_ENABLED);
        }
        //团队已经解散
        if (team.getDismissFlag().equals(true)) {
            throw new BusinessException(ExceptionCodes.TEAM_DISMISS);
        }
        //type 1是医生的校验 6是医助的校验
        if (UserTypeEnum.DOCTOR.getValue().equals(type)) {
            //判断是否自己的团队
            if (memberId.equals(team.getTeamLeaderId())) {
                //自己的团队返回1
                teamVO.setStatus(1);
                return teamVO;
            }
            //判断是否加入其他团队
            Integer count = drTeamMapper.judgeIsJoin(memberId, teamId);
            if (count > 0) {
                //获取加入的团队的团长名称
                String leaderName = drTeamMapper.getLeaderName(memberId, teamId);
                String message = "你已加入%s的团队，无法重复申请";
                if (StringUtils.isNotBlank(message)){
                    message = String.format(message, leaderName);
                }
                throw new BusinessException(13011413, message);
            }
            //校验团队上限50人
            QueryWrapper<DrTeamMember> drTeamQuery = new QueryWrapper<>();
            drTeamQuery.eq("is_deleted", false);
            drTeamQuery.eq("member_type", UserTypeEnum.DOCTOR.getLongValue());
            drTeamQuery.eq("team_id", teamId);
            drTeamQuery.eq("exit_flag", false);
            drTeamQuery.eq("delete_flag", false);
            Integer integer = drTeamMemberMapper.selectCount(drTeamQuery);
            log.info("团队人员数:{}", integer);
            if (integer >= teamMemberLimit) {
                throw new BusinessException(ExceptionCodes.MEMBER_LIMIT);
            }
        }
        //校验医助绑定
        if (UserTypeEnum.ASSISTANT.getValue().equals(type)) {
            //校验团长和医助是否有绑定关系
            BsUserInfo bsUserInfoByUcId = bsUserInfoDao.getBsUserInfoByUcId(memberId);
            QueryWrapper<BsUserDoctor> memberQueryWrapper = new QueryWrapper<>();
            memberQueryWrapper.eq("doctor_id", team.getTeamLeaderId());
            memberQueryWrapper.eq("business_id", bsUserInfoByUcId.getId());
            memberQueryWrapper.eq("ud_status", 0);
            Integer count = bsUserDoctorMapper.selectCount(memberQueryWrapper);
            if (count < 1) {
                throw new BusinessException(ExceptionCodes.NO_BIND);
            }
        }
        //判断是否自己加入的团的
        QueryWrapper<DrTeamMember> memberQueryWrapper = new QueryWrapper<>();
        memberQueryWrapper.eq("member_id", memberId);
        memberQueryWrapper.eq("team_id", teamId);
        memberQueryWrapper.eq("exit_flag", false);
        memberQueryWrapper.eq("delete_flag", 0);
        List<DrTeamMember> drTeamMemberList = drTeamMemberMapper.selectList(memberQueryWrapper);
        if (!CollectionUtils.isEmpty(drTeamMemberList)) {
            //自己加入的团队返回2
            teamVO.setStatus(2);
            return teamVO;
        }


        return teamVO;
    }



    //暂时不用
    private Result<DrTeamVO> validateV3(Long memberId, String teamId, DrTeamVO teamVO, Integer type) throws BusinessException {
        //校验二维码是否正确
        if (null == teamId) {
            return Result.failed(DoctorTeamResultEnum.QR_ENABLED, 1, Arrays.asList(Result.POPUP_I_GET_IT));
        }
        //字符串形式的二维码报空
        try {
            Long.valueOf(teamId);
        } catch (Exception e) {
            return Result.failed(DoctorTeamResultEnum.QR_ENABLED, 1, Arrays.asList(Result.POPUP_I_GET_IT));
        }
        DrTeam team = drTeamMapper.selectById(teamId);
        if (null == team) {
            return Result.failed(DoctorTeamResultEnum.QR_ENABLED, 1, Arrays.asList(Result.POPUP_I_GET_IT));
        }
        //团队已经解散
        if (team.getDismissFlag().equals(true)) {
            return Result.failed(DoctorTeamResultEnum.TEAM_NOT_EXIST, 1, Arrays.asList(Result.POPUP_I_GET_IT));
        }
        //type 1是医生的校验 6是医助的校验
        if (UserTypeEnum.DOCTOR.getValue().equals(type)) {
            //判断是否自己的团队
            if (memberId.equals(team.getTeamLeaderId())) {
                //自己的团队返回1
                teamVO.setStatus(1);
                return Result.success(teamVO);
            }
            //判断是否加入其他团队
            Integer count = drTeamMapper.judgeIsJoin(memberId, teamId);
            if (count > 0) {
                //重复加入
                return Result.failed(DoctorTeamResultEnum.QR_ENABLED);
            }
            //校验团队上限50人
            QueryWrapper<DrTeamMember> drTeamQuery = new QueryWrapper<>();
            drTeamQuery.eq("is_deleted", false);
            drTeamQuery.eq("member_type", UserTypeEnum.DOCTOR.getLongValue());
            drTeamQuery.eq("team_id", teamId);
            drTeamQuery.eq("exit_flag", false);
            drTeamQuery.eq("delete_flag", false);
            Integer integer = drTeamMemberMapper.selectCount(drTeamQuery);
            log.info("团队人员数:{}", integer);
            if (integer >= teamMemberLimit) {
                throw new BusinessException(ExceptionCodes.MEMBER_LIMIT);
            }
        }
        //校验医助绑定
        if (UserTypeEnum.ASSISTANT.getValue().equals(type)) {
            //校验团长和医助是否有绑定关系
            BsUserInfo bsUserInfoByUcId = bsUserInfoDao.getBsUserInfoByUcId(memberId);
            QueryWrapper<BsUserDoctor> memberQueryWrapper = new QueryWrapper<>();
            memberQueryWrapper.eq("doctor_id", team.getTeamLeaderId());
            memberQueryWrapper.eq("business_id", bsUserInfoByUcId.getId());
            memberQueryWrapper.eq("ud_status", 0);
            Integer count = bsUserDoctorMapper.selectCount(memberQueryWrapper);
            if (count < 1) {
                throw new BusinessException(ExceptionCodes.NO_BIND);
            }
        }
        //判断是否自己加入的团的
        QueryWrapper<DrTeamMember> memberQueryWrapper = new QueryWrapper<>();
        memberQueryWrapper.eq("member_id", memberId);
        memberQueryWrapper.eq("team_id", teamId);
        memberQueryWrapper.eq("exit_flag", false);
        memberQueryWrapper.eq("delete_flag", 0);
        List<DrTeamMember> drTeamMemberList = drTeamMemberMapper.selectList(memberQueryWrapper);
        if (!CollectionUtils.isEmpty(drTeamMemberList)) {
            //自己加入的团队返回2
            teamVO.setStatus(2);
            return Result.success(teamVO);
        }
        return Result.success(teamVO);
    }

    @Override
    public List getBdTeamIds(Long memberId, List<Long> doctorIds) {
        return drTeamMemberMapper.selectTeamIdByUserIdAndDoctorIds(doctorIds, memberId);
    }

    @Override
    public void makeNoticeReadByIds(List<Long> noticeIds) {
        imDoctorGroupApi.makeNoticeReadByIds(noticeIds);
    }

    @Override
    public void makeNoticeAllRead() {
        imDoctorGroupApi.makeNoticeReadByUcUserId(UserUtil.getIdentityType(), UserUtil.getUserId());
    }


    @Override
    public List<AssistantDrTeamVO> getMyDoctorTeamList(Long userId, AssistantDrTeamDTO assistantDrTeamDTO) {
        List<AssistantDrTeamVO> vos = new ArrayList<>();
        // 查询我关联的所有的医生
        BsUserInfo bsUserInfo = bsUserInfoDao.getBsUserInfoByUcId(userId);
        if (bsUserInfo != null) {
            List<Long> doctorIds = bsUserDoctorMapper.getMyDoctorIds(bsUserInfo.getId());
            if (!CollectionUtils.isEmpty(doctorIds)) {
                // 查询这些医生创建的团队  加上关键字搜索
                LambdaQueryWrapper<DrTeam> query = Wrappers.<DrTeam>lambdaQuery()
                        .in(DrTeam::getTeamLeaderId, doctorIds)
                        .eq(DrTeam::getDeleteFlag, false)
                        .eq(DrTeam::getDismissFlag, false)
                        .eq(DrTeam::getIsDeleted, false);
                if (assistantDrTeamDTO != null && StringUtils.isNotEmpty(assistantDrTeamDTO.getTeamName())) {
                    query.like(DrTeam::getTeamName, assistantDrTeamDTO.getTeamName());
                }
                List<DrTeam> drTeams = this.list(query);
                // 医助加入了的团队ids
                List<Long> joinTeamIds = new ArrayList<>();
                // 申请中的群组ids
                List<String> applyingGroupIds = new ArrayList<>();
                if (!CollectionUtils.isEmpty(drTeams)) {
                    // 查询加入的群组
                    List<Long> teamIds = drTeams.stream().map(DrTeam::getId).collect(Collectors.toList());
                    List<DrTeamMember> joinTeams = drTeamMemberService.list(Wrappers.<DrTeamMember>lambdaQuery()
                            .in(DrTeamMember::getTeamId, teamIds)
                            .eq(DrTeamMember::getMemberType, GroupMemberContant.ASSISTANT)
                            .eq(DrTeamMember::getExitFlag, 0)
                            .eq(DrTeamMember::getDeleteFlag, false));
                    joinTeamIds = joinTeams.stream().map(DrTeamMember::getTeamId).collect(Collectors.toList());

                    // 查询申请中的团队
                    CommonResponse<List<String>> response = imDoctorGroupApi.getAppliedGroupIds(userId, GroupMemberContant.ASSISTANT);
                    if (response.isSuccess() && !CollectionUtils.isEmpty(response.getData())) {
                        applyingGroupIds = response.getData();
                    }
                }

                for (DrTeam drTeam : drTeams) {
                    AssistantDrTeamVO vo = new AssistantDrTeamVO();
                    Doctor doctor = doctorMapper.selectById(drTeam.getTeamLeaderId());
//                    Doctor doctor = doctorDao.get(drTeam.getTeamLeaderId());
                    vo.setTeamId(drTeam.getId()).setTeamName(drTeam.getTeamName())
                            .setGroupId(drTeam.getGroupId())
                            .setTeamHeadUrl(StrUtil.isEmpty(drTeam.getHeadImage()) ? (doctor == null ? "" : ImageUrlUtil.genFilePath(doctor.getHeadUrl())) : drTeam.getHeadImage())
                            .setTeamLeaderId(drTeam.getTeamLeaderId())
                            .setTeamLeaderName(drTeam.getTeamLeaderName())
                            .setJoinStatus(joinTeamIds.contains(drTeam.getId())
                                    ? 1 : (applyingGroupIds.contains(drTeam.getGroupId()) ? 2 : 3));
                    vos.add(vo);
                }
            }
        }
        return vos;
    }

    @Override
    public List<AssistantDrTeamVO> getMyTeamList(Long userId, AssistantDrTeamDTO assistantDrTeamDTO) {
        List<AssistantDrTeamVO> vos = new ArrayList<>();
        // 查询我关联的所有的医生
        BsUserInfo bsUserInfo = bsUserInfoDao.getBsUserInfoByUcId(userId);
        if (bsUserInfo != null) {
            List<Long> doctorIds = bsUserDoctorMapper.getMyDoctorIds(bsUserInfo.getId());
            if (!CollectionUtils.isEmpty(doctorIds)) {
                // 查询这些医生创建的团队  加上关键字搜索
                LambdaQueryWrapper<DrTeam> query = Wrappers.<DrTeam>lambdaQuery()
                        .in(DrTeam::getTeamLeaderId, doctorIds)
                        .eq(DrTeam::getDeleteFlag, false)
                        .eq(DrTeam::getDismissFlag, false)
                        .eq(DrTeam::getIsDeleted, false);
                if (assistantDrTeamDTO != null && StringUtils.isNotEmpty(assistantDrTeamDTO.getTeamName())) {
                    query.like(DrTeam::getTeamName, assistantDrTeamDTO.getTeamName());
                }
                List<DrTeam> drTeams = this.list(query);

                // 医助加入了的团队ids
                List<Long> joinTeamIds = new ArrayList<>();
                // 申请中的群组ids
                List<String> applyingGroupIds = new ArrayList<>();
                if (!CollectionUtils.isEmpty(drTeams)) {
                    // 查询加入的群组
                    List<Long> teamIds = drTeams.stream().map(DrTeam::getId).collect(Collectors.toList());
                    List<DrTeamMember> joinTeams = drTeamMemberService.list(Wrappers.<DrTeamMember>lambdaQuery()
                            .in(DrTeamMember::getTeamId, teamIds)
                            .eq(DrTeamMember::getMemberType, GroupMemberContant.ASSISTANT)
                            .eq(DrTeamMember::getExitFlag, 0)
                            .eq(DrTeamMember::getDeleteFlag, false));
                    joinTeamIds = joinTeams.stream().map(DrTeamMember::getTeamId).collect(Collectors.toList());

                    // 查询申请中的团队
                    CommonResponse<List<String>> response = imDoctorGroupApi.getAppliedGroupIds(userId, GroupMemberContant.ASSISTANT);
                    if (response.isSuccess() && !CollectionUtils.isEmpty(response.getData())) {
                        applyingGroupIds = response.getData();
                    }
                }

                for (DrTeam drTeam : drTeams) {
                    AssistantDrTeamVO vo = new AssistantDrTeamVO();
                    Doctor doctor = doctorMapper.selectById(drTeam.getTeamLeaderId());
//                    Doctor doctor = doctorDao.get(drTeam.getTeamLeaderId());
                    vo.setTeamId(drTeam.getId()).setTeamName(drTeam.getTeamName())
                            .setGroupId(drTeam.getGroupId())
                            .setTeamHeadUrl(doctor == null ? "" : ImageUrlUtil.genFilePath(doctor.getHeadUrl()))
                            .setTeamLeaderId(drTeam.getTeamLeaderId())
                            .setTeamLeaderName(drTeam.getTeamLeaderName())
                            .setJoinStatus(joinTeamIds.contains(drTeam.getId())
                                    ? 1 : (applyingGroupIds.contains(drTeam.getGroupId()) ? 2 : 3));
                    vos.add(vo);
                }
            }
        }
        if (!CollectionUtils.isEmpty(vos)) {
            if (assistantDrTeamDTO.getApplyTeamType() == 1) {
                vos = vos.stream().filter(e -> e.getJoinStatus() == 1).collect(Collectors.toList());
            } else if (assistantDrTeamDTO.getApplyTeamType() == 2) {
                vos = vos.stream().filter(e -> e.getJoinStatus() == 2 || e.getJoinStatus() == 3).collect(Collectors.toList());
            }
        }
        return vos;
    }

    @Override
    public DrTeamVO joinTeamWithoutApproval(Long memberId, String teamId) throws BusinessException {
        //校验本次扫描是否新客户端版本
        if (!StringUtils.isBlank(teamId)) {
            boolean contains = teamId.contains("teamId");
            if (contains) {
                throw new BusinessException(ExceptionCodes.PT_MANDATORY_UPGRADE);
            }
        }
        DrTeamVO teamVO = new DrTeamVO();
        //逻辑校验
        DrTeamVO validate = validate(memberId, teamId, teamVO, UserTypeEnum.DOCTOR.getValue());
        if (null != validate.getStatus()) {
            return teamVO;
        }
        //团队成员+1
        DrTeam drTeam = drTeamMapper.selectById(teamId);
        drTeam.setMemberCount(drTeam.getMemberCount() + 1);
        drTeamMapper.updateById(drTeam);
        //插入数据做准备
        DrTeamMember drTeamMember = new DrTeamMember();
        drTeamMember.setTeamId(Long.valueOf(teamId));
        drTeamMember.setChangedAt(new Date());
        drTeamMember.setCreatedAt(new Date());
        drTeamMember.setMemberId(memberId);
        drTeamMember.setGroupRole(1);
        drTeamMember.setJoinTime(new Date());
        drTeamMember.setExitFlag(0);
        Doctor doctor = doctorMapper.selectById(memberId);
//        Doctor doctor = doctorDao.get(memberId);
        //只有认证备案的的才能使用团队功能
        if (DoctorConstants.SETTLEMENT_USER_REAL_NAME_STATUS_PASS != doctor.getStatus() || !DoctorConstants.USE_INNER_EXTERNAL.equals(doctor.getRecordStatus())) {
            throw new BusinessException(ExceptionCodes.NO_RECORD);
        }
        //兼容老数据
        //获取部门名称
        Department department = departmentDao.get(doctor.getDepartmentId());
        //获取医院名称
        Hospital hospital = hospitalDao.get(doctor.getHospitalId());
        //新增成员
        drTeamMember.setDoctorId(doctor.getId());
        drTeamMember.setDoctorName(doctor.getName());
        drTeamMember.setDoctorHeadImg(ConfigUtil.getString("img.file.url") + doctor.getHeadUrl());
        drTeamMember.setDepartmentId(department.getId());
        drTeamMember.setDepartmentName(department.getName());
        drTeamMember.setHospitalId(hospital.getId());
        drTeamMember.setHospitalName(hospital.getName());
        drTeamMember.setTitleId(doctor.getTitleId());
        drTeamMember.setMemberType(UserTypeEnum.DOCTOR.getValue());
        drTeamMember.setUcMemberId(doctor.getUcUserId());
        drTeamMember.setMemberName(doctor.getName());
        drTeamMember.setMemberHeadUrl(ConfigUtil.getString("img.file.url") + doctor.getHeadUrl());
        drTeamMember.setChangedBy(memberId.toString());
        drTeamMember.setCreatedBy(memberId.toString());
        drTeamMemberMapper.insert(drTeamMember);

       //发送im 添加群聊
        GroupMemberDTO groupMemberDTO = new GroupMemberDTO();
        groupMemberDTO.setIdentityType(1);
        groupMemberDTO.setHeadUrl(ConfigUtil.getString("img.file.url") + doctor.getHeadUrl());
        groupMemberDTO.setGroupRole(1);
        groupMemberDTO.setGroupId(drTeam.getGroupId());
        groupMemberDTO.setOldUserId(doctor.getId());
        groupMemberDTO.setUserId(doctor.getUcUserId());
        groupMemberDTO.setUsername(doctor.getName());
        log.info("无需审批入团入参:{}",groupMemberDTO);
        CommonResponse<Void> voidCommonResponse = imDoctorGroupApi.joinGroupWithoutAgree(groupMemberDTO);
        if(!voidCommonResponse.isSuccess()){
            throw new BusinessException(500,"添加群聊失败");
        }

        affiliationChangeLogHandler.doHandleRecordDoctorTeamChange(Arrays.asList(doctor.getUcUserId()), null, drTeam.getId(), doctor.getUcUserId(), DoctorConstants.TEAM_MEMBER_APPLY_NO_APPROVE);
        return teamVO;
    }


    /**
     * V3改造 参照 joinTeamWithoutApproval
     * @param memberId
     * @param teamId
     * @return
     * @throws BusinessException
     */
    @Override
    public Result<DrTeamVO> joinTeamWithoutApprovalV3(Long memberId, String teamId) throws BusinessException {
        //校验本次扫描是否新客户端版本
        if (!StringUtils.isBlank(teamId)) {
            boolean contains = teamId.contains("teamId");
            if (contains) {
                throw new BusinessException(ExceptionCodes.PT_MANDATORY_UPGRADE);
            }
        }
        DrTeamVO teamVO = new DrTeamVO();
        //逻辑校验
        DrTeamVO validate = validate(memberId, teamId, teamVO, UserTypeEnum.DOCTOR.getValue());

        if (null != validate.getStatus()) {
            return Result.success(teamVO);
        }
        //团队成员+1
        DrTeam drTeam = drTeamMapper.selectById(teamId);
        drTeam.setMemberCount(drTeam.getMemberCount() + 1);
        drTeamMapper.updateById(drTeam);
        //插入数据做准备
        DrTeamMember drTeamMember = new DrTeamMember();
        drTeamMember.setTeamId(Long.valueOf(teamId));
        drTeamMember.setChangedAt(new Date());
        drTeamMember.setCreatedAt(new Date());
        drTeamMember.setMemberId(memberId);
        drTeamMember.setGroupRole(1);
        drTeamMember.setJoinTime(new Date());
        drTeamMember.setExitFlag(0);
        Doctor doctor = doctorMapper.selectById(memberId);
//        Doctor doctor = doctorDao.get(memberId);
        //只有认证备案的的才能使用团队功能
        if (DoctorConstants.SETTLEMENT_USER_REAL_NAME_STATUS_PASS != doctor.getStatus() || !DoctorConstants.USE_INNER_EXTERNAL.equals(doctor.getRecordStatus())) {
            return Result.failed(DoctorTeamResultEnum.NO_RECORD);
        }
        //兼容老数据
        //获取部门名称
        Department department = departmentDao.get(doctor.getDepartmentId());
        //获取医院名称
        Hospital hospital = hospitalDao.get(doctor.getHospitalId());
        //新增成员
        drTeamMember.setDoctorId(doctor.getId());
        drTeamMember.setDoctorName(doctor.getName());
        drTeamMember.setDoctorHeadImg(ConfigUtil.getString("img.file.url") + doctor.getHeadUrl());
        drTeamMember.setDepartmentId(department.getId());
        drTeamMember.setDepartmentName(department.getName());
        drTeamMember.setHospitalId(hospital.getId());
        drTeamMember.setHospitalName(hospital.getName());
        drTeamMember.setTitleId(doctor.getTitleId());
        drTeamMember.setMemberType(UserTypeEnum.DOCTOR.getValue());
        drTeamMember.setUcMemberId(doctor.getUcUserId());
        drTeamMember.setMemberName(doctor.getName());
        drTeamMember.setMemberHeadUrl(ConfigUtil.getString("img.file.url") + doctor.getHeadUrl());
        drTeamMember.setChangedBy(memberId.toString());
        drTeamMember.setCreatedBy(memberId.toString());
        drTeamMemberMapper.insert(drTeamMember);

        //发送im 添加群聊
        GroupMemberDTO groupMemberDTO = new GroupMemberDTO();
        groupMemberDTO.setIdentityType(1);
        groupMemberDTO.setHeadUrl(ConfigUtil.getString("img.file.url") + doctor.getHeadUrl());
        groupMemberDTO.setGroupRole(1);
        groupMemberDTO.setGroupId(drTeam.getGroupId());
        groupMemberDTO.setOldUserId(doctor.getId());
        groupMemberDTO.setUserId(doctor.getUcUserId());
        groupMemberDTO.setUsername(doctor.getName());
        log.info("无需审批入团入参:{}",groupMemberDTO);
        CommonResponse<Void> voidCommonResponse = imDoctorGroupApi.joinGroupWithoutAgree(groupMemberDTO);
        if(!voidCommonResponse.isSuccess()){
            return Result.failed(DoctorTeamResultEnum.IM_ADD_GROUP_ERROR);
        }
        //成功的话返回0
        if(null==teamVO.getStatus()){
            teamVO.setStatus(0);
        }
        return Result.success(teamVO);
    }


    @Override
    public TeamDataResponse getTeamData(DoctorTeamDataRequest doctorTeamDataRequest) {
        DateDTO startAndEndDate = TimeDimensionUtil.getStartAndEndByType(doctorTeamDataRequest.getDateType());

        List<DoctorInTeamTimeDTO> doctorInTeamTime = getDoctorInTeamTime(doctorTeamDataRequest.getTeamId(), startAndEndDate.getStartTime(), startAndEndDate.getEndTime());

        if (CollUtil.isEmpty(doctorInTeamTime)) { return new TeamDataResponse(); }

        List<DoctorTeamDataResponse> teamDataByBigData = getTeamDataByDate(doctorInTeamTime);

        DoctorTeamDataResponse doctorTeamDataResponse = DoctorTeamDataResponse.sumDoctorTeamDataResponseList(teamDataByBigData);

        TeamDataResponse teamDataResponse = cn.hutool.core.bean.BeanUtil.toBean(doctorTeamDataResponse, TeamDataResponse.class);

        List<Long> doctorIds = doctorInTeamTime.stream().map(DoctorInTeamTimeDTO::getDoctorId).distinct().collect(Collectors.toList());

        DrTeam drTeam = this.getById(doctorTeamDataRequest.getTeamId());
        if (drTeam != null && drTeam.getTeamLeaderId() != null) {
            // 处理 统计团长数据 @Since 2025-7-14 熊箭： 团队数据面板项目需求变更  新老团队锦旗满意度统计都加上团长
            doctorIds.add(drTeam.getTeamLeaderId());
        }
        Pair<BigDecimal, BigDecimal> cumulativeData = getCumulativeData(doctorIds);
        teamDataResponse.setSatisfactionCnt(cumulativeData.getKey());
        teamDataResponse.setFlagCnt(cumulativeData.getValue());

        return teamDataResponse;
    }

    @Override
    public List<DoctorTeamDataResponse> getTeamDataInfoDetail(DoctorTeamDataRequest doctorTeamDataRequest) {
        DateDTO startAndEndDate = TimeDimensionUtil.getStartAndEndByType(doctorTeamDataRequest.getDateType());

        List<DoctorInTeamTimeDTO> doctorInTeamTime = getDoctorInTeamTime(doctorTeamDataRequest.getTeamId(), startAndEndDate.getStartTime(), startAndEndDate.getEndTime());

        if (CollUtil.isEmpty(doctorInTeamTime)) {
            return new ArrayList<>();
        }

        List<DoctorTeamDataResponse> teamDataByBigData = getTeamDataByDate(doctorInTeamTime);

        return DoctorTeamDataResponse.sumByDoctor(teamDataByBigData);
    }

    @Override
    public TeamDataDetailResponse getTeamDataDetail(DoctorTeamDataRequest doctorTeamDataRequest) {

        Pair<List<DoctorDataDTO>, List<DoctorDataDTO>> pair = currentAndPreviousData(doctorTeamDataRequest.getDateType(), doctorTeamDataRequest.getDataType(), doctorTeamDataRequest.getTeamId());

        return buildDetailResponse(doctorTeamDataRequest, pair.getKey(), pair.getValue());
    }

    @Override
    public List<DrugListResponse> getDrugList(DoctorDrugRequest doctorDrugRequest) {
        DateDTO startAndEndDate = TimeDimensionUtil.getStartAndEndByType(doctorDrugRequest.getDateType());
        if(ObjectUtil.isNotNull(doctorDrugRequest.getDataType()) && ObjectUtil.equals(doctorDrugRequest.getDataType(), 73)){
            //协定方
            List<DrugListResponse> xdfData = getXdfData(doctorDrugRequest.getTeamId(), startAndEndDate);
            Set<String> skuCode = xdfData.stream().map(DrugListResponse::getSkuCode).collect(Collectors.toSet());
            Map<String, String> nameMap = recomFeginClient.batchQueryXdfName(new ArrayList<>(skuCode));
            if (CollUtil.isEmpty(skuCode)) {
                return xdfData;
            }
            return xdfData.stream().peek(o -> {
                //协定方没有商品图 UI要求给默认
                o.setSkuUrl(xdfImgUrl);
                o.setSkuName(Optional.ofNullable(nameMap.get(o.getSkuCode())).orElse(StrUtil.EMPTY));
            }).sorted(Comparator.comparing(DrugListResponse::getNum).reversed()).collect(Collectors.toList());
        } else {
            List<DrugListResponse> drugData = getDrugData(doctorDrugRequest.getTeamId(), startAndEndDate);
            Set<String> skuCodeList = drugData.stream().map(DrugListResponse::getSkuCode).collect(Collectors.toSet());
            if (CollUtil.isEmpty(skuCodeList)) {
                return drugData;
            }
            Map<String, ProductDetailInfoDTO> skuCodeDetailInfoMap = Optional.ofNullable(skuBusinessRemoteApi.queryProductDetailsBySkuCodes(skuCodeList))
                    .map(ResultVO::getData).orElse(Lists.newArrayList()).stream()
                    .collect(Collectors.toMap(ProductDetailInfoDTO::getSkuCode, dto -> dto, (v1, v2) -> v1));

            return drugData.stream().peek(o -> {
                ProductDetailInfoDTO productDetailInfoDTO = skuCodeDetailInfoMap.getOrDefault(o.getSkuCode(), new ProductDetailInfoDTO());
                o.setSkuUrl(productDetailInfoDTO.getImageUrl());
                o.setSkuName(productDetailInfoDTO.getSkuName());
            }).sorted(Comparator.comparing(DrugListResponse::getNum).reversed()).collect(Collectors.toList());
        }
    }

    @Override
    public DrugDoctorListResponse getDrugDoctorListBySkuId(DoctorDrugRequest doctorDrugRequest) {
        DrugDoctorListResponse drugDoctorListResponse = new DrugDoctorListResponse();
        DateDTO startAndEndDate = TimeDimensionUtil.getStartAndEndByType(doctorDrugRequest.getDateType());
        String skuCode = doctorDrugRequest.getSkuCode();
        if(ObjectUtil.isNotNull(doctorDrugRequest.getDataType()) && ObjectUtil.equals(doctorDrugRequest.getDataType(), 73) && StrUtil.isNotEmpty(skuCode)){
            List<DrugDoctorList> doctorXdf = getDoctorXdf(doctorDrugRequest.getTeamId(), doctorDrugRequest.getSkuCode(), startAndEndDate);

            if (CollUtil.isEmpty(doctorXdf)) {
                return drugDoctorListResponse;
            }

            Map<String, String> nameMap = recomFeginClient.batchQueryXdfName(Arrays.asList(skuCode));
            drugDoctorListResponse.setDoctorDateAndNameList(doctorXdf.stream().map(o -> new DateAndNameListResponse(o.getDoctorName(), o.getNum())).collect(Collectors.toList()));
            drugDoctorListResponse.setSkuCode(skuCode);
            drugDoctorListResponse.setSkuName(nameMap.get(skuCode));
            drugDoctorListResponse.setSkuUrl(xdfImgUrl);
            drugDoctorListResponse.setNum(doctorXdf.stream().map(DrugDoctorList::getNum).reduce(BigDecimal.ZERO, BigDecimal::add));
        } else {
            ProductDetailInfoDTO productDetailInfoDTO = Optional.ofNullable(skuBusinessRemoteApi.queryProductDetailsBySkuCodes(Sets.newHashSet(doctorDrugRequest.getSkuCode())))
                    .map(ResultVO::getData)
                    .filter(ObjectUtil::isNotNull)
                    .map(productDetailInfoDTOS -> productDetailInfoDTOS.get(0))
                    .orElse(new ProductDetailInfoDTO());
            List<DrugDoctorList> doctorDrug = getDoctorDrug(doctorDrugRequest.getTeamId(), doctorDrugRequest.getSkuCode(), startAndEndDate);
            if (CollUtil.isEmpty(doctorDrug)) {
                return drugDoctorListResponse;
            }
            drugDoctorListResponse.setDoctorDateAndNameList(doctorDrug.stream().map(o -> new DateAndNameListResponse(o.getDoctorName(), o.getNum())).collect(Collectors.toList()));
            drugDoctorListResponse.setSkuId(doctorDrug.get(0).getSkuId());
            drugDoctorListResponse.setSkuName(doctorDrug.get(0).getSkuName());
            drugDoctorListResponse.setSkuUrl(productDetailInfoDTO.getImageUrl());
            drugDoctorListResponse.setNum(doctorDrug.stream().map(DrugDoctorList::getNum).reduce(BigDecimal.ZERO, BigDecimal::add));
        }
        return drugDoctorListResponse;
    }

    @Override
    public MyDataResponse getMyData(DoctorTeamDataRequest doctorTeamDataRequest) {

        DateDTO startAndEndDate = TimeDimensionUtil.getStartAndEndByType(doctorTeamDataRequest.getDateType());

        List<DoctorInTeamTimeDTO> doctorInTeamTime = getDoctorOrTeamTime(null, doctorTeamDataRequest.getDoctorId(), startAndEndDate);

        List<DoctorTeamDataResponse> teamDataByBigData = getTeamDataByDate(doctorInTeamTime);

        DoctorTeamDataResponse doctorTeamDataResponse = DoctorTeamDataResponse.sumDoctorTeamDataResponseList(teamDataByBigData);

        MyDataResponse myDataResponse = cn.hutool.core.bean.BeanUtil.toBean(doctorTeamDataResponse, MyDataResponse.class);

        List<Long> doctorIds = teamDataByBigData.stream().map(DoctorTeamDataResponse::getDoctorId).collect(Collectors.toList());

        Pair<BigDecimal, BigDecimal> cumulativeData = getCumulativeData(doctorIds);
        myDataResponse.setSatisfactionCnt(cumulativeData.getKey());
        myDataResponse.setFlagCnt(cumulativeData.getValue());

        return myDataResponse;

    }

    @Override
    public TeamDataInfoListResponse getMyDataDetail(DoctorTeamDataRequest doctorTeamDataRequest) {

        DateDTO startAndEndDate = TimeDimensionUtil.getStartAndEndByType(doctorTeamDataRequest.getDateType());
        List<DoctorInTeamTimeDTO> doctorTime = getDoctorOrTeamTime(null, doctorTeamDataRequest.getDoctorId(), startAndEndDate);
        List<DoctorDataDTO> teamDataByBigData = getTeamDataAndTypeByDate(doctorTime, doctorTeamDataRequest.getDataType(), null);

        DateDTO qoqDateByType = TimeDimensionUtil.getQOQDateByType(startAndEndDate, doctorTeamDataRequest.getDateType());
        List<DoctorInTeamTimeDTO> qoqDoctorTime = getDoctorOrTeamTime(null, doctorTeamDataRequest.getDoctorId(), qoqDateByType);
        List<DoctorDataDTO> qoqTeamDataByBigData = getTeamDataAndTypeByDate(qoqDoctorTime, doctorTeamDataRequest.getDataType(), null);

        return buildDataInfo(teamDataByBigData, qoqTeamDataByBigData, doctorTeamDataRequest.getDateType(), DataTypeEnum.getDescriptionByValue(doctorTeamDataRequest.getDataType()) + "趋势图");
    }

    /**
     * 暂弃
     */
    @Override
    public AllTeamDataByByAssistantResponse getAllTeamDataByDoctorIds(TeamDataByDoctorIdsRequest teamDataByDoctorIdsRequest) {

        Pair<Map<Long, DrTeam>, List<DrTeam>> teamPair = getTeamMapAndList(teamDataByDoctorIdsRequest.getDoctorIds());

        List<Pair<List<DoctorDataDTO>, List<DoctorDataDTO>>> allTeamDataByByAssistantResponse = new ArrayList<>();
        List<List<Long>> partition = Lists.partition(teamDataByDoctorIdsRequest.getDoctorIds(), pagingErp);
        List<CompletableFuture<Pair<List<DoctorDataDTO>, List<DoctorDataDTO>>>> futureTask = Lists.newArrayList();

        for (List<Long> list : partition) {
            TeamDataByDoctorIdsRequest teamDataByDoctorIds = cn.hutool.core.bean.BeanUtil.toBean(teamDataByDoctorIdsRequest, TeamDataByDoctorIdsRequest.class);
            teamDataByDoctorIds.setDoctorIds(list);
            CompletableFuture<Pair<List<DoctorDataDTO>, List<DoctorDataDTO>>> completableFuture = CompletableFuture.supplyAsync(() -> getAllTeamDataByByAssistantResponse(teamDataByDoctorIds, teamPair));
            futureTask.add(completableFuture);
        }

        futureTask.forEach(x -> allTeamDataByByAssistantResponse.add(x.join()));

        AllTeamDataByByAssistantResponse data = new AllTeamDataByByAssistantResponse();

        List<DoctorDataDTO> teamDataByBigData = new ArrayList<>();
        List<DoctorDataDTO> qoqTeamDataByBigData = new ArrayList<>();

        for (Pair<List<DoctorDataDTO>, List<DoctorDataDTO>> listListPair : allTeamDataByByAssistantResponse) {
            teamDataByBigData.addAll(listListPair.getKey());
            qoqTeamDataByBigData.addAll(listListPair.getValue());
        }

        data.setTeamDataInfoList(buildDataInfo(teamDataByBigData, qoqTeamDataByBigData, teamDataByDoctorIdsRequest.getDateType(), "团队" + DataTypeEnum.getDescriptionByValue(teamDataByDoctorIdsRequest.getDataType())));
        data.setTeamDateAndNameList(buildDataRankingInfo(teamDataByBigData, teamPair.getKey()));

        return data;
    }

    private Pair<List<DoctorDataDTO>, List<DoctorDataDTO>> getAllTeamDataByByAssistantResponse(TeamDataByDoctorIdsRequest teamDataByDoctorIdsRequest, Pair<Map<Long, DrTeam>, List<DrTeam>> teamPair) {

        List<DoctorDataDTO> teamDataByBigData = new ArrayList<>();
        List<DoctorDataDTO> qoqTeamDataByBigData = new ArrayList<>();

        for (DrTeam drTeam : teamPair.getValue()) {

            Pair<List<DoctorDataDTO>, List<DoctorDataDTO>> pair = currentAndPreviousData(teamDataByDoctorIdsRequest.getDateType(), teamDataByDoctorIdsRequest.getDataType(), drTeam.getId());

            teamDataByBigData.addAll(pair.getKey());

            qoqTeamDataByBigData.addAll(pair.getValue());

        }
        return new Pair<>(teamDataByBigData, qoqTeamDataByBigData);
    }

    /**
     * 暂弃
     */
    @Override
    public TeamDataInfoListByAssistant getTeamDataByTeamId(TeamDataByDoctorIdsRequest teamDataByDoctorIdsRequest) {
        TeamDataInfoListByAssistant teamDataInfoListByAssistant = new TeamDataInfoListByAssistant();
        Pair<Map<Long, DrTeam>, List<DrTeam>> teamPair = getTeamMapAndList(teamDataByDoctorIdsRequest.getDoctorIds());
        List<DoctorDataDTO> salesDataByBigData = new ArrayList<>();
        List<DoctorDataDTO> prescriptionDataByBigData = new ArrayList<>();
        for (DrTeam drTeam : teamPair.getValue()) {
            DateDTO startAndEndDate = TimeDimensionUtil.getStartAndEndByType(teamDataByDoctorIdsRequest.getDateType());
            List<DoctorInTeamTimeDTO> doctorInTeamTime = getDoctorInTeamTime(drTeam.getId(), startAndEndDate.getStartTime(), startAndEndDate.getEndTime());
            salesDataByBigData.addAll(getTeamDataAndTypeByDate(doctorInTeamTime, DataTypeEnum.SALES.getValue(), drTeam.getId()));
            prescriptionDataByBigData.addAll(getTeamDataAndTypeByDate(doctorInTeamTime, DataTypeEnum.RECOM.getValue(), drTeam.getId()));
        }
        teamDataInfoListByAssistant.setSalesCount(salesDataByBigData.stream().map(DoctorDataDTO::getNum).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2,BigDecimal.ROUND_HALF_UP));
        teamDataInfoListByAssistant.setPrescriptionCount(prescriptionDataByBigData.stream().map(DoctorDataDTO::getNum).reduce(BigDecimal.ZERO, BigDecimal::add));

        Map<Long, List<DoctorDataDTO>> salesMap = salesDataByBigData.stream().collect(Collectors.groupingBy(DoctorDataDTO::getTeamId));
        List<TeamDataInfoByAssistantResponse> dataList = prescriptionDataByBigData.stream().collect(Collectors.groupingBy(DoctorDataDTO::getTeamId, Collectors.toList())).entrySet().stream()
                .map(entry -> {
                    Long teamId = entry.getKey();
                    List<DoctorDataDTO> data = entry.getValue();
                    BigDecimal prescriptionCount = data.stream().map(DoctorDataDTO::getNum).reduce(BigDecimal.ZERO, BigDecimal::add);
                    BigDecimal salesCount = Optional.ofNullable(salesMap.get(teamId)).orElse(new ArrayList<>()).stream().map(DoctorDataDTO::getNum).reduce(BigDecimal.ZERO, BigDecimal::add).setScale(2,BigDecimal.ROUND_HALF_UP);
                    TeamDataInfoByAssistantResponse teamDataInfoByAssistantResponse = new TeamDataInfoByAssistantResponse();
                    teamDataInfoByAssistantResponse.setLeaderName(Optional.ofNullable(teamPair.getKey().get(teamId)).map(DrTeam::getTeamLeaderName).orElse(StrUtil.EMPTY));
                    teamDataInfoByAssistantResponse.setTeamName(Optional.ofNullable(teamPair.getKey().get(teamId)).map(DrTeam::getTeamName).orElse(StrUtil.EMPTY));
                    teamDataInfoByAssistantResponse.setTeamId(teamId);
                    teamDataInfoByAssistantResponse.setSales(salesCount);
                    teamDataInfoByAssistantResponse.setPrescriptionNum(prescriptionCount);
                    return teamDataInfoByAssistantResponse;
                }).collect(Collectors.toList());
        //补齐数据
        teamDataInfoListByAssistant.setDataList(completeData(dataList, teamPair.getValue()));
        return teamDataInfoListByAssistant;
    }

    @Deprecated
    @Override
    public TeamDataByAssistantResponse getTeamDataByAssistant(Long teamId) {
        DateDTO startAndEndDate = TimeDimensionUtil.getStartAndEndByType(DateTypeEnum.TODAY.getValue());

        List<DoctorInTeamTimeDTO> doctorInTeamTime = getDoctorInTeamTime(teamId, startAndEndDate.getStartTime(), startAndEndDate.getEndTime());

        if (CollUtil.isEmpty(doctorInTeamTime)) { return new TeamDataByAssistantResponse(); }

        return sumTeamDataByAssistant(teamId,doctorInTeamTime);
    }

    @Override
    public DrugDoctorListByAssistantResponse getDrugDoctorListAndTrendBySkuId(DoctorDrugRequest doctorDrugRequest) {

        DrugDoctorListResponse drugDoctorListBySkuId = getDrugDoctorListBySkuId(doctorDrugRequest);

        DrugDoctorListByAssistantResponse drugDoctorListByAssistantResponse = cn.hutool.core.bean.BeanUtil.toBean(drugDoctorListBySkuId, DrugDoctorListByAssistantResponse.class);

        DateDTO startAndEndDate = TimeDimensionUtil.getStartAndEndByType(doctorDrugRequest.getDateType());
        List<String> dateTime = filterDate(getDoctorOrTeamTime(doctorDrugRequest.getTeamId(), null, startAndEndDate));
        List<DoctorDataDTO> dateAndNumListResponses = completionTime(dataAnalyseNewService.getDoctorDrugDate(doctorDrugRequest.getTeamId(), doctorDrugRequest.getSkuCode(), dateTime), dateTime);

        DateDTO qoqDateByType = TimeDimensionUtil.getQOQDateByType(startAndEndDate, doctorDrugRequest.getDateType());
        List<String> qoqDateTime = filterDate(getDoctorOrTeamTime(doctorDrugRequest.getTeamId(), null, qoqDateByType));
        List<DoctorDataDTO> qoqDateAndNumListResponses = completionTime(dataAnalyseNewService.getDoctorDrugDate(doctorDrugRequest.getTeamId(), doctorDrugRequest.getSkuCode(), qoqDateTime), dateTime);

        drugDoctorListByAssistantResponse.setTeamDateAndNumList(buildDataInfo(dateAndNumListResponses, qoqDateAndNumListResponses, doctorDrugRequest.getDateType(), DateTypeEnum.getDescriptionByValue(doctorDrugRequest.getDateType()) + "销量趋势"));
        return drugDoctorListByAssistantResponse;
    }

    @Override
    public DrugDoctorListByAssistantResponse getDrugXdfListAndTrendBySkuCode(DoctorDrugRequest doctorDrugRequest) {
        DrugDoctorListResponse drugDoctorListBySkuId = getDrugDoctorListBySkuId(doctorDrugRequest);

        DrugDoctorListByAssistantResponse drugDoctorListByAssistantResponse = cn.hutool.core.bean.BeanUtil.toBean(drugDoctorListBySkuId, DrugDoctorListByAssistantResponse.class);

        DateDTO startAndEndDate = TimeDimensionUtil.getStartAndEndByType(doctorDrugRequest.getDateType());
        List<String> dateTime = filterDate(getDoctorOrTeamTime(doctorDrugRequest.getTeamId(), null, startAndEndDate));
        List<DoctorDataDTO> dateAndNumListResponses = completionTime(dataAnalyseNewService.getDoctorXdfDate(doctorDrugRequest.getTeamId(), doctorDrugRequest.getSkuCode(), dateTime), dateTime);

        DateDTO qoqDateByType = TimeDimensionUtil.getQOQDateByType(startAndEndDate, doctorDrugRequest.getDateType());
        List<String> qoqDateTime = filterDate(getDoctorOrTeamTime(doctorDrugRequest.getTeamId(), null, qoqDateByType));
        List<DoctorDataDTO> qoqDateAndNumListResponses = completionTime(dataAnalyseNewService.getDoctorXdfDate(doctorDrugRequest.getTeamId(), doctorDrugRequest.getSkuCode(), qoqDateTime), qoqDateTime);

        drugDoctorListByAssistantResponse.setTeamDateAndNumList(buildDataInfo(dateAndNumListResponses, qoqDateAndNumListResponses, doctorDrugRequest.getDateType(), DateTypeEnum.getDescriptionByValue(doctorDrugRequest.getDateType()) + "销量趋势"));
        return drugDoctorListByAssistantResponse;
    }

    private TeamDataByAssistantResponse sumTeamDataByAssistant(Long teamId, List<DoctorInTeamTimeDTO> doctorInTeamTime) {
        TeamDataByAssistantResponse teamDataByAssistantResponse = new TeamDataByAssistantResponse();
        List<DoctorDataDTO> salesList = new ArrayList<>();
        List<DoctorDataDTO> prescriptionList = new ArrayList<>();
        List<DoctorDataDTO> ServiceList = new ArrayList<>();
        Map<Long, List<DoctorInTeamTimeDTO>> doctorDateMap = doctorInTeamTime.stream().collect(Collectors.groupingBy(DoctorInTeamTimeDTO::getDoctorId));
        doctorDateMap.forEach((key, value) -> {
            List<String> timeList = filterDate(doctorInTeamTime);
            salesList.addAll(dataAnalyseNewService.getDoctorDataAndTypeByTimeForSales(teamId, key, timeList));
            ServiceList.addAll(dataAnalyseNewService.getDoctorDataAndTypeByTimeForService(teamId, key, timeList));
            prescriptionList.addAll(dataAnalyseNewService.getDoctorDataAndTypeByTimeForCooperative(teamId, key, DataTypeEnum.RECOM.getValue(), timeList));
        });
        teamDataByAssistantResponse.setSales(CollUtil.isEmpty(salesList) ? new BigDecimal("0.00") :salesList.stream().map(DoctorDataDTO::getNum).reduce(BigDecimal.ZERO, BigDecimal::add));
        teamDataByAssistantResponse.setPrescriptionNum(prescriptionList.stream().map(DoctorDataDTO::getNum).reduce(BigDecimal.ZERO, BigDecimal::add));
        teamDataByAssistantResponse.setDoctorAssistantServiceNum(ServiceList.stream().map(DoctorDataDTO::getNum).reduce(BigDecimal.ZERO, BigDecimal::add));
        return teamDataByAssistantResponse;

    }

    private  Pair<Map<Long, DrTeam>, List<DrTeam>> getTeamMapAndList(List<Long> doctorIds) {
        LambdaQueryWrapper<DrTeam> queryWrapper = Wrappers.<DrTeam>lambdaQuery()
                .in(DrTeam::getTeamLeaderId, doctorIds)
                .eq(DrTeam::getDismissFlag, YesNoEnum.NO.getValue())
                .eq(DrTeam::getDeleteFlag, YesNoEnum.NO.getValue())
                .eq(DrTeam::getIsDeleted, YesNoEnum.NO.getValue());
        List<DrTeam> drTeams = drTeamMapper.selectList(queryWrapper);
        Map<Long, DrTeam> teamMap = drTeams.stream().collect(Collectors.toMap(DrTeam::getId, t -> t, (t1, t2) -> t1));
        return new Pair<>(teamMap, drTeams);
    }

    @Override
    public List<DrTeam> getTeamList(List<Long> doctorIds) {
        LambdaQueryWrapper<DrTeam> queryWrapper = Wrappers.<DrTeam>lambdaQuery()
                .in(DrTeam::getTeamLeaderId, doctorIds)
                .eq(DrTeam::getDismissFlag, YesNoEnum.NO.getValue())
                .eq(DrTeam::getDeleteFlag, YesNoEnum.NO.getValue())
                .eq(DrTeam::getIsDeleted, YesNoEnum.NO.getValue());
        return drTeamMapper.selectList(queryWrapper);
    }

    /**
     * 获取当期和上期的数据
     */
    private Pair<List<DoctorDataDTO>, List<DoctorDataDTO>> currentAndPreviousData(Integer dateType, Integer dataType, Long teamId) {
        DateDTO startAndEndDate = TimeDimensionUtil.getStartAndEndByType(dateType);
        List<DoctorInTeamTimeDTO> doctorInTeamTime = getDoctorInTeamTime(teamId, startAndEndDate.getStartTime(), startAndEndDate.getEndTime());
        List<DoctorDataDTO> teamDataByBigData = getTeamDataAndTypeByDate(doctorInTeamTime, dataType, teamId);

        DateDTO qoqDateByType = TimeDimensionUtil.getQOQDateByType(startAndEndDate, dateType);
        List<DoctorInTeamTimeDTO> qoqDoctorInTeamTime = getDoctorInTeamTime(teamId, qoqDateByType.getStartTime(), qoqDateByType.getEndTime());
        List<DoctorDataDTO> qoqTeamDataByBigData = getTeamDataAndTypeByDate(qoqDoctorInTeamTime, dataType, teamId);

        return new Pair<>(teamDataByBigData, qoqTeamDataByBigData);
    }

    /**
     * 获取医生时间
     */
    private List<DoctorInTeamTimeDTO> getDoctorOrTeamTime(Long teamId, Long doctorId, DateDTO startAndEndDate) {
        DoctorInTeamTimeDTO doctorInTeamTimeDTO = new DoctorInTeamTimeDTO();
        doctorInTeamTimeDTO.setTeamId(teamId);
        doctorInTeamTimeDTO.setDoctorId(doctorId);
        doctorInTeamTimeDTO.setStartTime(DateUtil.formatDate(startAndEndDate.getStartTime(), "yyyy-MM-dd"));
        doctorInTeamTimeDTO.setEndTime(DateUtil.formatDate(startAndEndDate.getEndTime(), "yyyy-MM-dd"));
        return Collections.singletonList(doctorInTeamTimeDTO);
    }

    /**
     * 获取医生在团时间和选定时间段的交集
     *
     * @param teamId    团队 ID
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 医生在团时间和选定时间段的交集
     */
    private List<DoctorInTeamTimeDTO> getDoctorInTeamTime(Long teamId, Date startTime, Date endTime) {
        List<DrTeamMember> members = drTeamMemberMapper.selectByTeamId(teamId);
        List<DoctorInTeamTimeDTO> list = new ArrayList<>();

        for (DrTeamMember member : members) {
            Date joinTime = member.getJoinTime();
            Date exitTime = member.getExitTime();

            // 如果医生没退团,医生的退团时间调整为结束时间以方便计算
            if (!YesNoEnum.isYes(member.getExitFlag())) {
                exitTime = endTime;
            }

            // 如果医生的入团时间早于选定时间段的结束时间，则不在交集内
            if (joinTime.after(endTime)) {
                continue;
            }
            // 如果医生的出团时间早于选定时间段的开始时间，则不在交集内
            if (exitTime.before(startTime)) {
                continue;
            }

            DoctorInTeamTimeDTO doctorInTeamTimeDTO = new DoctorInTeamTimeDTO();
            doctorInTeamTimeDTO.setTeamId(teamId);
            doctorInTeamTimeDTO.setDoctorId(member.getMemberId());

            // 计算医生的入团时间和选定时间段的交集的开始时间
            Date start = joinTime.after(startTime) ? joinTime : startTime;
            doctorInTeamTimeDTO.setStartTime(DateUtil.formatDate(start, "yyyy-MM-dd"));

            // 计算医生的出团时间和选定时间段的交集的结束时间
            Date end = exitTime.before(endTime) ? exitTime : endTime;
            doctorInTeamTimeDTO.setEndTime(DateUtil.formatDate(end, "yyyy-MM-dd"));

            if (!list.contains(doctorInTeamTimeDTO)) {
                list.add(doctorInTeamTimeDTO);
            }
        }

        return list;
    }

    /**
     * 用于销售端
     */
    @Override
    public List<DoctorInTeamTimeDTO> getDoctorInTeamTimeList(DoctorInTeamTimeListRequest doctorInTeamTimeListRequest) {
        List<DoctorInTeamTimeDTO> list = new ArrayList<>();
        if  (CollUtil.isEmpty(doctorInTeamTimeListRequest.getTeamIds())) {
            return list;
        }
        List<DrTeamMember> members = drTeamMemberMapper.selectByTeamIds(doctorInTeamTimeListRequest.getTeamIds());
        Date startTime = doctorInTeamTimeListRequest.getStartTime();
        Date endTime = doctorInTeamTimeListRequest.getEndTime();

        for (DrTeamMember member : members) {
            Date joinTime = member.getJoinTime();
            Date exitTime = member.getExitTime();

            // 如果医生没退团,医生的退团时间调整为结束时间以方便计算
            if (!YesNoEnum.isYes(member.getExitFlag())) {
                exitTime = endTime;
            }

            // 如果医生的入团时间早于选定时间段的结束时间，则不在交集内
            if (joinTime.after(endTime)) {
                continue;
            }
            // 如果医生的出团时间早于选定时间段的开始时间，则不在交集内
            if (exitTime.before(startTime)) {
                continue;
            }

            DoctorInTeamTimeDTO doctorInTeamTimeDTO = new DoctorInTeamTimeDTO();
            doctorInTeamTimeDTO.setTeamId(member.getTeamId());
            doctorInTeamTimeDTO.setDoctorId(member.getMemberId());

            // 计算医生的入团时间和选定时间段的交集的开始时间
            Date start = joinTime.after(startTime) ? joinTime : startTime;
            doctorInTeamTimeDTO.setStartTime(DateUtil.formatDate(start, "yyyy-MM-dd"));

            // 计算医生的出团时间和选定时间段的交集的结束时间
            Date end = exitTime.before(endTime) ? exitTime : endTime;
            doctorInTeamTimeDTO.setEndTime(DateUtil.formatDate(end, "yyyy-MM-dd"));

            if (!list.contains(doctorInTeamTimeDTO)) {
                list.add(doctorInTeamTimeDTO);
            }
        }

        return list;
    }

    /**
     * 获取累积数据
     */
    private Pair<BigDecimal, BigDecimal> getCumulativeData(List<Long> doctorIds) {
        Pair<BigDecimal, BigDecimal> zero = new Pair<>(BigDecimal.ZERO, BigDecimal.ZERO);
        if (CollUtil.isEmpty(doctorIds)) {
            return zero;
        }
        CumulativeDataResponse cumulativeDataResponse = dataAnalyseNewService.getCumulativeDataByDoctorIds(DateUtil.formatDate(new Date(), "yyyy-MM-dd"), doctorIds);
        if (cumulativeDataResponse == null) {
            return zero;
        }
        //满意度
        BigDecimal satisfactionPercent = new BigDecimal("0.00");
        if (!BigDecimal.ZERO.equals(cumulativeDataResponse.getSatisfactionCnt())) {
             satisfactionPercent = cumulativeDataResponse.getSatisfactionScore().multiply(new BigDecimal(20)).divide(cumulativeDataResponse.getSatisfactionCnt(), 2);
            //如果满意度小于 80 取80
            if (satisfactionPercent.compareTo(new BigDecimal("80.00")) < 0) {
                satisfactionPercent = new BigDecimal("80.00");
            }
        }
        //锦旗
        return new Pair<>(satisfactionPercent, cumulativeDataResponse.getFlagCnt());
    }


    /**
     * 根据团队和时间获取用药榜单
     */
    private List<DrugListResponse> getDrugData(Long teamId, DateDTO dateDTO) {

        List<String> dateTime = filterDate(getDoctorOrTeamTime(teamId, null, dateDTO));

        List<DrugListResponse> drugListResponses = dataAnalyseNewService.getDrugDataByTeamIdAndTime(teamId, dateTime).stream().filter(o -> !BigDecimal.ZERO.equals(o.getNum()))
                .sorted(Comparator.comparing(DrugListResponse::getNum).reversed()).collect(Collectors.toList());

        return calculateRanking(drugListResponses);
    }

    /**
     * 根据团队和时间获取用药榜单
     */
    private List<DrugListResponse> getXdfData(Long teamId, DateDTO dateDTO) {

        List<String> dateTime = filterDate(getDoctorOrTeamTime(teamId, null, dateDTO));

        List<DrugListResponse> xdfListResponses = dataAnalyseNewService.getXdfDataByTeamIdAndTime(teamId, dateTime).stream().filter(o -> !BigDecimal.ZERO.equals(o.getNum()))
                .sorted(Comparator.comparing(DrugListResponse::getNum).reversed()).collect(Collectors.toList());

        return calculateRanking(xdfListResponses);
    }

    /**
     * 获取医生用药明细
     */
    private List<DrugDoctorList> getDoctorDrug(Long teamId, String skuCode, DateDTO dateDTO) {

        List<String> dateTime = filterDate(getDoctorOrTeamTime(teamId, null, dateDTO));

        log.info("获取医生用药明细的参数为：teamId：{}，skuCode：{}，dateTime：{}", teamId, skuCode, JSONUtil.toJsonStr(dateTime));
        return dataAnalyseNewService.getDoctorDrug(teamId, skuCode, dateTime);
    }

    /**
     * 获取医生协定方明细
     */
    private List<DrugDoctorList> getDoctorXdf(Long teamId, String xdfSn, DateDTO dateDTO) {

        List<String> dateTime = filterDate(getDoctorOrTeamTime(teamId, null, dateDTO));

        return dataAnalyseNewService.getDoctorXdf(teamId, xdfSn, dateTime);
    }

    /**
     * 计算排名
     */
    private List<DrugListResponse> calculateRanking(List<DrugListResponse> drugListResponses) {
        int rank = 0;
        BigDecimal prevNum = new BigDecimal(-1);
        for (DrugListResponse drugListResponse : drugListResponses) {
            if (drugListResponse.getNum().compareTo(prevNum) != 0) {
                rank++;
            }
            drugListResponse.setRanking(rank);
            prevNum = drugListResponse.getNum();
        }
        return drugListResponses.stream().filter(o -> o.getRanking() <= doctorDrugLimit).collect(Collectors.toList());
    }

    /**
     * 根据时间获取数据
     */
    private List<DoctorTeamDataResponse> getTeamDataByDate(List<DoctorInTeamTimeDTO> doctorInTeamTime) {
        List<DoctorTeamDataResponse> list = new ArrayList<>();
        Map<Long, List<DoctorInTeamTimeDTO>> doctorDateMap = doctorInTeamTime.stream().collect(Collectors.groupingBy(DoctorInTeamTimeDTO::getDoctorId));
        doctorDateMap.forEach((key, value) -> {
            List<String> timeList = filterDate(doctorInTeamTime);
            list.addAll(dataAnalyseNewService.getDoctorDataByTime(key, timeList));
        });
        return list;
    }

    /**
     * 根据时间和类型获取数据
     */
    private List<DoctorDataDTO> getTeamDataAndTypeByDate(List<DoctorInTeamTimeDTO> doctorInTeamTime, Integer dataType, Long teamId) {
        List<DoctorDataDTO> list = new ArrayList<>();
        if (CollUtil.isEmpty(doctorInTeamTime)) {
            return list;
        }
        Map<Long, List<DoctorInTeamTimeDTO>> doctorDateMap = doctorInTeamTime.stream().collect(Collectors.groupingBy(DoctorInTeamTimeDTO::getDoctorId));

        doctorDateMap.forEach((key, value) -> {
            List<String> timeList = filterDate(value);
            if (DataTypeEnum.SALES.getValue().equals(dataType)) {
                list.addAll(completionTime(dataAnalyseNewService.getDoctorDataAndTypeByTimeForSales(teamId, key, timeList), timeList));
            } else if (DataTypeEnum.ASSISTANT_SERVICE.getValue().equals(dataType)) {
                list.addAll(completionTime(dataAnalyseNewService.getDoctorDataAndTypeByTimeForService(teamId, key, timeList), timeList));
            } else {
                list.addAll(completionTime(dataAnalyseNewService.getDoctorDataAndTypeByTimeForCooperative(teamId, key, dataType, timeList), timeList));
            }
        });
        return list;
    }

    /**
     * 补齐时间
     */
    private List<DoctorDataDTO> completionTime(List<DoctorDataDTO> list, List<String> timeList) {
        if (CollUtil.isNotEmpty(list) && list.size() != timeList.size()) {
            Map<String, DoctorDataDTO> map = list.stream().filter(Objects::nonNull).collect(Collectors.toMap(DoctorDataDTO::getDate, t -> t, (t1, t2) -> t1));
            List<DoctorDataDTO> completionTimeList = new ArrayList<>();
            for (String time : timeList) {
                if (map.containsKey(time)) {
                    completionTimeList.add(map.get(time));
                } else {
                    DoctorDataDTO doctorDataDTO = new DoctorDataDTO(list.get(0).getDoctorId(), list.get(0).getTeamId(), BigDecimal.ZERO, time);
                    completionTimeList.add(doctorDataDTO);
                }
            }
            return completionTimeList;
        }
        return list;
    }

    /**
     * 获取时间集合,过滤相同时间
     *
     * @return 时间集合
     */
    private List<String> filterDate(List<DoctorInTeamTimeDTO> doctorInTeamTime) {
        List<String> dateList = new ArrayList<>();
        doctorInTeamTime.forEach(o -> {
            LocalDate start = LocalDate.parse(o.getStartTime());
            LocalDate end = LocalDate.parse(o.getEndTime());
            long days = ChronoUnit.DAYS.between(start, end);
            dateList.addAll(Stream.iterate(start, date -> date.plusDays(1))
                    .limit(days + 1)
                    .map(LocalDate::toString)
                    .collect(Collectors.toList()));
        });
        return dateList.stream().distinct().collect(Collectors.toList());
    }


    /**
     * 构建出参
     */
    private TeamDataDetailResponse buildDetailResponse(DoctorTeamDataRequest doctorTeamDataRequest, List<DoctorDataDTO> dateList, List<DoctorDataDTO> qoqDateList) {
        TeamDataDetailResponse teamDataDetailResponse = new TeamDataDetailResponse();

        teamDataDetailResponse.setTeamDateAndNumList(buildDataInfo(dateList, qoqDateList, doctorTeamDataRequest.getDateType(), "团队" + DataTypeEnum.getDescriptionByValue(doctorTeamDataRequest.getDataType())));

        DrTeam drTeam = drTeamMapper.selectById(doctorTeamDataRequest.getTeamId());
        if (drTeam.getTeamLeaderId().equals(doctorTeamDataRequest.getDoctorId())) {
            //团长
            Map<Long, BigDecimal> qoqDateMap = qoqDateList.stream().collect(Collectors.groupingBy(DoctorDataDTO::getDoctorId, CollectorsUtil.summingBigDecimal(DoctorDataDTO::getNum)));

            List<Long> doctorIds = dateList.stream().map(DoctorDataDTO::getDoctorId).distinct().collect(Collectors.toList());

            List<Doctor> doctorList = CollUtil.isEmpty(doctorIds) ? new ArrayList<>() : doctorMapper.selectByIds(doctorIds);

            Map<Long, Doctor> doctorMap = doctorList.stream().collect(Collectors.toMap(Doctor::getId, t -> t, (t1, t2) -> t1));

            List<DateAndNameListResponse> doctorDateAndNameList = dateList.stream().collect(Collectors.groupingBy(DoctorDataDTO::getDoctorId, Collectors.toList())).entrySet().stream()
                    .map(entry -> {
                        Long doctorId = entry.getKey();
                        List<DoctorDataDTO> data = entry.getValue();
                        String name = Optional.ofNullable(doctorMap.get(doctorId)).map(Doctor::getName).orElse(StrUtil.EMPTY);
                        BigDecimal count = data.stream().map(DoctorDataDTO::getNum).reduce(BigDecimal.ZERO, BigDecimal::add);
                        BigDecimal qoq = DateTypeEnum.qoqCalculation(count, qoqDateMap.get(doctorId), doctorTeamDataRequest.getDateType());
                        return new DateAndNameListResponse(name, count, qoq);
                    }).collect(Collectors.toList());

            teamDataDetailResponse.setDoctorDateAndNameList(doctorDateAndNameList);
        } else {
            //成员
            BigDecimal myReduce = dateList.stream().filter(o -> o.getDoctorId().equals(doctorTeamDataRequest.getDoctorId())).map(DoctorDataDTO::getNum).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal myPreviousReduce = qoqDateList.stream().filter(o -> o.getDoctorId().equals(doctorTeamDataRequest.getDoctorId())).map(DoctorDataDTO::getNum).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal myQoqCalculation = DateTypeEnum.qoqCalculation(myReduce, myPreviousReduce, doctorTeamDataRequest.getDateType());

            MyDataInfoListResponse myDateAndNameList = new MyDataInfoListResponse();
            myDateAndNameList.setName("我的" + DataTypeEnum.getDescriptionByValue(doctorTeamDataRequest.getDataType()));
            myDateAndNameList.setCount(myReduce);
            myDateAndNameList.setQOQ(myQoqCalculation);

            int ranking = dateList.stream().sorted(Comparator.comparing(DoctorDataDTO::getNum).reversed()).collect(Collectors.toList())
                    .stream().map(DoctorDataDTO::getDoctorId).collect(Collectors.toList()).indexOf(doctorTeamDataRequest.getDoctorId());
            myDateAndNameList.setRanking(ranking + 1);

            if (DateTypeEnum.needTrend(doctorTeamDataRequest.getDateType())) {
                Map<String, BigDecimal> myDateMap = dateList.stream().filter(o -> o.getDoctorId().equals(doctorTeamDataRequest.getDoctorId()))
                        .sorted(Comparator.comparing(DoctorDataDTO::getDate))
                        .collect(Collectors.groupingBy(DoctorDataDTO::getDate, CollectorsUtil.summingBigDecimal(DoctorDataDTO::getNum)));

                myDateAndNameList.setDateAndNumList(myDateMap.entrySet().stream().sorted(Map.Entry.comparingByKey()).map(o -> new DateAndNumListResponse(o.getKey(), o.getValue())).collect(Collectors.toList()));
            }
            teamDataDetailResponse.setMyDateAndNameList(myDateAndNameList);
        }
        return teamDataDetailResponse;
    }

    /**
     * 构建团队数据
     */
    private List<DateAndNameListResponse> buildDataRankingInfo(List<DoctorDataDTO> dateList, Map<Long, DrTeam> teamMap) {

        return dateList.stream().collect(Collectors.groupingBy(DoctorDataDTO::getTeamId, Collectors.toList())).entrySet().stream()
                .map(entry -> {
                    Long teamId = entry.getKey();
                    List<DoctorDataDTO> data = entry.getValue();
                    String name = String.format("%s(团长：%s)"
                            , Optional.ofNullable(teamMap.get(teamId)).map(DrTeam::getTeamName).orElse(StrUtil.EMPTY)
                            , Optional.ofNullable(teamMap.get(teamId)).map(DrTeam::getTeamLeaderName).orElse(StrUtil.EMPTY));
                    BigDecimal count = data.stream().map(DoctorDataDTO::getNum).reduce(BigDecimal.ZERO, BigDecimal::add);
                    return new DateAndNameListResponse(name, count);
                }).sorted(Comparator.comparing(DateAndNameListResponse::getNum).reversed()).limit(doctorTeamLimit).collect(Collectors.toList());
    }

    /**
     * 构建团队数据
     */
    private TeamDataInfoListResponse buildDataInfo(List<DoctorDataDTO> dateList, List<DoctorDataDTO> qoqDateList, Integer dateType, String name) {
        TeamDataInfoListResponse teamDateAndNumList = new TeamDataInfoListResponse();
        BigDecimal reduce = dateList.stream().map(DoctorDataDTO::getNum).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal previousReduce = qoqDateList.stream().map(DoctorDataDTO::getNum).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal qoqCalculation = DateTypeEnum.qoqCalculation(reduce, previousReduce, dateType);

        teamDateAndNumList.setName(name);
        teamDateAndNumList.setCount(name.contains(DataTypeEnum.SALES.getDescription()) && BigDecimal.ZERO.equals(reduce) ? new BigDecimal("0.00") : reduce);
        teamDateAndNumList.setQOQ(qoqCalculation);

        if(DateTypeEnum.needTrend(dateType)){
            Map<String, BigDecimal> dateMap = dateList.stream().sorted(Comparator.comparing(DoctorDataDTO::getDate))
                    .collect(Collectors.groupingBy(DoctorDataDTO::getDate, CollectorsUtil.summingBigDecimal(DoctorDataDTO::getNum)));

            teamDateAndNumList.setDateAndNumList(dateMap.entrySet().stream().sorted(Map.Entry.comparingByKey()).map(o ->
                    //销售额处理为0.00
                    new DateAndNumListResponse(o.getKey(), name.contains(DataTypeEnum.SALES.getDescription()) && BigDecimal.ZERO.equals(o.getValue()) ? new BigDecimal("0.00") : o.getValue())).collect(Collectors.toList()));
        }
        return teamDateAndNumList;
    }

    /**
     * 补齐数据
     */
    public List<TeamDataInfoByAssistantResponse> completeData(List<TeamDataInfoByAssistantResponse> list, List<DrTeam> drTeamList) {

        Map<Long, TeamDataInfoByAssistantResponse> map = list.stream().collect(Collectors.toMap(TeamDataInfoByAssistantResponse::getTeamId, t -> t, (t1, t2) -> t1));

        PinYinUtil pinYinUtil = PinYinUtil.getInstance();

        return drTeamList.stream()
                .map(team -> {
                    if (map.containsKey(team.getId())) {
                        return map.get(team.getId());
                    } else {
                        TeamDataInfoByAssistantResponse teamDataInfoByAssistantResponse = new TeamDataInfoByAssistantResponse();
                        teamDataInfoByAssistantResponse.setLeaderName(team.getTeamLeaderName());
                        teamDataInfoByAssistantResponse.setTeamName(team.getTeamName());
                        teamDataInfoByAssistantResponse.setTeamId(team.getId());
                        return teamDataInfoByAssistantResponse;
                    }
                }).sorted((o1, o2) -> {
                    if (pinYinUtil.translateNoMark(o1.getTeamName()).compareTo(pinYinUtil.translateNoMark(o2.getTeamName())) > 0) {
                        return 1;
                    }
                    return -1;
                }).collect(Collectors.toList());
    }

    @Override
    public String getTeamNameById(Long teamId) {
        DrTeam drTeam = this.getById(teamId);
        return ObjectUtil.isNotNull(drTeam) ? drTeam.getTeamName() : StringUtils.EMPTY;
    }

    @Override
    public String getTeamSpreadCode(Long teamId, Long doctorId) {
        if(ObjectUtil.hasNull(teamId, doctorId)){
           log.error("获取团队邀请患者二维码参数为空");
            throw new BusinessException(ExceptionCodes.PARAM_ERROR);
        }
        DrTeamVO drTeamVO = new DrTeamVO();
        drTeamVO.setId(teamId);
        drTeamVO.setTeamLeaderId(doctorId);
        String spreadCode = generateTeamSpreadCode(drTeamVO);
        return spreadCode;
    }

    /**
     * 不能查询出 上级专家
     *
     * @param doctorId
     * @return
     */
    @Override
    public Long getTeamIdByDoctorId(Long doctorId) {
        return this.baseMapper.getTeamIdByDoctorId(doctorId);
    }

    @Override
    public PageResult<TeamAndTeamLeadInfoResponse> getTeamIdByLeaderIdAndName(Long leaderId, String leaderName,Integer pageNo, Integer pageSize) {
        IPage<Long> list = this.baseMapper.getTeamIdByLeaderIdAndName(new Page<>(pageNo,pageSize),leaderId, leaderName);
        if(ObjectUtil.isNull(list) || CollectionUtil.isEmpty(list.getRecords())){
            log.info("根据团长id和团长姓名查询团队id为空");
            return new PageResult<>(new ArrayList<>(), (int)list.getTotal(), (int)list.getSize(), (int)list.getCurrent());
        }
        List<DrTeam> drTeams = this.listByIds(list.getRecords());
        List<TeamAndTeamLeadInfoResponse> responseList = drTeams.stream().map(drTeam -> {
            TeamAndTeamLeadInfoResponse response = new TeamAndTeamLeadInfoResponse();
            response.setTeamLeaderId(drTeam.getTeamLeaderId());
            response.setTeamLeaderName(drTeam.getTeamLeaderName());
            response.setTeamId(drTeam.getId());
            response.setTeamName(drTeam.getTeamName());
            return response;
        }).collect(Collectors.toList());
        return new PageResult<>(responseList, (int)list.getTotal(), (int)list.getSize(), (int)list.getCurrent());
    }

    @Override
    public DoctorTeamDetailResponse getTeamByTeamId(Long teamId) {
        if (Objects.isNull(teamId)) {
            return null;
        }
        DrTeam drTeam = this.baseMapper.selectById(teamId);
        if (Objects.isNull(drTeam) || drTeam.getIsDeleted() || drTeam.getDismissFlag()) {
            return null;
        }
        DoctorTeamDetailResponse doctorTeamDetailResponse = new DoctorTeamDetailResponse();
        BeanUtils.copyProperties(drTeam,doctorTeamDetailResponse);
        doctorTeamDetailResponse.setDismissFlag(drTeam.getDismissFlag() ? YesNoEnum.YES.getValue() : YesNoEnum.NO.getValue());
        return doctorTeamDetailResponse;
    }

    /**
     * 根据id查询 不过滤已解散的团队  只过滤删除的团队
     *
     * @param teamIds
     * @return
     */
    @Override
    public List<DoctorTeamDetailResponse> listTeamInfos(List<Long> teamIds) {
        List<DoctorTeamDetailResponse> teamDetailResponses = Lists.newArrayList();
        if (CollectionUtil.isEmpty(teamIds)) {
            return teamDetailResponses;
        }
        List<DrTeam> drTeams = this.listByIds(teamIds);
        drTeams = drTeams.stream().filter(drTeam -> !drTeam.getIsDeleted() && !drTeam.getDeleteFlag()).collect(Collectors.toList());
        if (CollectionUtil.isEmpty(drTeams)) {
            return teamDetailResponses;
        }
        // 查询群成员信息
        List<Long> existDrTeamIds = drTeams.stream().map(DrTeam::getId).collect(Collectors.toList());

        // 可以查询出所有成员  包括已退出的成员
        LambdaQueryWrapper<DrTeamMember> memberQueryWrapper = Wrappers.<DrTeamMember>lambdaQuery()
                .in(DrTeamMember::getTeamId, existDrTeamIds)
//                .eq(DrTeamMember::getDeleteFlag, YesNoEnum.NO.getValue())
//                .eq(DrTeamMember::getIsDeleted, YesNoEnum.NO.getValue())
                ;
        List<DrTeamMember> drTeamMembers = drTeamMemberService.list(memberQueryWrapper);
        List<DoctorTeamMemberResponse> memberResponses = drTeamMembers.stream().map(member -> {
            DoctorTeamMemberResponse doctorTeamResponse = new DoctorTeamMemberResponse();
            BeanUtils.copyProperties(member, doctorTeamResponse);
            return doctorTeamResponse;
        }).collect(Collectors.toList());

        // 将 memberResponses 按teamId 分组
        Map<Long, List<DoctorTeamMemberResponse>> memberResponseMap = memberResponses.stream().collect(Collectors.groupingBy(DoctorTeamMemberResponse::getTeamId));
        for (DrTeam drTeam : drTeams) {
            DoctorTeamDetailResponse detailResponse = new DoctorTeamDetailResponse();
            BeanUtils.copyProperties(drTeam,detailResponse);
            detailResponse.setDismissFlag(drTeam.getDismissFlag() ? YesNoEnum.YES.getValue() : YesNoEnum.NO.getValue());
            List<DoctorTeamMemberResponse> doctorTeamMemberResponses = memberResponseMap.get(drTeam.getId());
            detailResponse.setDoctorTeamMemberResponseList(doctorTeamMemberResponses);
            teamDetailResponses.add(detailResponse);
        }

        return teamDetailResponses;
    }

    @Override
    public PageResult<DoctorTeamPatientResponse> listDoctorTeamPatient(DoctorTeamPatientRequest request) {
        // 查询团队信息并判断权限
        List<DoctorTeamDetailResponse> doctorTeamDetail = listTeamInfos(Lists.newArrayList(request.getTeamId()));
        AssertUtils.notTrue(CollectionUtil.isEmpty(doctorTeamDetail), "未查询到该团队信息");

        Integer groupRole = doctorTeamDetail.get(0).getGroupRole(request.getUcUserId());
        AssertUtils.notTrue(groupRole == null || groupRole < 0, "暂无查看权限");

        // 成员只能查自己，其他角色可以查所有
        if (groupRolePermissionMin.contains(groupRole)) {
            request.setUcDoctorId(request.getUcUserId());
        } else {
            request.setUcDoctorId(null);
        }

        log.info("查询团队成员列表参数：{}", request);
        Page<DoctorTeamPatientResponse> page = new Page<>(request.getPageNo(), request.getPageSize());
        IPage<DoctorTeamPatientResponse> resultPage = this.baseMapper.selectDoctorTeamPatientList(page, request);

        return new PageResult<>(resultPage.getRecords(), (int) resultPage.getTotal(), (int) resultPage.getSize(), (int) resultPage.getCurrent());
    }

    @Override
    public PageResult<DoctorTeamDetailResponse> listDoctorTeam(DoctorTeamRequest request) {
        IPage<DrTeam> page = this.page(new Page<>(request.getPageNo(), request.getPageSize()),
                Wrappers.<DrTeam>lambdaQuery()
                        .eq(DrTeam::getDeleteFlag, YesNoEnum.NO.getValue())
                        .eq(DrTeam::getIsDeleted, YesNoEnum.NO.getValue())
                        .eq(DrTeam::getDismissFlag, YesNoEnum.NO.getValue())
                        .like(StrUtil.isNotEmpty(request.getTeamLeaderName()), DrTeam::getTeamLeaderName, request.getTeamLeaderName())
                        .in(CollectionUtil.isNotEmpty(request.getTeamIds()), DrTeam::getId, request.getTeamIds()).orderByDesc(DrTeam::getId));

        // 转为DoctorTeamDetailResponse
        if (page.getTotal() > 0) {
            List<DoctorTeamDetailResponse> doctorTeamDetailResponses = page.getRecords().stream().map(drTeam -> {
                DoctorTeamDetailResponse response = new DoctorTeamDetailResponse();
                BeanUtils.copyProperties(drTeam, response);
                return response;
            }).collect(Collectors.toList());
            return new PageResult<>(doctorTeamDetailResponses, (int) page.getTotal(), (int) page.getSize(), (int) page.getCurrent());
        }
        return new PageResult<>(new ArrayList<>(), (int) page.getTotal(), (int) page.getSize(), (int) page.getCurrent());
    }

    @Transactional
    @Override
    public String addInstructor(DoctorTeamAddInstructorRequest request) {
        log.info("/inner/team/addInstructor：request.teamSize={}", request.getTeamIds().size());
        // 校验团队信息
        List<DrTeam> drTeams = this.listByIds(request.getTeamIds());
        AssertUtils.notTrue(CollectionUtil.isEmpty(drTeams), "未查询到团队信息");
        // 查询医生信息 只有认证备案的的才能使用团队功能  获取部门名称  获取医院名称
        Doctor doctor = doctorMapper.selectById(request.getDoctorId());
        if (DoctorConstants.SETTLEMENT_USER_REAL_NAME_STATUS_PASS != doctor.getStatus() || !DoctorConstants.USE_INNER_EXTERNAL.equals(doctor.getRecordStatus())) {
            throw new BusinessException(ExceptionCodes.NO_RECORD);
        }

        // 校验其他逻辑
        List<DrTeamMember> allMembers = checkParamEffective(drTeams, request);

        Department department = departmentDao.get(doctor.getDepartmentId());
        Hospital hospital = hospitalDao.get(doctor.getHospitalId());

        // 将 allMembers 按teamId 分组
        Map<Long, List<DrTeamMember>> teamMemberMap = allMembers.stream().collect(Collectors.groupingBy(DrTeamMember::getTeamId));
        List<DrTeamMember> members = new ArrayList<>();
        drTeams.forEach(drTeam -> {
            // 医生团队成员人数 + 1
            // drTeam.setMemberCount(drTeam.getMemberCount() + 1);
            // 重新计算团队成员数
            drTeam.setMemberCount(teamMemberMap.getOrDefault(drTeam.getId(), new ArrayList<>()).size() + 1);

            // 构建添加上级专家的drTeamMember
            DrTeamMember drTeamMember = buildDrTeamMember(request, drTeam, doctor, department, hospital);
            members.add(drTeamMember);
        });

        // 更新医生团队信息和团队成员信息
        this.updateBatchById(drTeams);
        drTeamMemberService.saveBatch(members);

        // 处理加入群组和通知
        doHandleJoinGroupAndNotice(doctor, drTeams);

        // 处理医生团队变更记录
        affiliationChangeLogHandler.doHandleRecordDoctorTeamsChange(doctor.getUcUserId(), request.getTeamIds(), 0L, "加入上级专家");

        return "success";
    }

    @Override
    public String initDoctorTeamAffiliation(String request) {
        if (!Objects.equals(request, "initDoctorTeamAffiliation")) {
            log.error("无权限操作initDoctorTeamAffiliation");
            return "无操作权限";
        }

        // 查询所有未解散的医生团队
        List<DrTeam> drTeams = this.list(Wrappers.<DrTeam>lambdaQuery()
                .eq(DrTeam::getDeleteFlag, YesNoEnum.NO.getValue())
                .eq(DrTeam::getIsDeleted, YesNoEnum.NO.getValue())
                .eq(DrTeam::getDismissFlag, YesNoEnum.NO.getValue()));

        List<DrTeamMember> allMembers = drTeamMemberService.list(Wrappers.<DrTeamMember>lambdaQuery()
                .in(DrTeamMember::getTeamId, drTeams.stream().map(DrTeam::getId).collect(Collectors.toList()))
                .eq(DrTeamMember::getDeleteFlag, YesNoEnum.NO.getValue())
                .eq(DrTeamMember::getExitFlag, YesNoEnum.NO.getValue())
                .eq(DrTeamMember::getIsDeleted, YesNoEnum.NO.getValue())
                .select(DrTeamMember::getTeamId, DrTeamMember::getUcMemberId, DrTeamMember::getMemberType, DrTeamMember::getJoinTime));

        log.info("查询出待初始化医生团队数量：initDoctorTeamAffiliation: drTeams.size={}, allMembers.size={}", drTeams.size(), allMembers.size());
        Integer count = affiliationChangeLogHandler.doHandleInitDoctorTeamAffiliation(drTeams, allMembers);
        return "initDoctorTeamAffiliation success init count=" + count + "drTeams.size=" + drTeams.size() + "allMembers.size=" + allMembers.size();
    }

    @Override
    public DoctorTeamDataInfoResponse getDoctorTeamDataInfo(DoctorTeamDataRequest doctorTeamDataRequest) {
        // 参数校验
        Integer role = UserUtil.getRole();
        Long userId = UserUtil.getUserId();
        DoctorTeamDetailResponse drTeamInfo = checkDoctorTeamDataParams(doctorTeamDataRequest);
        DoctorTeamDataInfoResponse response = new DoctorTeamDataInfoResponse();
        response.setTeamType(drTeamInfo.getTeamType()).setTeamId(doctorTeamDataRequest.getTeamId())
                .setTeamName(drTeamInfo.getTeamName()).setTeamleaderId(drTeamInfo.getTeamLeaderId())
                .setPermission(getDataPermission(role, drTeamInfo, userId));
        if (response.getPermission() == DoctorTeamDataInfoResponse.PERMISSION_MIN) {
            // 最低权限时 只查询自己的数据
            doctorTeamDataRequest.setUcDoctorIds(Collections.singletonList(userId));
        }

        List<TeamDataIndicatorsResponse> teamDataList = new ArrayList<>();
        response.setTeamDataList(teamDataList);

        // 查询数据  处理返回结果
        if (drTeamInfo.getTeamType().equals(DrTeam.TEAM_TYPE_NORMAL)) {
            // 老团队处理
            AssertUtils.notTrue(doctorTeamDataRequest.getDateType().equals(DateTypeEnum.ALL.getValue()), "老团队暂不支持累计数据统计");
            AssertUtils.notTrue(doctorTeamDataRequest.getDateType().equals(DateTypeEnum.CUSTOM.getValue()), "老团队暂不支持自定义数据统计");
            TeamDataResponse teamData = getTeamData(doctorTeamDataRequest);

            // 此处老患者团队数据统计  延用老的枚举类  desc和新的展示不一样，不能直接用枚举值的desc字段  暂时写死
            setOldDoctorTeamResponse(teamDataList, teamData);

            // 处理链接跳转  以及成员
            setLinkUrlInfo(response, userId, doctorTeamDataRequest);
            return response;
        }

        // 新团队处理
        TeamIndicatorsAllResponse newDoctorTeamDataInfo = this.getNewDoctorTeamDataInfo(doctorTeamDataRequest);
        setNewDoctorTeamResponse(teamDataList, newDoctorTeamDataInfo);

        // 处理链接跳转  以及成员
        setLinkUrlInfo(response, userId, doctorTeamDataRequest);

        return response;
    }

    private void setLinkUrlInfo(DoctorTeamDataInfoResponse response, Long userId, DoctorTeamDataRequest request) {
        Doctor doctor = doctorMapper.selectOne(Wrappers.<Doctor>lambdaQuery().eq(Doctor::getUcUserId, userId));
        // 老团队： 无论权限如何 都跳转团队明细    新团队：当为医生 且 为团队成员时, 跳转对应的明细3级页面
        if (response.getPermission() == DoctorTeamDataInfoResponse.PERMISSION_MAX) {
            // 跳转 团队明细页面
            response.getTeamDataList().forEach(indicators -> indicators.setLinkUrl(String.format(DoctorConstants.LINK_URL_COMMON, indicators.getDataType(), request.getDateType(), request.getTeamId())));
            return;
        }
        // 处理跳转到4个不同的三级页面  同时跳转箭头去掉  只保留这四个指标
        response.getTeamDataList().forEach(indicators -> handleMemberLinkUrl(doctor.getId(), request, indicators));
    }

    private void handleMemberLinkUrl(Long userId, DoctorTeamDataRequest request, TeamDataIndicatorsResponse indicators) {
        DataTypeEnum dataTypeEnum = DataTypeEnum.getByValue(indicators.getDataType());
        switch (dataTypeEnum) {
            // 复诊预约和服务患者 不跳转
            case TYPE_RESERVE:
            case TYPE_PATIENT_SERVICE:
                indicators.setIndicatorsDetailFlag(TeamDataIndicatorsResponse.INDICATORS_DETAIL_FLAG_NO);
                break;
            case TYPE_CONSULT:
                indicators.setLinkUrl(String.format(DoctorConstants.LINK_URL_CONSULT, indicators.getDataType(), request.getDateType(), userId, request.getTeamId()));
                break;
            case TYPE_RECOM:
                indicators.setLinkUrl(String.format(DoctorConstants.LINK_URL_RECOM, indicators.getDataType(), request.getDateType(), userId, request.getTeamId()));
                break;
            case TYPE_SCALE:
                indicators.setLinkUrl(String.format(DoctorConstants.LINK_URL_SCALE, indicators.getDataType(), request.getDateType(), userId, request.getTeamId()));
                break;
            case TYPE_PATIENT_CASE:
                indicators.setLinkUrl(String.format(DoctorConstants.LINK_URL_PATIENT_CASE, indicators.getDataType(), request.getDateType(), userId, request.getTeamId()));
                break;
            default:
                break;
        }
    }

    private void setOldDoctorTeamResponse(List<TeamDataIndicatorsResponse> teamDataList, TeamDataResponse teamData) {
        teamDataList.add(new TeamDataIndicatorsResponse().setIndicatorsName(DataTypeEnum.NEW_PATIENT.getDescription()).setIndicatorsValue(teamData.getPatientCnt())
                .setIndicatorsDetailFlag(TeamDataIndicatorsResponse.INDICATORS_DETAIL_FLAG_NO).setDataType(DataTypeEnum.NEW_PATIENT.getValue()));
        teamDataList.add(new TeamDataIndicatorsResponse().setIndicatorsName(DataTypeEnum.TYPE_CONSULT.getNewDesc()).setIndicatorsValue(teamData.getInterviewCnt())
                .setIndicatorsDetailFlag(TeamDataIndicatorsResponse.INDICATORS_DETAIL_FLAG_YES).setDataType(DataTypeEnum.INTERVIEW.getValue()));
        teamDataList.add(new TeamDataIndicatorsResponse().setIndicatorsName("处方数").setIndicatorsValue(teamData.getRecomCnt())
                .setIndicatorsDetailFlag(TeamDataIndicatorsResponse.INDICATORS_DETAIL_FLAG_YES).setDataType(DataTypeEnum.RECOM.getValue()));
        teamDataList.add(new TeamDataIndicatorsResponse().setIndicatorsName("复诊预约数").setIndicatorsValue(teamData.getOfflineInterviewCnt())
                .setIndicatorsDetailFlag(TeamDataIndicatorsResponse.INDICATORS_DETAIL_FLAG_YES).setDataType(DataTypeEnum.OFFLINE_INTERVIEW.getValue()));
    }

    private void setNewDoctorTeamResponse(List<TeamDataIndicatorsResponse> teamDataList, TeamIndicatorsAllResponse newDoctorTeamDataInfo) {
        teamDataList.add(new TeamDataIndicatorsResponse().setIndicatorsDetailFlag(TeamDataIndicatorsResponse.INDICATORS_DETAIL_FLAG_NO)
                .setDataType(DataTypeEnum.TYPE_PATIENT_CNT.getValue()).setIndicatorsName(DataTypeEnum.TYPE_PATIENT_CNT.getDescription()).setIndicatorsValue(newDoctorTeamDataInfo.getPatientCnt()));
        teamDataList.add(new TeamDataIndicatorsResponse().setIndicatorsDetailFlag(TeamDataIndicatorsResponse.INDICATORS_DETAIL_FLAG_YES)
                .setDataType(DataTypeEnum.TYPE_CONSULT.getValue()).setIndicatorsName(DataTypeEnum.TYPE_CONSULT.getNewDesc()).setIndicatorsValue(newDoctorTeamDataInfo.getInterviewCnt()));
        teamDataList.add(new TeamDataIndicatorsResponse().setIndicatorsDetailFlag(TeamDataIndicatorsResponse.INDICATORS_DETAIL_FLAG_YES)
                .setDataType(DataTypeEnum.TYPE_RECOM.getValue()).setIndicatorsName(DataTypeEnum.TYPE_RECOM.getDescription()).setIndicatorsValue(newDoctorTeamDataInfo.getRecomCnt()));
        teamDataList.add(new TeamDataIndicatorsResponse().setIndicatorsDetailFlag(TeamDataIndicatorsResponse.INDICATORS_DETAIL_FLAG_YES)
                .setDataType(DataTypeEnum.TYPE_SCALE.getValue()).setIndicatorsName(DataTypeEnum.TYPE_SCALE.getDescription()).setIndicatorsValue(newDoctorTeamDataInfo.getScaleRecordCnt()));
        teamDataList.add(new TeamDataIndicatorsResponse().setIndicatorsDetailFlag(TeamDataIndicatorsResponse.INDICATORS_DETAIL_FLAG_YES)
                .setDataType(DataTypeEnum.TYPE_RESERVE.getValue()).setIndicatorsName(DataTypeEnum.TYPE_RESERVE.getDescription()).setIndicatorsValue(newDoctorTeamDataInfo.getReserveCnt()));
        teamDataList.add(new TeamDataIndicatorsResponse().setIndicatorsDetailFlag(TeamDataIndicatorsResponse.INDICATORS_DETAIL_FLAG_YES)
                .setDataType(DataTypeEnum.TYPE_PATIENT_SERVICE.getValue()).setIndicatorsName(DataTypeEnum.TYPE_PATIENT_SERVICE.getDescription()).setIndicatorsValue(newDoctorTeamDataInfo.getServicePatientCnt()));
        teamDataList.add(new TeamDataIndicatorsResponse().setIndicatorsDetailFlag(TeamDataIndicatorsResponse.INDICATORS_DETAIL_FLAG_YES)
                .setDataType(DataTypeEnum.TYPE_PATIENT_CASE.getValue()).setIndicatorsName(DataTypeEnum.TYPE_PATIENT_CASE.getDescription()).setIndicatorsValue(newDoctorTeamDataInfo.getShareCaseCnt()));
    }

    private Integer getDataPermission(Integer role, DoctorTeamDetailResponse drTeamInfo, Long userId) {
        // 新团队 且医生 且 为角色为普通成员时, 最低权限  其他 查询团队数据权限
        if (!drTeamInfo.getTeamType().equals(DrTeam.TEAM_TYPE_NORMAL) && AccountTypeEnum.isDoctor(role)) {
            Integer groupRole = drTeamInfo.getGroupRole(userId);
            if (DoctorTeamRoleEnum.isMember(groupRole)) {
                return DoctorTeamDataInfoResponse.PERMISSION_MIN;
            }
        }
        return DoctorTeamDataInfoResponse.PERMISSION_MAX;
    }

    private DoctorTeamDetailResponse checkDoctorTeamDataParams(DoctorTeamDataRequest request) {
        AssertUtils.notTrue(request.getTeamId() == null, "团队ID不能为空");
        DateTypeEnum dateTypeEnum = DateTypeEnum.getByValue(request.getDateType());
        AssertUtils.notTrue(dateTypeEnum == null, "时间类型错误");

        if (request.getDateType().equals(DateTypeEnum.CUSTOM.getValue())) {
            AssertUtils.notTrue(request.getStartTime() == null, "自定义开始时间不能为空");
            AssertUtils.notTrue(request.getEndTime() == null, "自定义开始时间不能为空");
        } else {
            // 清空数据  重新赋值
            DateDTO startAndEndDate = TimeDimensionUtil.getStartAndEndByType(request.getDateType());
            request.setStartTime(startAndEndDate.getStartTime()).setEndTime(startAndEndDate.getEndTime());
        }

        List<DoctorTeamDetailResponse> responses = this.listTeamInfos(Lists.newArrayList(request.getTeamId()));
        AssertUtils.notTrue(CollectionUtil.isEmpty(responses), "未查询到团队信息");
        DoctorTeamDetailResponse drTeamInfo = responses.get(0);
        AssertUtils.notTrue(drTeamInfo.getDismissFlag() == 1, "团队已解散");

        return drTeamInfo;
    }

    @Override
    public DoctorTeamDataDetailResponse getDoctorTeamDataDetail(DoctorTeamDataRequest doctorTeamDataRequest) {
        Integer role = UserUtil.getRole();
        AssertUtils.notTrue(!AccountTypeEnum.isDoctor(role) && !AccountTypeEnum.isAssistant(role), "暂无权限");
        Long userId = UserUtil.getUserId();

        // 参数校验
        DoctorTeamDetailResponse drTeamInfo = checkDoctorTeamDataParams(doctorTeamDataRequest);
        DoctorTeamDataDetailResponse response = new DoctorTeamDataDetailResponse();
        response.setTeamType(drTeamInfo.getTeamType()).setTeamId(doctorTeamDataRequest.getTeamId()).setTeamName(drTeamInfo.getTeamName())
                .setTeamleaderId(drTeamInfo.getTeamLeaderId()).setDataType(doctorTeamDataRequest.getDataType()).setDataTypeValue(DataTypeEnum.getByValue(doctorTeamDataRequest.getDataType()).getDescription());
        List<TeamDataIndicatorsDetailResponse> teamDataList = new ArrayList<>();
        response.setTeamDataDetailList(teamDataList);

        // 处理权限  BD按管理员的权限查看所有  医生按角色 团员看自己  其他看所有
        boolean maxPermission = doHandlePermission(doctorTeamDataRequest, role, drTeamInfo, userId);

        // 查询数据
        handleSelectTeamData(doctorTeamDataRequest, drTeamInfo, teamDataList);

        // 补充数据完整  若权限为个人  如果没有数据则补充一条    若权限为管理员  则补充团队其他未查询到数据的医生   同时补充身份信息
        supplementTeamDataIntegrity(teamDataList, drTeamInfo, maxPermission, userId, role, doctorTeamDataRequest);

        // 处理排序
        sortTeamData(teamDataList, doctorTeamDataRequest.getSort());
        response.setTotalIndicatorsValue(teamDataList.stream().map(TeamDataIndicatorsDetailResponse::getIndicatorsValue).reduce(BigDecimal.ZERO, BigDecimal::add));

        return response;

    }

    private void sortTeamData(List<TeamDataIndicatorsDetailResponse> teamDataList, Integer sort) {
        if (CollectionUtil.isEmpty(teamDataList)) {
            return;
        }
        // 默认按角色优先级 + 成员姓名排序
        if (sort == null || sort == DoctorTeamDataRequest.SORT_DEFAULT) {
            teamDataList.sort(Comparator
                    .comparing(TeamDataIndicatorsDetailResponse::getRole,
                            Comparator.nullsLast(Comparator.comparingInt(this::rolePriorityOrder)))
                    .thenComparing(TeamDataIndicatorsDetailResponse::getSortId)
            );
            return;
        }

        // 按指标值升序
        if (sort == DoctorTeamDataRequest.SORT_ASC) {
            teamDataList.sort(Comparator.comparing(
                    TeamDataIndicatorsDetailResponse::getIndicatorsValue,
                    Comparator.nullsLast(BigDecimal::compareTo)
            ));
            return;
        }

        // 按指标值降序
        if ((sort == DoctorTeamDataRequest.SORT_DESC)) {
            teamDataList.sort(Comparator.comparing(
                    TeamDataIndicatorsDetailResponse::getIndicatorsValue,
                    Comparator.nullsLast(BigDecimal::compareTo)
            ).reversed());
        }

    }

    private int rolePriorityOrder(Integer role) {
        // 你可以用枚举或常量替代 magic number
        if (role == null) {
            return 999;
        }
        DoctorTeamRoleEnum roleEnum = DoctorTeamRoleEnum.getByCode(role);
        if (roleEnum == null) {
            return 999;
        }
        switch (roleEnum) {
            case LEADER: return 0;
            case MANAGER: return 1;
            case INSTRUCTOR: return 2;
            default: return 99;
        }
    }

    private void handleSelectTeamData(DoctorTeamDataRequest doctorTeamDataRequest, DoctorTeamDetailResponse drTeamInfo, List<TeamDataIndicatorsDetailResponse> teamDataList) {
        if (drTeamInfo.getTeamType().equals(DrTeam.TEAM_TYPE_NORMAL)) {
            // 老团队处理
            AssertUtils.notTrue(!DataTypeEnum.isOldTeamDataType(doctorTeamDataRequest.getDataType()), "老团队指标类型错误");
            AssertUtils.notTrue(doctorTeamDataRequest.getDateType().equals(DateTypeEnum.CUSTOM.getValue()), "老团队暂不支持自定义统计");
            AssertUtils.notTrue(doctorTeamDataRequest.getDateType().equals(DateTypeEnum.ALL.getValue()), "老团队暂不支持累计统计");
            List<DoctorTeamDataResponse> teamDataInfoDetail = this.getTeamDataInfoDetail(doctorTeamDataRequest);
            log.info("老团队查询数据明细结果：teamDataInfoDetail:{}", teamDataInfoDetail);

            // 老团队  处理成返回体格式
            teamDataInfoDetail.forEach(i -> {
                TeamDataIndicatorsDetailResponse teamDataIndicatorsDetailResponse = new TeamDataIndicatorsDetailResponse();
                teamDataList.add(teamDataIndicatorsDetailResponse);

                teamDataIndicatorsDetailResponse.setMemberId(i.getDoctorId()).setMemberName(i.getDoctorName())
                        .setIndicatorsValue(getOldIndicatorsValueByDataType(i, doctorTeamDataRequest.getDataType()));
            });
            return;
        }

        // 新团队处理  按医生汇总了数据  参数中已经过滤好了查询权限范围
        AssertUtils.notTrue(!DataTypeEnum.isNewTeamDataType(doctorTeamDataRequest.getDataType()), "新团队指标类型错误");
        List<TeamIndicatorsDetailResponse> teamDataInfoDetail = this.getNewDoctorTeamDataDetail(doctorTeamDataRequest);
        log.info("新团队查询数据明细结果：teamDataInfoDetail:{}", teamDataInfoDetail);

        // 新团队  处理成返回体格式 只有基本信息
        teamDataInfoDetail.forEach(i -> {
            TeamDataIndicatorsDetailResponse teamDataIndicatorsDetailResponse = new TeamDataIndicatorsDetailResponse();
            teamDataList.add(teamDataIndicatorsDetailResponse);

            teamDataIndicatorsDetailResponse.setMemberId(i.getMemberId()).setMemberName(i.getMemberName())
                    .setIndicatorsValue(getNewIndicatorsValueByDataType(i, doctorTeamDataRequest.getDataType()));
        });
    }

    private boolean doHandlePermission(DoctorTeamDataRequest doctorTeamDataRequest, Integer role, DoctorTeamDetailResponse drTeamInfo, Long userId) {
        if (AccountTypeEnum.isDoctor(role)) {
            // 查询医生在团队的角色
            Integer groupRole = drTeamInfo.getGroupRole(userId);
            if (DoctorTeamRoleEnum.isMember(groupRole)) {
                // 设置医生权限  通过该字段筛选查询范围
                doctorTeamDataRequest.setUcDoctorIds(Lists.newArrayList(userId));
                return false;
            }
        }
        return true;
    }

    private void supplementTeamDataIntegrity(List<TeamDataIndicatorsDetailResponse> teamDataList,
                                             DoctorTeamDetailResponse drTeamInfo, boolean maxPermission,
                                             Long userId, Integer role, DoctorTeamDataRequest request) {

        // 创建成员ID映射表
        Map<Long, TeamDataIndicatorsDetailResponse> existingMemberMap = teamDataList.stream()
                .collect(Collectors.toMap(TeamDataIndicatorsDetailResponse::getMemberId, Function.identity(), (existing, replacement) -> existing));

        // 本期需要查询快照数据  且根据日期筛选当时团队成员的快照  需要查询大数据表
        List<Long> snapshotDoctorIds = new ArrayList<>();
        if (!DateTypeEnum.ALL.getValue().equals(request.getDateType()) && request.getEndTime() != null && request.getStartTime() != null) {
            // 当不是累计时 需要通过开始结束时间 查询团队成员快照
            snapshotDoctorIds = dataAnalyseNewService.getTeamMemberIdsSnapshot(request);
        }
        log.info("查询团队成员快照结果：request={}, snapshotDoctorIds:{}", request, snapshotDoctorIds);

        Map<Long, DoctorTeamMemberResponse> doctorTeamMemberMap = drTeamInfo.getDoctorTeamMemberResponseList().stream()
                .collect(Collectors.toMap(DoctorTeamMemberResponse::getMemberId, Function.identity(),
                        (existing, replacement) -> {
                            if (existing.getExitFlag() < replacement.getExitFlag()) {
                                return existing;
                            }
                            // 冲突解决：保留 id 更大的记录
                            return existing.getId() > replacement.getId() ? existing : replacement;
                        }));

        // 先补充原数据的信息
        fillExistDataInfo(drTeamInfo, existingMemberMap, doctorTeamMemberMap);

        // 再根据权限补充其他 0 数据
        supplementEmptyData(teamDataList, drTeamInfo, maxPermission, userId, role, existingMemberMap, snapshotDoctorIds, doctorTeamMemberMap);
     }

    private void supplementEmptyData(List<TeamDataIndicatorsDetailResponse> teamDataList, DoctorTeamDetailResponse drTeamInfo,
                                     boolean maxPermission, Long userId, Integer role, Map<Long, TeamDataIndicatorsDetailResponse> existingMemberMap,
                                     List<Long> snapshotDoctorIds, Map<Long, DoctorTeamMemberResponse> doctorTeamMemberMap) {
        if (maxPermission) {
            // 管理员权限：确保所有团队成员都有数据     补充团队成员数据和团长数据   不区分是否已退出
            doctorTeamMemberMap.forEach((memberId, member) -> {
                if (CollectionUtil.isEmpty(snapshotDoctorIds) || snapshotDoctorIds.contains(member.getMemberId())) {
                    if (!existingMemberMap.containsKey(member.getMemberId())) {
                        teamDataList.add(createZeroDataRecord(member));
                    }
                }
            });
            // 补充团长数据
            if (!existingMemberMap.containsKey(drTeamInfo.getTeamLeaderId())) {
                teamDataList.add(createZeroDataRecord(drTeamInfo));
            }
        } else {
            // 个人权限：确保当前用户有数据
            if (AccountTypeEnum.isDoctor(role)) {
                // 处理当前用户是团长 且 数据中无   需要补充
                if (drTeamInfo.getUcTeamLeaderId().equals(userId) && !existingMemberMap.containsKey(drTeamInfo.getTeamLeaderId())) {
                    teamDataList.add(createZeroDataRecord(drTeamInfo));
                }
                // 处理当前用户是非团长  且 数据中无   需要补充
                DoctorTeamMemberResponse doctorTeamMemberResponse = drTeamInfo.getDoctorTeamMemberResponse(userId);
                if (doctorTeamMemberResponse != null && !existingMemberMap.containsKey(doctorTeamMemberResponse.getMemberId())) {
                    teamDataList.add(createZeroDataRecord(doctorTeamMemberResponse));
                }
            }
        }
    }

    private void fillExistDataInfo(DoctorTeamDetailResponse drTeamInfo, Map<Long, TeamDataIndicatorsDetailResponse> existingMemberMap, Map<Long, DoctorTeamMemberResponse> doctorTeamMemberMap) {
        existingMemberMap.forEach((doctorId, teamDataIndicatorsDetailResponse) -> {
            DoctorTeamMemberResponse member = doctorTeamMemberMap.get(doctorId);
            if (member != null) {
                // 如果不是团长  则从 成员表中获取信息
                teamDataIndicatorsDetailResponse.setMemberName(member.getMemberName())
                        .setHeadImage(member.getMemberHeadUrl())
                        .setSortId(member.getId())
                        .setRole(member.getExitFlag() == 0 ? member.getGroupRole() : -1)
                        // 未退团时 按角色显示  若退团显示 ‘已退团’
                        .setRoleName(getGroupRoleName(member.getGroupRole(), member.getExitFlag()));
            } else if (drTeamInfo.getTeamLeaderId().equals(doctorId)) {
                // 如果是团长
                teamDataIndicatorsDetailResponse.setMemberName(drTeamInfo.getTeamLeaderName())
                        .setHeadImage(drTeamInfo.getHeadImage())
                        .setSortId(0L)
                        .setRole(DoctorTeamRoleEnum.LEADER.getCode())
                        .setRoleName(DoctorTeamRoleEnum.LEADER.getValue());
            } else {
                log.error("数据异常, 团队中未查询到该成员信息：teamId:{}, doctorId={}", drTeamInfo.getId(), doctorId);
            }
        });
    }

    private TeamDataIndicatorsDetailResponse createZeroDataRecord(DoctorTeamDetailResponse drTeamInfo) {
        // 创建 空数据 团长
        return new TeamDataIndicatorsDetailResponse()
                .setMemberId(drTeamInfo.getTeamLeaderId())
                .setMemberName(drTeamInfo.getTeamLeaderName())
                .setHeadImage(drTeamInfo.getHeadImage())
                .setIndicatorsValue(BigDecimal.ZERO)
                .setSortId(0L)
                .setRole(DoctorTeamRoleEnum.LEADER.getCode())
                .setRoleName(DoctorTeamRoleEnum.LEADER.getValue());
    }

    private TeamDataIndicatorsDetailResponse createZeroDataRecord(DoctorTeamMemberResponse member) {
        // 创建空数据 非团长
        return new TeamDataIndicatorsDetailResponse()
                .setMemberId(member.getMemberId())
                .setMemberName(member.getMemberName())
                .setHeadImage(member.getDoctorHeadImg())
                .setIndicatorsValue(BigDecimal.ZERO)
                .setRole(member.getGroupRole())
                .setSortId(member.getId())
                // 团员时 不展示  有身份的才展示身份
                .setRoleName(getGroupRoleName(member.getGroupRole(), member.getExitFlag()));
    }

    private String getGroupRoleName(Integer groupRole, Integer exitFlag) {
        return Objects.equals(exitFlag, YesNoEnum.YES.getValue()) ? "已退团" : DoctorTeamRoleEnum.isMember(groupRole) ? StrUtil.EMPTY : DoctorTeamRoleEnum.getValueByCode(groupRole);
    }

    private BigDecimal getNewIndicatorsValueByDataType(TeamIndicatorsDetailResponse teamData, Integer dataType) {
        DataTypeEnum dataTypeEnum = DataTypeEnum.getByValue(dataType);
        if (teamData == null || dataTypeEnum == null) {
            return BigDecimal.ZERO;
        }
        switch (dataTypeEnum) {
            case TYPE_PATIENT_CNT:
                return teamData.getPatientCnt();
            case TYPE_CONSULT:
                return teamData.getInterviewCnt();
            case TYPE_RECOM:
                return teamData.getRecomCnt();
            case TYPE_SCALE:
                return teamData.getScaleRecordCnt();
            case TYPE_RESERVE:
                return teamData.getReserveCnt();
            case TYPE_PATIENT_SERVICE:
                return teamData.getServicePatientCnt();
            case TYPE_PATIENT_CASE:
                return teamData.getShareCaseCnt();
            default:
                break;
        }
        return BigDecimal.ZERO;
    }

    private BigDecimal getOldIndicatorsValueByDataType(DoctorTeamDataResponse teamData, Integer dataType) {
        DataTypeEnum dataTypeEnum = DataTypeEnum.getByValue(dataType);
        if (teamData == null || dataTypeEnum == null) {
            return BigDecimal.ZERO;
        }
        switch (dataTypeEnum) {
            case NEW_PATIENT:
                return teamData.getPatientCnt();
            case INTERVIEW:
                return teamData.getInterviewCnt();
            case RECOM:
                return teamData.getRecomCnt();
            case OFFLINE_INTERVIEW:
                return teamData.getOfflineInterviewCnt();
            default:
                break;
        }
        return BigDecimal.ZERO;
    }

    @Override
    public TeamIndicatorsAllResponse getNewDoctorTeamDataInfo(DoctorTeamDataRequest doctorTeamDataRequest) {
        TeamIndicatorsAllResponse newDoctorTeamDataInfo = new TeamIndicatorsAllResponse();
        try {
            newDoctorTeamDataInfo = dataAnalyseNewService.getNewDoctorTeamDataInfo(doctorTeamDataRequest);
            log.info("新团队数据 getNewDoctorTeamDataInfo, request={}, newDoctorTeamDataInfo:{}", doctorTeamDataRequest, newDoctorTeamDataInfo);
            if (newDoctorTeamDataInfo == null) {
                return newDoctorTeamDataInfo;
            }
            return newDoctorTeamDataInfo;
        } catch (Exception e) {
            log.error("新团队数据 getNewDoctorTeamDataInfo, request={}, error:{}", doctorTeamDataRequest, e);
        }
        return newDoctorTeamDataInfo;
    }

    @Override
    public List<TeamIndicatorsDetailResponse> getNewDoctorTeamDataDetail(DoctorTeamDataRequest doctorTeamDataRequest) {
        List<TeamIndicatorsDetailResponse> newDoctorTeamDataDetail = new ArrayList<>();
        try {
            newDoctorTeamDataDetail = dataAnalyseNewService.getNewDoctorTeamDataDetail(doctorTeamDataRequest);
            log.info("新团队数据 getNewDoctorTeamDataDetail, request={}, newDoctorTeamDataDetail:{}", doctorTeamDataRequest, newDoctorTeamDataDetail);
            if (newDoctorTeamDataDetail == null) {
                return newDoctorTeamDataDetail;
            }
        } catch (Exception e) {
            log.error("新团队数据 getNewDoctorTeamDataDetail, request={}, error:{}", doctorTeamDataRequest, e);
        }
        return newDoctorTeamDataDetail;
    }

    private <T> cn.strong.common.base.Page<T> prepareRequestAndPage(DoctorTeamCommonRequest request, Integer dataType) {
        request.setDataType(dataType);
        request.setPage(Math.max(1, request.getPage()));
        request.setPageSize(Math.max(1, request.getPageSize()));

        cn.strong.common.base.Page<T> page = new cn.strong.common.base.Page<>();
        page.setCurPage(request.getPage());
        page.setPageSize(request.getPageSize());
        page.setTotalSize(0);
        page.setDataList(new ArrayList<>());
        return page;
    }

    private <T> List<DoctorTeamSimpleDataResponse> fetchTeamSimpleData(DoctorTeamCommonRequest request, cn.strong.common.base.Page<T> emptyPage) {
        cn.strong.common.base.Page<DoctorTeamSimpleDataResponse> responsePage = dataAnalyseNewService.listDoctorTeamSimpleData(request);
        emptyPage.setTotalSize(responsePage != null ? responsePage.getTotalSize() : 0);
        log.info("新团队数据 doctorTeamCureConsultList fetchTeamSimpleData, request={}, 查询宽表结果：responsePage:{}", request, responsePage == null ? null : responsePage.getDataList());
        return responsePage != null ? responsePage.getDataList() : Collections.emptyList();
    }

    private Map<Long, CureConsultResponse> fetchCureConsultMap(List<DoctorTeamSimpleDataResponse> teamDataList) {
        List<Long> consultIds = teamDataList.stream()
                .map(DoctorTeamSimpleDataResponse::getBusinessId)
                .filter(Objects::nonNull)
                .map(Long::valueOf)
                .collect(Collectors.toList());

        if (CollectionUtil.isEmpty(consultIds)) {
            log.warn("新团队数据 doctorTeamCureConsultList fetchCureConsultMap, consultIds 为空");
            return Collections.emptyMap();
        }

        List<CureConsultResponse> consults = cureFeignPlus.getCureConsultByIds(consultIds);
        Map<Long, CureConsultResponse> map = consults != null
                ? consults.stream().collect(Collectors.toMap(CureConsultResponse::getId, Function.identity(), (a, b) -> a))
                : Collections.emptyMap();

        if (map.isEmpty() || map.size() != consultIds.size()) {
            Set<Long> foundIds = map.keySet();
            List<Long> missingIds = consultIds.stream()
                    .filter(id -> !foundIds.contains(id))
                    .collect(Collectors.toList());

            log.error("新团队数据 doctorTeamCureConsultList fetchCureConsultMap 数据不一致！共请求 {} 条，实际返回 {} 条，未查到的ID: {}",
                    consultIds.size(), map.size(), missingIds);
        }

        return map;
    }

    private Map<Long, Doctor> fetchDoctorMap(List<DoctorTeamSimpleDataResponse> doctorTeamSimpleDataResponses) {
        List<Long> doctorIds = doctorTeamSimpleDataResponses.stream().map(DoctorTeamSimpleDataResponse::getDoctorId).distinct().collect(Collectors.toList());
        List<Doctor> doctors = doctorMapper.selectByIds(doctorIds);
        return doctors.stream().collect(Collectors.toMap(Doctor::getUcUserId, Function.identity(), (a, b) -> a));
    }

    private Map<Long, Patient> fetchPatientMap(List<DoctorTeamSimpleDataResponse> doctorTeamSimpleDataResponses) {
        List<Long> ucPatientIds = doctorTeamSimpleDataResponses.stream().map(DoctorTeamSimpleDataResponse::getUcPatientId).distinct().collect(Collectors.toList());
        List<Patient> patients = patientMapper.selectList(Wrappers.<Patient>lambdaQuery().in(Patient::getUcUserId, ucPatientIds));
        return patients.stream().collect(Collectors.toMap(Patient::getUcUserId, Function.identity(), (a, b) -> a));
    }

    private List<DoctorTeamCureConsultResponse> buildConsultResponseList(
            List<DoctorTeamSimpleDataResponse> teamDataList,
            Map<Long, Doctor> doctorMap,
            Map<Long, Patient> patientMap,
            Map<Long, CureConsultResponse> consultMap) {

        if (consultMap.isEmpty()) {
            log.error("未查询到问诊数据");
            return Lists.newArrayList();
        }

        return teamDataList.stream().map(item -> {
            Long cureConsultId = Long.valueOf(item.getBusinessId());
            CureConsultResponse consult = consultMap.get(cureConsultId);
            if (consult == null) {
                log.error("未查询到该问诊数据, cureConsultId:{}", cureConsultId);
                return null;
            }

            DoctorTeamCureConsultResponse res = new DoctorTeamCureConsultResponse();
            // 设置医患信息
            res.setUcDoctorId(item.getDoctorId());
            res.setDoctorId(item.getDoctorId());
            res.setUcPatientId(item.getUcPatientId());

            res.setBusinessId(item.getBusinessId());
            res.setBusinessStatus(item.getBusinessStatus());
            res.setBusinessStatusValue(getBusinessStatusValue(item.getBusinessStatus(), item.getDataType()));
            res.setCureConsultId(cureConsultId);
            res.setCureConsultTime(consult.getStartTime());
            res.setConsultStatus(consult.getConsultStatus());
            res.setRefundStatus(consult.getRefundStatus());

            // 价格处理
            Integer price = consult.getPrice();
            BigDecimal priceYuan = price != null ? BigDecimal.valueOf(price).divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN) : BigDecimal.ZERO;
            res.setConsultPrice(priceYuan);
            res.setFormatConsultPrice(getFormatConsultPrice(priceYuan));

            // 医生信息
            Doctor doctor = doctorMap.get(consult.getDoctorId());
            if (doctor != null) {
                res.setDoctorId(doctor.getId());
                res.setUcDoctorId(doctor.getUcUserId());
                res.setDoctorName(doctor.getName());
                res.setDoctorHeadImg(ConfigUtil.getString("img.file.url") + doctor.getHeadUrl());
            }

            // 患者信息
            Patient patient = patientMap.get(consult.getPatientId());
            if (patient != null) {
                res.setUcPatientId(patient.getUcUserId());
                res.setPatientName(patient.getName());
                res.setNickName(patient.getNickName());
                res.setFormatPatientName(StrUtil.emptyToDefault(patient.getName(), patient.getNickName()));
            }

            return res;
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }

    private String getFormatConsultPrice(BigDecimal priceYuan) {
        if (priceYuan == null || BigDecimal.ZERO.compareTo(priceYuan) == 0) {
            return "免费";
        }
        return priceYuan.stripTrailingZeros().toPlainString() + "元/次";
    }


    private String getBusinessStatusValue(Integer businessStatus, Integer dataType) {
        DataTypeEnum dataTypeEnum = DataTypeEnum.getByValue(dataType);
        if (dataTypeEnum == null) {
            return  "";
        }
        /**
         * 业务状态：问诊状态值：1-进行中  2-已完成  3-超时退款   处方状态值：0-未购买 1-已购买 2-已售后   案例分享状态值：0-待审核  1-已审核
         */
        switch (dataTypeEnum) {
            case TYPE_CONSULT:
                switch (businessStatus) {
                    case 1:
                        return "进行中";
                    case 2:
                        return "已完成";
                    case 3:
                        return "超时退款";
                    default:
                        return "";
                }
            case TYPE_PATIENT_CASE:
                switch (businessStatus) {
                    case 0:
                        return "待审核";
                    case 1:
                        return "已审核";
                    default:
                        return "";
                }
            case TYPE_RECOM:
                switch (businessStatus) {
                    case 0:
                        return "未购买";
                    case 1:
                        return "已购买";
                    case 2:
                        return "已售后";
                    default:
                        return "";
                }
            default:
                return "";
        }
    }

    public cn.strong.common.base.Page<DoctorTeamCureConsultResponse> doctorTeamCureConsultList(DoctorTeamCommonRequest request) {

        // 1. 参数预处理 & 初始化分页对象
        cn.strong.common.base.Page<DoctorTeamCureConsultResponse> emptyPage = prepareRequestAndPage(request, DataTypeEnum.TYPE_CONSULT.getValue());

        // 2. 查询团队宽表数据
        List<DoctorTeamSimpleDataResponse> teamDataList = fetchTeamSimpleData(request, emptyPage);
        if (CollectionUtil.isEmpty(teamDataList)) {
            return emptyPage;
        }

        // 3. 查询医生 & 患者信息
        Map<Long, Doctor> doctorMap = fetchDoctorMap(teamDataList);
        Map<Long, Patient> patientMap = fetchPatientMap(teamDataList);

        // 4. 查询问诊数据
        Map<Long, CureConsultResponse> consultMap = fetchCureConsultMap(teamDataList);

        // 5. 封装返回数据
        List<DoctorTeamCureConsultResponse> resultList = buildConsultResponseList(teamDataList, doctorMap, patientMap, consultMap);

        emptyPage.setDataList(resultList);
        return emptyPage;
    }

    @Override
    public cn.strong.common.base.Page<DoctorTeamScaleResponse> doctorTeamScaleList(DoctorTeamCommonRequest request) {

        // 1. 参数预处理 & 初始化分页对象
        cn.strong.common.base.Page<DoctorTeamScaleResponse> emptyPage = prepareRequestAndPage(request, DataTypeEnum.TYPE_SCALE.getValue());

        // 2. 查询团队宽表数据
        List<DoctorTeamSimpleDataResponse> teamDataList = fetchTeamSimpleData(request, emptyPage);
        if (CollectionUtil.isEmpty(teamDataList)) {
            return emptyPage;
        }

        // 3. 查询医生 & 患者信息
        Map<Long, Doctor> doctorMap = fetchDoctorMap(teamDataList);
        Map<Long, Patient> patientMap = fetchPatientMap(teamDataList);

        // 4. 查询问卷数据
        Map<Long, ActivityRecordResponse> scaleRecordMap = new HashMap<>();
        Map<Long, FormResponse> scaleMap = fetchScaleInfoMap(teamDataList, scaleRecordMap);

        // 5. 封装返回数据
        List<DoctorTeamScaleResponse> resultList = buildScaleResponseList(teamDataList, doctorMap, patientMap, scaleMap, scaleRecordMap);

        emptyPage.setDataList(resultList);
        return emptyPage;

    }

    @Override
    public cn.strong.common.base.Page<DoctorTeamPatientCaseResponse> doctorTeamPatientCaseList(DoctorTeamCommonRequest request) {
        // 1. 参数预处理 & 初始化分页对象
        cn.strong.common.base.Page<DoctorTeamPatientCaseResponse> emptyPage = prepareRequestAndPage(request, DataTypeEnum.TYPE_PATIENT_CASE.getValue());

        // 2. 查询团队宽表数据
        List<DoctorTeamSimpleDataResponse> teamDataList = fetchTeamSimpleData(request, emptyPage);
        if (CollectionUtil.isEmpty(teamDataList)) {
            return emptyPage;
        }

        // 3. 查询医生 & 患者信息
        Map<Long, Doctor> doctorMap = fetchDoctorMap(teamDataList);
        Map<Long, Patient> patientMap = fetchPatientMap(teamDataList);

        // 4. 查询病例分享数据
        Map<Long, PatientCaseInfo> patientCaseMap = fetchPatientCaseMap(teamDataList);

        // 5. 封装返回数据
        List<DoctorTeamPatientCaseResponse> resultList = buildPatientCaseResponseList(teamDataList, doctorMap, patientMap, patientCaseMap);

        emptyPage.setDataList(resultList);
        return emptyPage;
    }

    @Override
    public cn.strong.common.base.Page<DoctorTeamRecommendResponse> doctorTeamRecommendList(DoctorTeamCommonRequest request) {
        // 1. 参数预处理 & 初始化分页对象
        cn.strong.common.base.Page<DoctorTeamRecommendResponse> emptyPage = prepareRequestAndPage(request, DataTypeEnum.TYPE_RECOM.getValue());

        // 2. 查询团队宽表数据
        List<DoctorTeamSimpleDataResponse> teamDataList = fetchTeamSimpleData(request, emptyPage);
        if (CollectionUtil.isEmpty(teamDataList)) {
            return emptyPage;
        }

        // 3. 查询医生 & 患者信息
        Map<Long, Doctor> doctorMap = fetchDoctorMap(teamDataList);
        Map<Long, Patient> patientMap = fetchPatientMap(teamDataList);

        // 4. 查询处方数据
        Map<String, DoctorTeamRecommendResponse> recomMap = fetchRecommendMap(teamDataList);

        // 5. 封装返回数据
        List<DoctorTeamRecommendResponse> resultList = buildRecommendResponseList(teamDataList, doctorMap, patientMap, recomMap);

        emptyPage.setDataList(resultList);
        return emptyPage;
    }

    private List<DoctorTeamRecommendResponse> buildRecommendResponseList(List<DoctorTeamSimpleDataResponse> teamDataList,
                                                                         Map<Long, Doctor> doctorMap, Map<Long, Patient> patientMap,
                                                                         Map<String, DoctorTeamRecommendResponse> recomMap) {
        if (recomMap.isEmpty()) {
            log.error("未查询到处方数据");
            return Lists.newArrayList();
        }

        return teamDataList.stream().map(item -> {
            String parentSn = item.getBusinessId();
            DoctorTeamRecommendResponse res = recomMap.get(parentSn);
            if (res == null) {
                log.error("未查询到该处方数据, parentSn:{}", parentSn);
                return null;
            }

            // 设置医患信息
            res.setUcDoctorId(item.getDoctorId());
            res.setDoctorId(item.getDoctorId());
            res.setUcPatientId(item.getUcPatientId());

            res.setBusinessId(item.getBusinessId());
            res.setBusinessStatus(item.getBusinessStatus());
            res.setBusinessStatusValue(getBusinessStatusValue(item.getBusinessStatus(), item.getDataType()));

            // 医生信息
            Doctor doctor = doctorMap.get(item.getUcDoctorId());
            if (doctor != null) {
                res.setDoctorId(doctor.getId());
                res.setUcDoctorId(doctor.getUcUserId());
                res.setDoctorName(doctor.getName());
                res.setDoctorHeadImg(ConfigUtil.getString("img.file.url") + doctor.getHeadUrl());
            }

            // 患者信息
            Patient patient = patientMap.get(item.getUcPatientId());
            if (patient != null) {
                res.setUcPatientId(patient.getUcUserId());
                res.setPatientName(patient.getName());
                res.setNickName(patient.getNickName());
                res.setFormatPatientName(StrUtil.emptyToDefault(patient.getName(), patient.getNickName()));

                // 处方需要特殊处理展示 患者名
                if (StrUtil.isNotEmpty(patient.getName())) {
                    res.setFormatPatientName(res.getFormatPatientName() + "患者");
                }
            }

            return res;
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }

    private List<DoctorTeamScaleResponse> buildScaleResponseList(List<DoctorTeamSimpleDataResponse> teamDataList,
                                                                 Map<Long, Doctor> doctorMap,
                                                                 Map<Long, Patient> patientMap,
                                                                 Map<Long, FormResponse> scaleMap,
                                                                 Map<Long, ActivityRecordResponse> activityRecordMap) {
        if (scaleMap.isEmpty()) {
            log.error("未查询到问卷相关数据");
            return Lists.newArrayList();
        }

        return teamDataList.stream().map(item -> {
            Long activityRecordId = Long.valueOf(item.getBusinessId());
            ActivityRecordResponse activityRecord = activityRecordMap.get(activityRecordId);
            if (activityRecord == null) {
                log.error("未查询到问卷相关数据, activityRecordId:{}", activityRecordId);
                return null;
            }

            DoctorTeamScaleResponse res = new DoctorTeamScaleResponse();
            // 设置医患信息
            res.setUcDoctorId(item.getDoctorId());
            res.setDoctorId(item.getDoctorId());
            res.setUcPatientId(item.getUcPatientId());

            res.setBusinessId(item.getBusinessId());
            FormResponse form = scaleMap.get(Long.valueOf(item.getBusinessId()));
            res.setActivityProjectScaleRecordId(activityRecordId).setScaleName(form == null ? StrUtil.EMPTY :form.getFormName());
            res.setSendTime(activityRecord.getCreatedAt());
            res.setScaleDetailUrl(String.format(scaleDetailUrl, activityRecord.getScaleId(), activityRecord.getScaleResultId()));

            // 医生信息
            Doctor doctor = doctorMap.get(item.getUcDoctorId());
            if (doctor != null) {
                res.setDoctorId(doctor.getId());
                res.setUcDoctorId(doctor.getUcUserId());
                res.setDoctorName(doctor.getName());
                res.setDoctorHeadImg(ConfigUtil.getString("img.file.url") + doctor.getHeadUrl());
            }

            // 患者信息
            Patient patient = patientMap.get(item.getUcPatientId());
            if (patient != null) {
                res.setUcPatientId(patient.getUcUserId());
                res.setPatientName(patient.getName());
                res.setNickName(patient.getNickName());
                res.setFormatPatientName(StrUtil.emptyToDefault(patient.getName(), patient.getNickName()));
            }

            return res;
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }

    private Map<Long, FormResponse> fetchScaleInfoMap(List<DoctorTeamSimpleDataResponse> teamDataList, Map<Long, ActivityRecordResponse> scaleRecordMap) {
        List<Long> activityRecordIds = teamDataList.stream()
                .map(DoctorTeamSimpleDataResponse::getBusinessId)
                .filter(Objects::nonNull)
                .map(Long::valueOf)
                .collect(Collectors.toList());

        if (CollectionUtil.isEmpty(activityRecordIds)) {
            return Collections.emptyMap();
        }

        List<ActivityRecordResponse> activityRecordResponses = activityProjectScaleRecordFeignPlus.getRecordByIds(activityRecordIds);
        if (CollectionUtil.isEmpty(activityRecordResponses)) {
            log.error("新团队数据 doctorTeamScaleList fetchScaleInfoMap, 获取问卷数据失败, activityRecordIds={}", activityRecordIds);
            return Collections.emptyMap();
        }
        Map<Long, ActivityRecordResponse> activityRecordIdToRecordMap = activityRecordResponses.stream()
                .collect(Collectors.toMap(ActivityRecordResponse::getId, Function.identity(), (a, b) -> a));
        if (CollectionUtil.isNotEmpty(activityRecordIdToRecordMap)) {
            scaleRecordMap.putAll(activityRecordIdToRecordMap);
        }

        List<Long> scaleIds = activityRecordResponses.stream()
                .map(ActivityRecordResponse::getScaleId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        List<FormResponse> formResponses = customFormFeignPlus.getFromListByIds(scaleIds);
        Map<Long, FormResponse> scaleIdToFormMap = formResponses.stream()
                .collect(Collectors.toMap(FormResponse::getId, Function.identity(), (a, b) -> a));

        if (CollectionUtil.isEmpty(scaleIdToFormMap)) {
            log.warn("新团队数据 doctorTeamScaleList fetchScaleInfoMap, 查询问卷基本信息结果为空, activityRecordIds={}, scaleIds={}", activityRecordIds, scaleIds);
            return Collections.emptyMap();
        }

        Map<Long, FormResponse> result = new HashMap<>();
        for (ActivityRecordResponse record : activityRecordResponses) {
            Long activityRecordId = record.getId();
            Long scaleId = record.getScaleId();
            FormResponse form = scaleIdToFormMap.get(scaleId);
            if (form != null) {
                result.put(activityRecordId, form);
            }
        }

        return result;
    }

    private Map<String, DoctorTeamRecommendResponse> fetchRecommendMap(List<DoctorTeamSimpleDataResponse> teamDataList) {
        // 父处方编号
        List<String> parentSns = teamDataList.stream()
                .map(DoctorTeamSimpleDataResponse::getBusinessId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        if (CollectionUtil.isEmpty(parentSns)) {
            log.warn("新团队数据 doctorTeamRecommendList fetchRecommendMap, parentSns 为空");
            return Collections.emptyMap();
        }

        List<DoctorTeamRecommendResponse> recommendResponses = recomFeignPlus.parentPrescriptionRecomList(parentSns);
        Map<String, DoctorTeamRecommendResponse> map = recommendResponses.stream().collect(Collectors.toMap(DoctorTeamRecommendResponse::getParentSn, Function.identity(), (a, b) -> a));

        if (map.isEmpty() || map.size() != parentSns.size()) {
            Set<String> foundIds = map.keySet();
            List<String> missingIds = parentSns.stream()
                    .filter(parentSn -> !foundIds.contains(parentSn))
                    .collect(Collectors.toList());

            log.error("新团队数据 doctorTeamRecommendList fetchRecommendMap 数据不一致！共请求 {} 条，实际返回 {} 条，未查到的ID: {}",
                    parentSns.size(), map.size(), missingIds);
        }

        return map;
    }


    private List<DoctorTeamPatientCaseResponse> buildPatientCaseResponseList(List<DoctorTeamSimpleDataResponse> teamDataList,
                                                                             Map<Long, Doctor> doctorMap,
                                                                             Map<Long, Patient> patientMap,
                                                                             Map<Long, PatientCaseInfo> patientCaseMap) {
        if (patientCaseMap.isEmpty()) {
            log.error("未查询到分享病例数据");
            return Lists.newArrayList();
        }

        // 查询团队数据
        List<Long> teamIds = patientCaseMap.values().stream().map(PatientCaseInfo::getDoctorTeamId).distinct().collect(Collectors.toList());
        List<DoctorTeamDetailResponse> responses = this.listTeamInfos(teamIds);
        Map<Long, DoctorTeamDetailResponse> teamMap = responses.stream().collect(Collectors.toMap(DoctorTeamDetailResponse::getId, Function.identity(), (a, b) -> a));

        return teamDataList.stream().map(item -> {
            Long patientCaseInfoId = Long.valueOf(item.getBusinessId());
            PatientCaseInfo patientCaseInfo = patientCaseMap.get(patientCaseInfoId);
            if (patientCaseInfo == null) {
                log.error("未查询到该分享病例的数据, patientCaseInfoId:{}", patientCaseInfoId);
                return null;
            }

            DoctorTeamPatientCaseResponse res = new DoctorTeamPatientCaseResponse();
            // 设置医患信息
            res.setUcDoctorId(item.getDoctorId());
            res.setDoctorId(item.getDoctorId());
            res.setUcPatientId(item.getUcPatientId());

            res.setBusinessId(item.getBusinessId());
            res.setBusinessStatus(item.getBusinessStatus());
            res.setBusinessStatusValue(getBusinessStatusValue(item.getBusinessStatus(), item.getDataType()));
            res.setPatientCaseInfoId(patientCaseInfoId);
            res.setShareTime(patientCaseInfo.getCreatedAt());
            res.setReviewerUcUserId(patientCaseInfo.getReviewerUcUserId());
            res.setReviewerRole(patientCaseInfo.getTeamMemberRole());
            res.setReviewName(getFormatReviewName(patientCaseInfo, teamMap.get(patientCaseInfo.getDoctorTeamId())));

            // 医生信息
            Doctor doctor = doctorMap.get(item.getUcDoctorId());
            if (doctor != null) {
                res.setDoctorId(doctor.getId());
                res.setUcDoctorId(doctor.getUcUserId());
                res.setDoctorName(doctor.getName());
                res.setDoctorHeadImg(ConfigUtil.getString("img.file.url") + doctor.getHeadUrl());
            }

            // 患者信息
            Patient patient = patientMap.get(item.getUcPatientId());
            if (patient != null) {
                res.setUcPatientId(patient.getUcUserId());
                res.setPatientName(patient.getName());
                res.setNickName(patient.getNickName());
                res.setFormatPatientName(StrUtil.emptyToDefault(patient.getName(), patient.getNickName()));
            }

            return res;
        }).filter(Objects::nonNull).collect(Collectors.toList());
    }

    private String getFormatReviewName(PatientCaseInfo patientCaseInfo, DoctorTeamDetailResponse teamInfo) {
        // 周坚红(团长)    为 0 时展示团长  默认展示团长
        if (teamInfo == null) {
            log.error("未查询到团队信息, teamId:{}", patientCaseInfo.getDoctorTeamId());
            return StrUtil.EMPTY;
        }
        Long reviewerUcUserId = patientCaseInfo.getReviewerUcUserId();
        if (reviewerUcUserId != null && reviewerUcUserId != 0L) {
            DoctorTeamMemberResponse memberResponse = teamInfo.getDoctorTeamMemberResponse(reviewerUcUserId);
            if (memberResponse != null) {
                return memberResponse.getMemberName() + "(" + DoctorTeamRoleEnum.getValueByCode(patientCaseInfo.getTeamMemberRole()) + ")";
            }
        }
        return teamInfo.getTeamLeaderName() + "(团长)";
    }

    private Map<Long, PatientCaseInfo> fetchPatientCaseMap(List<DoctorTeamSimpleDataResponse> teamDataList) {
        List<Long> patientCaseIds = teamDataList.stream()
                .map(DoctorTeamSimpleDataResponse::getBusinessId)
                .filter(Objects::nonNull)
                .map(Long::valueOf)
                .collect(Collectors.toList());

        if (CollectionUtil.isEmpty(patientCaseIds)) {
            log.warn("新团队数据 doctorTeamPatientCaseList fetchPatientCaseMap, patientCaseIds 为空");
            return Collections.emptyMap();
        }

        List<PatientCaseInfo> patientCaseInfos = patientCaseInfoService.listByIds(patientCaseIds);
        Map<Long, PatientCaseInfo> map = patientCaseInfos != null
                ? patientCaseInfos.stream().collect(Collectors.toMap(PatientCaseInfo::getId, Function.identity(), (a, b) -> a))
                : Collections.emptyMap();

        if (map.isEmpty() || map.size() != patientCaseIds.size()) {
            Set<Long> foundIds = map.keySet();
            List<Long> missingIds = patientCaseIds.stream()
                    .filter(id -> !foundIds.contains(id))
                    .collect(Collectors.toList());

            log.error("新团队数据 doctorTeamPatientCaseList fetchPatientCaseMap 数据不一致！共请求 {} 条，实际返回 {} 条，未查到的ID: {}",
                    patientCaseIds.size(), map.size(), missingIds);
        }

        return map;
    }

    private List<DrTeamMember> checkParamEffective(List<DrTeam> drTeams, DoctorTeamAddInstructorRequest request) {
        // 校验团队已解散
        List<Long> dismissTeamIds = drTeams.stream().filter(DrTeam::getDismissFlag).map(BaseEntity::getId).collect(Collectors.toList());
        AssertUtils.notTrue(CollectionUtil.isNotEmpty(dismissTeamIds), "团队已解散, teamIds=" + dismissTeamIds);

        if (drTeams.size() <  request.getTeamIds().size()) {
            // 找出没查出数据的doctorTeamId
            List<Long> selectTeamIds = drTeams.stream().map(BaseEntity::getId).collect(Collectors.toList());
            List<Long> notSelectTeamIds = request.getTeamIds().stream().filter(teamId -> !selectTeamIds.contains(teamId)).collect(Collectors.toList());
            log.error("未查询到团队信息：{}", notSelectTeamIds);
            AssertUtils.notTrue(CollectionUtil.isNotEmpty(notSelectTeamIds), "未查询到团队信息:" + notSelectTeamIds);
        }

        List<DrTeamMember> allMembers = drTeamMemberService.list(Wrappers.<DrTeamMember>lambdaQuery()
                .in(DrTeamMember::getTeamId, request.getTeamIds())
                .eq(DrTeamMember::getDeleteFlag, false)
                .eq(DrTeamMember::getExitFlag, 0)
                .eq(DrTeamMember::getIsDeleted, false));

        // 校验群成员人数  memberCount
        Map<Long, List<DrTeamMember>> doctorTeamMap = allMembers.stream().filter(member -> member.getMemberType().equals(UserTypeEnum.DOCTOR.getValue())).collect(Collectors.groupingBy(DrTeamMember::getTeamId));
        // 校验团队成员数 doctorTeamMap  不能通过memberCount 校验 只统计医生数量
        List<DrTeam> overSizeTeamMemberCount = drTeams.stream().filter(drTeam -> doctorTeamMap.getOrDefault(drTeam.getId(), new ArrayList<>()).size() >= teamMemberLimit).collect(Collectors.toList());
        AssertUtils.notTrue(CollectionUtil.isNotEmpty(overSizeTeamMemberCount), "团队成员数已满, teamMemberLimit=" + teamMemberLimit + "teamId=" + overSizeTeamMemberCount.stream().map(DrTeam::getId).collect(Collectors.toList()));

        // 查询团队所有上级专家，如果存在该用户已经是上级专家的报错
        List<DrTeamMember> instructorsDrTeamMembers = drTeamMemberService.list(Wrappers.<DrTeamMember>lambdaQuery()
                .in(DrTeamMember::getTeamId, request.getTeamIds())
                .eq(DrTeamMember::getMemberType, UserTypeEnum.DOCTOR.getValue())
                .eq(DrTeamMember::getGroupRole, DoctorTeamRoleEnum.INSTRUCTOR.getCode())
                .eq(DrTeamMember::getDeleteFlag, false)
                .eq(DrTeamMember::getExitFlag, 0)
                .eq(DrTeamMember::getIsDeleted, false));

        if (CollectionUtil.isNotEmpty(instructorsDrTeamMembers)) {
            // 首先校验被添加的用户是否是上级专家
            List<DrTeamMember> instructors = instructorsDrTeamMembers.stream().filter(i -> i.getMemberId().equals(request.getDoctorId())).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(instructors)) {
                Set<Long> instructorsTeamIds = instructors.stream().map(DrTeamMember::getTeamId).collect(Collectors.toSet());
                log.error("该用户已经是上级专家：{}, 团队id={}", request.getDoctorId(), instructorsTeamIds);
                AssertUtils.notTrue(true, "该用户已经是上级专家, 团队id=" + instructorsTeamIds);
            }

            // 其次校验每个团队的上级专家的数量是否超过限制
            Map<Long, List<DrTeamMember>> teamMemberMap = instructorsDrTeamMembers.stream().collect(Collectors.groupingBy(DrTeamMember::getTeamId));
            List<Long> overLimitTeamIds = teamMemberMap.entrySet().stream().filter(entry -> entry.getValue().size() >= joinTeamConfig.getTeamMaxCountInstructor()).map(Map.Entry::getKey).collect(Collectors.toList());
            if (CollectionUtil.isNotEmpty(overLimitTeamIds)) {
                log.error("团队上级专家数量超过限制：{}", overLimitTeamIds);
                AssertUtils.notTrue(true, "团队上级专家数量超过限制:" + overLimitTeamIds);
            }
        }

        // 上级专家不能设置  只能直接加入就是上级专家
        List<DrTeamMember> instructorsExist = allMembers.stream().filter(i -> i.getMemberId().equals(request.getDoctorId())
                && i.getMemberType().equals(UserTypeEnum.DOCTOR.getValue())).collect(Collectors.toList());
        if (CollectionUtil.isNotEmpty(instructorsExist)) {
            Set<Long> existTeamIds = instructorsExist.stream().map(DrTeamMember::getTeamId).collect(Collectors.toSet());
            log.error("上级专家只能添加 不能设置 teamIds={}", existTeamIds);
            AssertUtils.notTrue(true, "上级专家只能添加 不能设置 existTeamIds=" + existTeamIds);
        }
        return allMembers;
    }

    private void doHandleJoinGroupAndNotice(Doctor doctor, List<DrTeam> drTeams) {
        SimpleJoinDoctorTeamDTO team = new SimpleJoinDoctorTeamDTO();
        team.setDoctorId(doctor.getId());
        team.setUcDoctorId(doctor.getUcUserId());
        team.setDoctorName(doctor.getName());
        team.setHeadUrl(ConfigUtil.getString("img.file.url") + doctor.getHeadUrl());
        team.setGroupIds(drTeams.stream().map(DrTeam::getGroupId).collect(Collectors.toList()));
        String result = imGroupApiPlus.simpleJoinDoctorTeam(team);
        AssertUtils.notTrue(StrUtil.isEmpty(result), "处理加入群组失败");
    }

    private static DrTeamMember buildDrTeamMember(DoctorTeamAddInstructorRequest request, DrTeam drTeam, Doctor doctor, Department department, Hospital hospital) {
        DrTeamMember drTeamMember = new DrTeamMember();
        drTeamMember.setTeamId(drTeam.getId());
        drTeamMember.setChangedAt(new Date());
        drTeamMember.setCreatedAt(new Date());
        drTeamMember.setMemberId(request.getDoctorId());
        drTeamMember.setGroupRole(DoctorTeamRoleEnum.INSTRUCTOR.getCode());
        drTeamMember.setJoinTime(new Date());
        drTeamMember.setExitFlag(0);

        drTeamMember.setDoctorId(doctor.getId());
        drTeamMember.setDoctorName(doctor.getName());
        drTeamMember.setDoctorHeadImg(ConfigUtil.getString("img.file.url") + doctor.getHeadUrl());
        drTeamMember.setDepartmentId(department.getId());
        drTeamMember.setDepartmentName(department.getName());
        drTeamMember.setHospitalId(hospital.getId());
        drTeamMember.setHospitalName(hospital.getName());
        drTeamMember.setTitleId(doctor.getTitleId());
        drTeamMember.setMemberType(UserTypeEnum.DOCTOR.getValue());
        drTeamMember.setUcMemberId(doctor.getUcUserId());
        drTeamMember.setMemberName(doctor.getName());
        drTeamMember.setMemberHeadUrl(ConfigUtil.getString("img.file.url") + doctor.getHeadUrl());
        drTeamMember.setChangedBy("system");
        drTeamMember.setCreatedBy("system");
        return drTeamMember;
    }


}