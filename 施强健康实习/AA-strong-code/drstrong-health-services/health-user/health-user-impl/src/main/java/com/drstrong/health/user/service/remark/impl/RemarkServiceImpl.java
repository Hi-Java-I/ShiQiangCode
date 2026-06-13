package com.drstrong.health.user.service.remark.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.RemarkConstant;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.common.vo.patient.PatientProfileCommonVO;
import com.drstrong.health.user.dao.RemarkInfoDao;
import com.drstrong.health.user.dto.request.RemarkRemoteRequest;
import com.drstrong.health.user.dto.request.remarkInfo.QueryRemarkRequest;
import com.drstrong.health.user.dto.request.remarkInfo.SetRemarkRequest;
import com.drstrong.health.user.entity.BsUserInfoEntity;
import com.drstrong.health.user.entity.DaDoctorAssistantEntity;
import com.drstrong.health.user.entity.RemarkInfoEntity;
import com.drstrong.health.user.service.bs.IBsUserInfoService;
import com.drstrong.health.user.service.doctorassistant.IDaDoctorAssistantService;
import com.drstrong.health.user.service.doctorhelper.IDhDoctorHelperService;
import com.drstrong.health.user.service.remark.IRemarkInfoService;
import com.drstrong.health.user.service.ucenter.IUcUserRoleService;
import com.drstrong.health.user.service.ucenter.IUcUserService;
import com.drstrong.health.user.utils.PatientProfileUtil;
import com.drstrong.health.user.vo.remark.DoctorRemarkVO;
import com.drstrong.health.user.vo.remark.PatientRemarkVO;
import com.google.common.collect.Lists;
import com.vdurmont.emoji.EmojiManager;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 备注信息表 服务实现类
 * </p>
 *
 * @author liping
 * @since 2022-08-08
 */
@Slf4j
@Service
public class RemarkServiceImpl extends ServiceImpl<RemarkInfoDao, RemarkInfoEntity> implements IRemarkInfoService {

    @Autowired
    private RemarkInfoDao remarkInfoDao;

    @Autowired
    private IDhDoctorHelperService doctorHelperService;

    @Resource
    private IUcUserService ucUserService;

    @Resource
    private IUcUserRoleService ucUserRoleService;

    @Resource
    private IDaDoctorAssistantService daDoctorAssistantService;

    @Resource
    private IBsUserInfoService bsUserInfoService;


    @Autowired
    private PatientProfileUtil patientProfileUtil;

    @Override
    public Result<Void> bdRemarkPatient(SetRemarkRequest request) {
        //校验参数
        Ensure.that(request.getRemarkPersonType()).isNotNull().orThrowBusinessException("备注人类别不能为空");
        Ensure.that(request.getBeRemarkId()).isNotNull().orThrowBusinessException("被备注人id不能为空");
        Ensure.that(request.getBeRemarkUcUserId()).isNotNull().orThrowBusinessException("被备注人用户中心id不能为空");
        Ensure.that(request.getBeRemarkPersonType()).isNotNull().orThrowBusinessException("被备注人类别不能为空");
        Ensure.that(request.getBeRemarkType()).isNotNull().orThrowBusinessException("被备注内容类别不能为空");
        Ensure.that(request.getBusinessId()).isNotNull().orThrowBusinessException("扩展字段不能为空");
        if (request.getBeRemarkContent() == null) {
            request.setBeRemarkContent("");
        }
        Long remarkId = request.getRemarkId();
        if (AccountTypeEnum.isDoctorHelper(UserUtil.getRole())) {
            request.setRemarkId(doctorHelperService.queryByUcUserId(UserUtil.getUserId()).getId());
        }
        if (Objects.equals(request.getBeRemarkType(), RemarkConstant.BE_REMARK_TYPE_NAME)) {
            Ensure.that(request.getRemarkId()).isNotNull().orThrowBusinessException("备注人id不能为空");
            if (request.getBeRemarkContent().length() > RemarkConstant.NAME_MAX_SIZE) {
                return Result.failed("备注名超出长度");
            }
        } else if (Objects.equals(request.getBeRemarkType(), RemarkConstant.BE_REMARK_TYPE_OTHER)) {
            Ensure.that(request.getRemarkId()).isNotNull().orThrowBusinessException("备注人id不能为空");
            if (request.getBeRemarkContent().length() > RemarkConstant.CONTENT_MAX_SIZE) {
                return Result.failed("备注内容超出长度");
            }
            if (EmojiManager.containsEmoji(request.getBeRemarkContent())) {
                return Result.failed("备注内容不允许有表情");
            }
        } else if (Objects.equals(request.getBeRemarkType(), RemarkConstant.BE_REMARK_TYPE_TOGETHER)) {
            if (request.getBeRemarkContent().length() > RemarkConstant.TOGETHER_MAX_SIZE) {
                return Result.failed("备注内容超出长度");
            }
            request.setRemarkId(0L);
        } else {
            return Result.failed("备注内容类别参数错误");
        }

        // 处理就诊人  列表
        List<PatientProfileCommonVO> profileCommonVOS = patientProfileUtil.listPatientProfileCommonBatch(request.getBeRemarkUcUserId(), null);
        PatientProfileCommonVO patientProfileCommonVO = patientProfileUtil.getPatientProfileCommonVO(request.getBeRemarkUcUserId(), request.getPatientProfileId(), profileCommonVOS);
        if (patientProfileCommonVO == null) {
            patientProfileCommonVO = new PatientProfileCommonVO();
        }

        //判断是否已经有备注信息，如果有则修改，没有则新增
        Wrapper<RemarkInfoEntity> wrapper = Wrappers.<RemarkInfoEntity>lambdaQuery()
                .eq(RemarkInfoEntity::getRemarkId, request.getRemarkId())
                .eq(RemarkInfoEntity::getBeRemarkUcUserId, request.getBeRemarkUcUserId())
                .eq(RemarkInfoEntity::getBeRemarkType, request.getBeRemarkType())
                .eq(RemarkInfoEntity::getBeRemarkPersonType, request.getBeRemarkPersonType())
                .eq(RemarkInfoEntity::getBusinessId, request.getBusinessId())
                // 根据就诊人ID判断
                .eq(patientProfileCommonVO.getPatientProfileId() != null,RemarkInfoEntity::getPatientProfileId, patientProfileCommonVO.getPatientProfileId())
                .eq(RemarkInfoEntity::getDelFlag, RemarkConstant.NOT_DEL_FLAG)
                .orderByDesc(RemarkInfoEntity::getId);

        List<RemarkInfoEntity> list = this.list(wrapper);
        if (CollectionUtil.isEmpty(list)) {
            // 新增
            RemarkInfoEntity entity = RemarkInfoEntity.builder()
                    .remarkId(request.getRemarkId())
                    .remarkPersonType(request.getRemarkPersonType())
                    .beRemarkId(request.getBeRemarkId())
                    // 设置就诊人ID
                    .patientProfileId(patientProfileCommonVO.getPatientProfileId() == null ? 0L : patientProfileCommonVO.getPatientProfileId())
                    .beRemarkUcUserId(request.getBeRemarkUcUserId())
                    .beRemarkContent(request.getBeRemarkContent())
                    .beRemarkType(request.getBeRemarkType())
                    .beRemarkPersonType(request.getBeRemarkPersonType())
                    .businessId(request.getBusinessId())
                    .createdBy(remarkId)
                    .build();
            remarkInfoDao.insert(entity);
            log.info("id为{}，备注患者用户中心id为：{}，新增备注：{}，新增备注类型：{}", remarkId, request.getBeRemarkUcUserId(), request.getBeRemarkContent(), request.getBeRemarkType());
        } else {
            RemarkInfoEntity info = list.get(0);
            // 修改或者删除
            Wrapper<RemarkInfoEntity> updateWrapper = null;
            if (Objects.equals(request.getBeRemarkContent(), "")) {
                updateWrapper = Wrappers.<RemarkInfoEntity>lambdaUpdate()
                        .set(RemarkInfoEntity::getDelFlag, RemarkConstant.DEL_FLAG)
                        .set(RemarkInfoEntity::getChangedBy, remarkId)
                        .eq(RemarkInfoEntity::getRemarkId, info.getRemarkId())
                        .eq(RemarkInfoEntity::getBeRemarkUcUserId, info.getBeRemarkUcUserId())
                        .eq(RemarkInfoEntity::getBeRemarkPersonType, info.getBeRemarkPersonType())
                        .eq(RemarkInfoEntity::getBeRemarkType, info.getBeRemarkType())
                        // 根据就诊人ID判断
                        .eq(patientProfileCommonVO.getPatientProfileId() != null, RemarkInfoEntity::getPatientProfileId, patientProfileCommonVO.getPatientProfileId())
                        .eq(RemarkInfoEntity::getBusinessId, info.getBusinessId())
                        .eq(RemarkInfoEntity::getDelFlag, RemarkConstant.NOT_DEL_FLAG);
                log.info("id为{}，备注患者用户中心id为：{}，删除备注，删除备注类型：{}", remarkId, request.getBeRemarkUcUserId(), request.getBeRemarkType());
            } else {
                if (!ObjectUtil.equals(info.getBeRemarkContent(), request.getBeRemarkContent())) {
                    // 当身份变了，然后改了备注，由于传参变了，认为是他新输入的数据，所以就改了协同备注，但其实他没有动，那么就做个判断，如果传入的一样就不做处理
                    updateWrapper = Wrappers.<RemarkInfoEntity>lambdaUpdate()
                            .set(RemarkInfoEntity::getBeRemarkContent, request.getBeRemarkContent())
                            .set(RemarkInfoEntity::getChangedBy, remarkId)
                            .set(RemarkInfoEntity::getRemarkPersonType, request.getRemarkPersonType())
                            .eq(RemarkInfoEntity::getRemarkId, info.getRemarkId())
                            .eq(RemarkInfoEntity::getBeRemarkUcUserId, info.getBeRemarkUcUserId())
                            .eq(RemarkInfoEntity::getBeRemarkPersonType, info.getBeRemarkPersonType())
                            .eq(RemarkInfoEntity::getBeRemarkType, info.getBeRemarkType())
                            // 根据就诊人ID判断
                            .eq(patientProfileCommonVO.getPatientProfileId() != null, RemarkInfoEntity::getPatientProfileId, patientProfileCommonVO.getPatientProfileId())
                            .eq(RemarkInfoEntity::getBusinessId, info.getBusinessId())
                            .eq(RemarkInfoEntity::getDelFlag, RemarkConstant.NOT_DEL_FLAG);
                    log.info("id为{}，备注患者用户中心id为：{}，修改备注：{}，修改备注类型：{}", remarkId, request.getBeRemarkUcUserId(), request.getBeRemarkContent(), request.getBeRemarkType());
                }
            }
            if (ObjectUtil.isNotNull(updateWrapper)) {
                this.update(updateWrapper);
            }
        }
        return Result.success();
    }

    @Override
    public Result<Void> bdRemarkPatientNotAuth(SetRemarkRequest request) {
        //校验参数
        Ensure.that(request.getRemarkPersonType()).isNotNull().orThrowBusinessException("备注人类别不能为空");
        Ensure.that(request.getBeRemarkId()).isNotNull().orThrowBusinessException("被备注人id不能为空");
        Ensure.that(request.getBeRemarkUcUserId()).isNotNull().orThrowBusinessException("被备注人用户中心id不能为空");
        Ensure.that(request.getBeRemarkPersonType()).isNotNull().orThrowBusinessException("被备注人类别不能为空");
        Ensure.that(request.getBeRemarkType()).isNotNull().orThrowBusinessException("被备注内容类别不能为空");
        Ensure.that(request.getBusinessId()).isNotNull().orThrowBusinessException("扩展字段不能为空");
        if (request.getBeRemarkContent() == null) {
            request.setBeRemarkContent("");
        }
        Long remarkId = request.getRemarkId();
        if (AccountTypeEnum.isDoctorHelper(request.getRole())) {
            request.setRemarkId(doctorHelperService.queryByUcUserId(UserUtil.getUserId()).getId());
        }
        if (Objects.equals(request.getBeRemarkType(), RemarkConstant.BE_REMARK_TYPE_NAME)) {
            Ensure.that(request.getRemarkId()).isNotNull().orThrowBusinessException("备注人id不能为空");
            if (request.getBeRemarkContent().length() > RemarkConstant.NAME_MAX_SIZE) {
                return Result.failed("备注名超出长度");
            }
        } else if (Objects.equals(request.getBeRemarkType(), RemarkConstant.BE_REMARK_TYPE_OTHER)) {
            Ensure.that(request.getRemarkId()).isNotNull().orThrowBusinessException("备注人id不能为空");
            if (request.getBeRemarkContent().length() > RemarkConstant.CONTENT_MAX_SIZE) {
                return Result.failed("备注内容超出长度");
            }
            if (EmojiManager.containsEmoji(request.getBeRemarkContent())) {
                return Result.failed("备注内容不允许有表情");
            }
        } else if (Objects.equals(request.getBeRemarkType(), RemarkConstant.BE_REMARK_TYPE_TOGETHER)) {
            if (request.getBeRemarkContent().length() > RemarkConstant.TOGETHER_MAX_SIZE) {
                return Result.failed("备注内容超出长度");
            }
            request.setRemarkId(0L);
        } else {
            return Result.failed("备注内容类别参数错误");
        }

        //判断是否已经有备注信息，如果有则修改，没有则新增
        Wrapper<RemarkInfoEntity> wrapper = Wrappers.<RemarkInfoEntity>lambdaQuery()
                .eq(RemarkInfoEntity::getRemarkId, request.getRemarkId())
                .eq(RemarkInfoEntity::getBeRemarkUcUserId, request.getBeRemarkUcUserId())
                .eq(RemarkInfoEntity::getBeRemarkType, request.getBeRemarkType())
                .eq(RemarkInfoEntity::getBeRemarkPersonType, request.getBeRemarkPersonType())
                .eq(RemarkInfoEntity::getBusinessId, request.getBusinessId())
                .eq(RemarkInfoEntity::getDelFlag, RemarkConstant.NOT_DEL_FLAG)
                .orderByDesc(RemarkInfoEntity::getId);

        List<RemarkInfoEntity> list = this.list(wrapper);
        if (CollectionUtil.isEmpty(list)) {
            // 新增
            RemarkInfoEntity entity = RemarkInfoEntity.builder()
                    .remarkId(request.getRemarkId())
                    .remarkPersonType(request.getRemarkPersonType())
                    .beRemarkId(request.getBeRemarkId())
                    .beRemarkUcUserId(request.getBeRemarkUcUserId())
                    .beRemarkContent(request.getBeRemarkContent())
                    .beRemarkType(request.getBeRemarkType())
                    .beRemarkPersonType(request.getBeRemarkPersonType())
                    .businessId(request.getBusinessId())
                    .createdBy(remarkId)
                    .build();
            if (Objects.nonNull(request.getChangedAt())) {
                entity.setCreatedAt(request.getChangedAt());
                entity.setChangedAt(request.getChangedAt());
            }
            remarkInfoDao.insert(entity);
            log.info("id为{}，备注患者用户中心id为：{}，新增备注：{}，新增备注类型：{}", remarkId, request.getBeRemarkUcUserId(), request.getBeRemarkContent(), request.getBeRemarkType());
        } else {
            RemarkInfoEntity info = list.get(0);
            // 修改或者删除
            Wrapper<RemarkInfoEntity> updateWrapper = null;
            if (Objects.equals(request.getBeRemarkContent(), "")) {
                updateWrapper = Wrappers.<RemarkInfoEntity>lambdaUpdate()
                        .set(RemarkInfoEntity::getDelFlag, RemarkConstant.DEL_FLAG)
                        .set(RemarkInfoEntity::getChangedBy, remarkId)
                        .eq(RemarkInfoEntity::getRemarkId, info.getRemarkId())
                        .eq(RemarkInfoEntity::getBeRemarkUcUserId, info.getBeRemarkUcUserId())
                        .eq(RemarkInfoEntity::getBeRemarkPersonType, info.getBeRemarkPersonType())
                        .eq(RemarkInfoEntity::getBeRemarkType, info.getBeRemarkType())
                        .eq(RemarkInfoEntity::getBusinessId, info.getBusinessId())
                        .eq(RemarkInfoEntity::getDelFlag, RemarkConstant.NOT_DEL_FLAG);
                log.info("id为{}，备注患者用户中心id为：{}，删除备注，删除备注类型：{}", remarkId, request.getBeRemarkUcUserId(), request.getBeRemarkType());
            } else {
                if (!ObjectUtil.equals(info.getBeRemarkContent(), request.getBeRemarkContent())) {
                    // 当身份变了，然后改了备注，由于传参变了，认为是他新输入的数据，所以就改了协同备注，但其实他没有动，那么就做个判断，如果传入的一样就不做处理
                    updateWrapper = Wrappers.<RemarkInfoEntity>lambdaUpdate()
                            .set(RemarkInfoEntity::getBeRemarkContent, request.getBeRemarkContent())
                            .set(RemarkInfoEntity::getChangedBy, remarkId)
                            .set(RemarkInfoEntity::getRemarkPersonType, request.getRemarkPersonType())
                            .eq(RemarkInfoEntity::getRemarkId, info.getRemarkId())
                            .eq(RemarkInfoEntity::getBeRemarkUcUserId, info.getBeRemarkUcUserId())
                            .eq(RemarkInfoEntity::getBeRemarkPersonType, info.getBeRemarkPersonType())
                            .eq(RemarkInfoEntity::getBeRemarkType, info.getBeRemarkType())
                            .eq(RemarkInfoEntity::getBusinessId, info.getBusinessId())
                            .eq(RemarkInfoEntity::getDelFlag, RemarkConstant.NOT_DEL_FLAG);
                    log.info("id为{}，备注患者用户中心id为：{}，修改备注：{}，修改备注类型：{}", remarkId, request.getBeRemarkUcUserId(), request.getBeRemarkContent(), request.getBeRemarkType());
                }
            }
            if (ObjectUtil.isNotNull(updateWrapper)) {
                this.update(updateWrapper);
            }
        }
        return Result.success();
    }

    @Override
    public Result<List<PatientRemarkVO>> listRemarks(QueryRemarkRequest request) {
        //校验参数
        Ensure.that(request.getRemarkId()).isNotNull().orThrowBusinessException("备注人id不能为空");
//        Ensure.that(request.getRemarkPersonType()).isNotNull().orThrowBusinessException("备注人类别不能为空");
        Ensure.that(request.getBeRemarkPersonType()).isNotNull().orThrowBusinessException("被备注人类别不能为空");

        Wrapper<RemarkInfoEntity> wrapper;
        if (Objects.equals(request.getBeRemarkType(), RemarkConstant.BE_REMARK_TYPE_TOGETHER)) {
            request.setRemarkId(0L);
        }

        //if (request.getBeRemarkIdList() == null) {
        if (CollectionUtil.isEmpty(request.getBeRemarkIdList())) {
            wrapper = Wrappers.<RemarkInfoEntity>lambdaQuery()
                    .eq(RemarkInfoEntity::getRemarkId, request.getRemarkId())
                    .eq(request.getRemarkPersonType() != null, RemarkInfoEntity::getRemarkPersonType, request.getRemarkPersonType())
                    .eq(RemarkInfoEntity::getBeRemarkPersonType, request.getBeRemarkPersonType())
                    .eq(request.getBusinessId() != null, RemarkInfoEntity::getBusinessId, request.getBusinessId())
                    .in(CollectionUtil.isNotEmpty(request.getBeRemarkUcUserIdList()), RemarkInfoEntity::getBeRemarkUcUserId, request.getBeRemarkUcUserIdList())
                    .eq(request.getBeRemarkType() != null, RemarkInfoEntity::getBeRemarkType, request.getBeRemarkType())
                    .like(StringUtils.isNotEmpty(request.getBeRemarkContent()), RemarkInfoEntity::getBeRemarkContent, request.getBeRemarkContent())
                    .eq(RemarkInfoEntity::getDelFlag, RemarkConstant.NOT_DEL_FLAG);
        } else {
            wrapper = Wrappers.<RemarkInfoEntity>lambdaQuery()
                    .eq(RemarkInfoEntity::getRemarkId, request.getRemarkId())
                    .eq(request.getRemarkPersonType() != null, RemarkInfoEntity::getRemarkPersonType, request.getRemarkPersonType())
                    .eq(RemarkInfoEntity::getBeRemarkPersonType, request.getBeRemarkPersonType())
                    .eq(request.getBeRemarkType() != null, RemarkInfoEntity::getBeRemarkType, request.getBeRemarkType())
                    .eq(request.getBusinessId() != null, RemarkInfoEntity::getBusinessId, request.getBusinessId())
                    .in(RemarkInfoEntity::getBeRemarkId, request.getBeRemarkIdList())
                    .in(CollectionUtil.isNotEmpty(request.getBeRemarkUcUserIdList()), RemarkInfoEntity::getBeRemarkUcUserId, request.getBeRemarkUcUserIdList())
                    .eq(RemarkInfoEntity::getDelFlag, RemarkConstant.NOT_DEL_FLAG);
        }

        List<RemarkInfoEntity> list = this.list(wrapper);
        List<PatientRemarkVO> returnList = list.stream().map(l -> {
            PatientRemarkVO vo = new PatientRemarkVO();
            BeanUtils.copyProperties(l, vo);
            return vo;
        }).collect(Collectors.toList());
        return Result.success(returnList);
    }

    @Override
    public Result<List<PatientRemarkVO>> getRemarklistByUcUserId(QueryRemarkRequest request) {
        //校验参数
        Ensure.that(request.getRemarkId()).isNotNull().orThrowBusinessException("备注人id不能为空");
        Ensure.that(request.getRemarkPersonType()).isNotNull().orThrowBusinessException("备注人类别不能为空");
        Ensure.that(request.getBeRemarkPersonType()).isNotNull().orThrowBusinessException("被备注人类别不能为空");
        Ensure.that(request.getBeRemarkType()).isNotNull().orThrowBusinessException("被备注内容类别不能为空");
        Ensure.that(request.getBeRemarkUcUserIdList()).isNotEmpty().orThrowBusinessException("备注人用户中心idList不能为空");

        Wrapper<RemarkInfoEntity> wrapper = Wrappers.<RemarkInfoEntity>lambdaQuery()
                .eq(RemarkInfoEntity::getRemarkId, request.getRemarkId())
                .eq(RemarkInfoEntity::getRemarkPersonType, request.getRemarkPersonType())
                .eq(RemarkInfoEntity::getBeRemarkPersonType, request.getBeRemarkPersonType())
                .eq(RemarkInfoEntity::getBeRemarkType, request.getBeRemarkType())
                .in(RemarkInfoEntity::getBeRemarkUcUserId, request.getBeRemarkUcUserIdList())
                .eq(RemarkInfoEntity::getDelFlag, RemarkConstant.NOT_DEL_FLAG);

        List<RemarkInfoEntity> list = this.list(wrapper);
        List<PatientRemarkVO> returnList = list.stream().map(l -> {
            PatientRemarkVO vo = new PatientRemarkVO();
            BeanUtils.copyProperties(l, vo);
            return vo;
        }).collect(Collectors.toList());
        return Result.success(returnList);
    }


    @Override
    public PatientRemarkVO getPatientTogetherRemark(Long ucDoctorId, Long ucPatientId) {
        return getPatientTogetherRemark(ucDoctorId, ucPatientId, null);
    }

    @Override
    public PatientRemarkVO getPatientTogetherRemark(Long ucDoctorId, Long ucPatientId, Long patientProfileId) {
        //校验参数
        Ensure.that(ucDoctorId).isNotNull().orThrowBusinessException("医生id不能为空");
        Ensure.that(ucPatientId).isNotNull().orThrowBusinessException("患者id不能为空");


        // 由于BD和健管都可以协同备注给患者，所以不能添加身份参数
        Wrapper<RemarkInfoEntity> wrapper = Wrappers.<RemarkInfoEntity>lambdaQuery()
                .eq(RemarkInfoEntity::getBeRemarkPersonType, RemarkConstant.BE_REMARK_PERSON_TYPE_PATIENT)
                .eq(RemarkInfoEntity::getBeRemarkType, RemarkConstant.BE_REMARK_TYPE_TOGETHER)
                .eq(RemarkInfoEntity::getBeRemarkUcUserId, ucPatientId)
                .eq(patientProfileId != null,RemarkInfoEntity::getPatientProfileId, patientProfileId)
                .eq(RemarkInfoEntity::getBusinessId, ucDoctorId)
                .eq(RemarkInfoEntity::getDelFlag, RemarkConstant.NOT_DEL_FLAG)
                .orderByDesc(RemarkInfoEntity::getId);
        List<RemarkInfoEntity> list = this.list(wrapper);
        PatientRemarkVO vo = new PatientRemarkVO();
        if (!CollectionUtil.isEmpty(list)) {
            RemarkInfoEntity entity = list.get(0);
            if (entity != null) {
                BeanUtils.copyProperties(entity, vo);

                if (entity.getBeRemarkPersonType() == 1) {
                    vo.setUcPatientId(entity.getBeRemarkUcUserId());
                    vo.setPatientProfileId(entity.getPatientProfileId());
                    List<PatientProfileCommonVO> patientProfileCommonVOS = patientProfileUtil.listPatientProfileCommonBatch(ucPatientId, null);
                    PatientProfileCommonVO patientProfileCommonVO = patientProfileUtil.getPatientProfileCommonVO(ucPatientId, entity.getPatientProfileId(), patientProfileCommonVOS);
                    vo.setPatientProfileCommonVO(patientProfileCommonVO);
                }
                // 这边注意不能拿createdBy，得先是changedBy
                Long searchUcUserId = 0L;
                Long roleId = null;
                String realName = "";
                if (!entity.getChangedBy().equals(0L)) {
                    // 说明改过了
                    searchUcUserId = entity.getChangedBy();
                    roleId = ucUserRoleService.selectUcUserRoleIdByUid(entity.getChangedBy());
                } else {
                    if (!entity.getCreatedBy().equals(0L)) {
                        searchUcUserId = entity.getCreatedBy();
                        roleId = ucUserRoleService.selectUcUserRoleIdByUid(entity.getCreatedBy());
                    }
                }
                // 由于没有名字，那身份其实就没有什么意义，那就不显示了
                if (ObjectUtil.notEqual(searchUcUserId, 0L)) {
                    // 获取身份信息
                    if (entity.getRemarkPersonType().equals(RemarkConstant.REMARK_PERSON_TYPE_BD)) {
                        vo.setRemarkRole("BD");
                        // 去查BD表
                        BsUserInfoEntity bsUserInfoEntity = bsUserInfoService.selectByUcUserId(searchUcUserId);
                        if (ObjectUtil.isNotNull(bsUserInfoEntity) && ObjectUtil.isNotNull(bsUserInfoEntity.getUserName())) {
                            realName = bsUserInfoEntity.getUserName();
                        }
                    } else if (entity.getRemarkPersonType().equals(RemarkConstant.REMARK_PERSON_TYPE_BD_AND_DA)) {
                        vo.setRemarkRole("健管");
                        // 去查健管表
                        DaDoctorAssistantEntity daDoctorAssistantEntity = daDoctorAssistantService.selectByUcUserId(searchUcUserId);
                        if (ObjectUtil.isNotNull(daDoctorAssistantEntity) && ObjectUtil.isNotNull(daDoctorAssistantEntity.getRealName())) {
                            realName = daDoctorAssistantEntity.getRealName();
                        }
                    } else {
                        // 获取角色信息
                        if (roleId != null) {
                            if (Objects.equals(roleId, 4L)) {
                                vo.setRemarkRole("健管");
                            } else if (Objects.equals(roleId, 201L) || (Objects.equals(roleId, 3L))) {
                                vo.setRemarkRole("BD");
                            }
                        }
                    }
                    vo.setRemarkName(realName);
                }
            }
        }

        return vo;
    }


    @Override
    public Result<Void> assRemarkDoctor(SetRemarkRequest request) {
        // 首先对传入的参数进行校验（不为null，200字，得是协同备注）
        Ensure.that(request.getRemarkPersonType()).isNotNull().orThrowBusinessException("备注人类别不能为空");
        Ensure.that(request.getBeRemarkId()).isNotNull().orThrowBusinessException("被备注人id不能为空");
        Ensure.that(request.getBeRemarkUcUserId()).isNotNull().orThrowBusinessException("被备注人用户中心id不能为空");
        Ensure.that(request.getBeRemarkPersonType()).isNotNull().orThrowBusinessException("被备注人类别不能为空");
        Ensure.that(request.getBeRemarkType()).isNotNull().orThrowBusinessException("被备注内容类别不能为空");
        Ensure.that(request.getBusinessId()).isNotNull().orThrowBusinessException("扩展字段不能为空");
        if (request.getBeRemarkContent() == null) {
            request.setBeRemarkContent("");
        }
        Long remarkId = request.getRemarkId();
        // 备注人得是健管
        if (!Objects.equals(request.getRemarkPersonType(), RemarkConstant.REMARK_PERSON_TYPE_BD_AND_DA)) {
            return Result.failed("备注人类别参数错误");
        }
        // 被备注人类别得是医生
        if (!Objects.equals(request.getBeRemarkPersonType(), RemarkConstant.BE_REMARK_PERSON_TYPE_DOCTOR)) {
            return Result.failed("被备注人类别参数错误");
        }
        // 协同备注 + 200长度
        if (Objects.equals(request.getBeRemarkType(), RemarkConstant.BE_REMARK_TYPE_TOGETHER)) {
            // todo 魔法值
            if (request.getBeRemarkContent().length() > 200) {
                return Result.failed("备注内容超出长度");
            }
            request.setRemarkId(0L);
        } else {
            return Result.failed("备注内容类别参数错误");
        }

        // 进行添加（首先判断是否有该数据，有的话修改即可，没有的话新增）
        LambdaQueryWrapper<RemarkInfoEntity> wrapper = Wrappers.<RemarkInfoEntity>lambdaQuery()
                // 因为remarkId都被设为0了，那肯定是查不到的，所以不能通过这个来查
                .eq(RemarkInfoEntity::getBeRemarkUcUserId, request.getBeRemarkUcUserId())
                .eq(RemarkInfoEntity::getBeRemarkPersonType, request.getBeRemarkPersonType())
                .eq(RemarkInfoEntity::getBeRemarkType, request.getBeRemarkType())
                .eq(RemarkInfoEntity::getBusinessId, request.getBusinessId())
                .eq(RemarkInfoEntity::getDelFlag, RemarkConstant.NOT_DEL_FLAG)
                .orderByDesc(RemarkInfoEntity::getId);

        List<RemarkInfoEntity> list = this.list(wrapper);
        if (CollectionUtil.isEmpty(list)) {
            // 说明没有数据，进行添加
            RemarkInfoEntity remarkInfo = RemarkInfoEntity.builder()
                    .remarkId(request.getRemarkId())
                    .remarkPersonType(request.getRemarkPersonType())
                    .beRemarkId(request.getBeRemarkId())
                    .beRemarkUcUserId(request.getBeRemarkUcUserId())
                    .beRemarkContent(request.getBeRemarkContent())
                    .beRemarkType(request.getBeRemarkType())
                    .beRemarkPersonType(request.getBeRemarkPersonType())
                    .businessId(request.getBusinessId())
                    .delFlag(RemarkConstant.NOT_DEL_FLAG)
                    .createdBy(remarkId)
                    .build();
            remarkInfoDao.insert(remarkInfo);
            log.info("id为{}，备注医生用户中心id为：{}，新增备注：{}，新增备注类型：{}", remarkId, request.getBeRemarkUcUserId(), request.getBeRemarkContent(), request.getBeRemarkType());
        } else {
            RemarkInfoEntity info = list.get(0);
            // 说明有数据，进行修改 - 如果说传入的content字段为""，那就说明是清空，即删除记录（逻辑删除）
            Wrapper<RemarkInfoEntity> updateWrapper = null;
            if (Objects.equals("", request.getBeRemarkContent())) {
                // 删除数据，也就是逻辑删除（记录下来谁删除的）
                updateWrapper = Wrappers.<RemarkInfoEntity>lambdaUpdate()
                        .set(RemarkInfoEntity::getDelFlag, RemarkConstant.DEL_FLAG)
                        .set(RemarkInfoEntity::getChangedBy, remarkId)
                        .eq(RemarkInfoEntity::getRemarkId, info.getRemarkId())
                        .eq(RemarkInfoEntity::getBeRemarkUcUserId, info.getBeRemarkUcUserId())
                        .eq(RemarkInfoEntity::getBeRemarkPersonType, info.getBeRemarkPersonType())
                        .eq(RemarkInfoEntity::getBeRemarkType, info.getBeRemarkType())
                        .eq(RemarkInfoEntity::getBusinessId, info.getBusinessId())
                        .eq(RemarkInfoEntity::getDelFlag, RemarkConstant.NOT_DEL_FLAG);
                log.info("id为{}，备注医生用户中心id为：{}，删除备注，删除备注类型：{}", remarkId, request.getBeRemarkUcUserId(), request.getBeRemarkType());
            } else {
                if (!ObjectUtil.equals(info.getBeRemarkContent(), request.getBeRemarkContent())) {
                    updateWrapper = Wrappers.<RemarkInfoEntity>lambdaUpdate()
                            .set(RemarkInfoEntity::getBeRemarkContent, request.getBeRemarkContent())
                            .set(RemarkInfoEntity::getChangedBy, remarkId)
                            .set(RemarkInfoEntity::getRemarkPersonType, request.getRemarkPersonType())
                            .eq(RemarkInfoEntity::getRemarkId, info.getRemarkId())
                            .eq(RemarkInfoEntity::getBeRemarkUcUserId, info.getBeRemarkUcUserId())
                            .eq(RemarkInfoEntity::getBeRemarkPersonType, info.getBeRemarkPersonType())
                            .eq(RemarkInfoEntity::getBeRemarkType, info.getBeRemarkType())
                            .eq(RemarkInfoEntity::getBusinessId, info.getBusinessId())
                            .eq(RemarkInfoEntity::getDelFlag, RemarkConstant.NOT_DEL_FLAG);
                    log.info("id为{}，备注医生用户中心id为：{}，修改备注：{}，修改备注类型：{}", remarkId, request.getBeRemarkUcUserId(), request.getBeRemarkContent(), request.getBeRemarkType());
                }
            }
            if (ObjectUtil.isNotNull(updateWrapper)) {
                this.update(updateWrapper);
            }
        }
        return Result.success();
    }

    @Override
    public DoctorRemarkVO getDoctorTogetherRemark(Long ucDoctorId) {
        //校验参数
        Ensure.that(ucDoctorId).isNotNull().orThrowBusinessException("医生id不能为空");
        Wrapper<RemarkInfoEntity> wrapper = Wrappers.<RemarkInfoEntity>lambdaQuery()
                .eq(RemarkInfoEntity::getRemarkPersonType, RemarkConstant.REMARK_PERSON_TYPE_BD_AND_DA)
                .eq(RemarkInfoEntity::getBeRemarkPersonType, RemarkConstant.BE_REMARK_PERSON_TYPE_DOCTOR)
                .eq(RemarkInfoEntity::getBeRemarkType, RemarkConstant.BE_REMARK_TYPE_TOGETHER)
                .eq(RemarkInfoEntity::getBeRemarkUcUserId, ucDoctorId)
                .eq(RemarkInfoEntity::getBusinessId, ucDoctorId)
                .eq(RemarkInfoEntity::getDelFlag, RemarkConstant.NOT_DEL_FLAG)
                .orderByDesc(RemarkInfoEntity::getId);
        List<RemarkInfoEntity> list = this.list(wrapper);
        DoctorRemarkVO vo = new DoctorRemarkVO();
        if (!CollectionUtil.isEmpty(list)) {
            RemarkInfoEntity entity = list.get(0);
            if (entity != null) {
                BeanUtils.copyProperties(entity, vo);
                // 这边注意不能拿createdBy，得先是changedBy
                Long searchUcUserId = 0L;
                Long roleId = null;
                String realName = "";
                if (!entity.getChangedBy().equals(0L)) {
                    // 说明改过了
                    searchUcUserId = entity.getChangedBy();
                    roleId = ucUserRoleService.selectUcUserRoleIdByUid(entity.getChangedBy());
                } else {
                    if (!entity.getCreatedBy().equals(0L)) {
                        searchUcUserId = entity.getCreatedBy();
                        roleId = ucUserRoleService.selectUcUserRoleIdByUid(entity.getCreatedBy());
                    }
                }
                if (ObjectUtil.notEqual(searchUcUserId, 0L)) {
                    // 获取身份信息
                    if (entity.getRemarkPersonType().equals(RemarkConstant.REMARK_PERSON_TYPE_BD)) {
                        vo.setRemarkRole("BD");
                        // 去查BD表
                        BsUserInfoEntity bsUserInfoEntity = bsUserInfoService.selectByUcUserId(searchUcUserId);
                        if (ObjectUtil.isNotNull(bsUserInfoEntity) && ObjectUtil.isNotNull(bsUserInfoEntity.getUserName())) {
                            realName = bsUserInfoEntity.getUserName();
                        }
                    } else if (entity.getRemarkPersonType().equals(RemarkConstant.REMARK_PERSON_TYPE_BD_AND_DA)) {
                        vo.setRemarkRole("健管");
                        // 去查健管表
                        DaDoctorAssistantEntity daDoctorAssistantEntity = daDoctorAssistantService.selectByUcUserId(searchUcUserId);
                        if (ObjectUtil.isNotNull(daDoctorAssistantEntity) && ObjectUtil.isNotNull(daDoctorAssistantEntity.getRealName())) {
                            realName = daDoctorAssistantEntity.getRealName();
                        }
                    } else {
                        // 获取角色信息
                        if (roleId != null) {
                            if (Objects.equals(roleId, 4L)) {
                                vo.setRemarkRole("健管");
                            } else if (Objects.equals(roleId, 201L) || (Objects.equals(roleId, 3L))) {
                                vo.setRemarkRole("BD");
                            }
                        }
                    }
                    vo.setRemarkName(realName);
                }
            }
        }
        return vo;
    }

    @Override
    public List<Long> getDoctorRemarkList(List<Long> ucDoctorIds) {
        // 如果为空，那就直接返回
        if (ucDoctorIds.isEmpty()) {
            return new ArrayList<>();
        }
        // 获取所有医生的协同备注
        Wrapper<RemarkInfoEntity> wrapper = Wrappers.<RemarkInfoEntity>lambdaQuery()
                .in(RemarkInfoEntity::getBeRemarkUcUserId, ucDoctorIds)
                .eq(RemarkInfoEntity::getRemarkPersonType, RemarkConstant.REMARK_PERSON_TYPE_BD_AND_DA)
                .eq(RemarkInfoEntity::getBeRemarkPersonType, RemarkConstant.BE_REMARK_PERSON_TYPE_DOCTOR)
                .eq(RemarkInfoEntity::getBeRemarkType, RemarkConstant.BE_REMARK_TYPE_TOGETHER)
                .eq(RemarkInfoEntity::getDelFlag, RemarkConstant.NOT_DEL_FLAG);
        List<RemarkInfoEntity> list = this.list(wrapper);
        // 获取有协同备注的ucUserIds
        return list.stream().map(RemarkInfoEntity::getBeRemarkUcUserId).distinct().collect(Collectors.toList());
    }

    @Override
    public List<DoctorRemarkVO> getDoctorRemarkInfoList(List<Long> ucDoctorIds) {
        List<DoctorRemarkVO> voList = new ArrayList<>();
        // 如果为空，那就直接返回
        if (ucDoctorIds.isEmpty()) {
            return voList;
        }
        // 获取所有医生的协同备注
        Wrapper<RemarkInfoEntity> wrapper = Wrappers.<RemarkInfoEntity>lambdaQuery()
                .in(RemarkInfoEntity::getBeRemarkUcUserId, ucDoctorIds)
                .eq(RemarkInfoEntity::getRemarkPersonType, RemarkConstant.REMARK_PERSON_TYPE_BD_AND_DA)
                .eq(RemarkInfoEntity::getBeRemarkPersonType, RemarkConstant.BE_REMARK_PERSON_TYPE_DOCTOR)
                .eq(RemarkInfoEntity::getBeRemarkType, RemarkConstant.BE_REMARK_TYPE_TOGETHER)
                .eq(RemarkInfoEntity::getDelFlag, RemarkConstant.NOT_DEL_FLAG);
        List<RemarkInfoEntity> list = this.list(wrapper);
        for (RemarkInfoEntity entity : list) {
            DoctorRemarkVO vo = new DoctorRemarkVO();
            if (entity != null) {
                BeanUtils.copyProperties(entity, vo);
                // 这边注意不能拿createdBy，得先是changedBy
                Long searchUcUserId = 0L;
                Long roleId = null;
                String realName = "";
                if (!entity.getChangedBy().equals(0L)) {
                    // 说明改过了
                    searchUcUserId = entity.getChangedBy();
                    roleId = ucUserRoleService.selectUcUserRoleIdByUid(entity.getChangedBy());
                } else {
                    if (!entity.getCreatedBy().equals(0L)) {
                        searchUcUserId = entity.getCreatedBy();
                        roleId = ucUserRoleService.selectUcUserRoleIdByUid(entity.getCreatedBy());
                    }
                }
                if (ObjectUtil.notEqual(searchUcUserId, 0L)) {
                    // 获取身份信息
                    if (entity.getRemarkPersonType().equals(RemarkConstant.REMARK_PERSON_TYPE_BD)) {
                        vo.setRemarkRole("BD");
                        // 去查BD表
                        BsUserInfoEntity bsUserInfoEntity = bsUserInfoService.selectByUcUserId(searchUcUserId);
                        if (ObjectUtil.isNotNull(bsUserInfoEntity) && ObjectUtil.isNotNull(bsUserInfoEntity.getUserName())) {
                            realName = bsUserInfoEntity.getUserName();
                        }
                    } else if (entity.getRemarkPersonType().equals(RemarkConstant.REMARK_PERSON_TYPE_BD_AND_DA)) {
                        vo.setRemarkRole("健管");
                        // 去查健管表
                        DaDoctorAssistantEntity daDoctorAssistantEntity = daDoctorAssistantService.selectByUcUserId(searchUcUserId);
                        if (ObjectUtil.isNotNull(daDoctorAssistantEntity) && ObjectUtil.isNotNull(daDoctorAssistantEntity.getRealName())) {
                            realName = daDoctorAssistantEntity.getRealName();
                        }
                    } else {
                        // 获取角色信息
                        if (roleId != null) {
                            if (Objects.equals(roleId, 4L)) {
                                vo.setRemarkRole("健管");
                            } else if (Objects.equals(roleId, 201L) || (Objects.equals(roleId, 3L))) {
                                vo.setRemarkRole("BD");
                            }
                        }
                    }
                    vo.setRemarkName(realName);
                }
            }
            voList.add(vo);
        }
        return voList;
    }

    /**
     * 获取患者备注列表
     *
     * @param remarkRemoteRequest
     * @return
     */
    @Override
    public List<PatientRemarkVO> getRemarkListByUcUserIds(RemarkRemoteRequest remarkRemoteRequest) {
        log.info("获取患者备注列表 remarkRemoteRequest:{}", JSONObject.toJSONString(remarkRemoteRequest));
        Ensure.that(remarkRemoteRequest).isNotNull().orThrowBusinessException("参数不能为空");
        Ensure.that(remarkRemoteRequest.getUcDoctorId()).isNotNull().orThrowBusinessException("医生id不能为空");
        if (CollUtil.isEmpty(remarkRemoteRequest.getPatientUcUserIds())) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<RemarkInfoEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(RemarkInfoEntity::getBeRemarkPersonType, 1)
                .eq(RemarkInfoEntity::getBusinessId, remarkRemoteRequest.getUcDoctorId())
                .in(RemarkInfoEntity::getBeRemarkUcUserId, remarkRemoteRequest.getPatientUcUserIds())
                .eq(RemarkInfoEntity::getDelFlag, 0);
        List<RemarkInfoEntity> list = this.list(queryWrapper);
        // 根据ucUserId分组 按照id降序 然后只取beRemarkType=2和beRemarkType=3的第一条数据放到新的集合中，也就是说这个新的集合中只对于一个ucUserIdbeRemarkType=2和beRemarkType=3的数据只会有一条
        // 根据ucUserId分组并按id降序排序，提取类型为2和3的首条记录
        Map<Long, List<RemarkInfoEntity>> groupedMap = list.stream()
                .collect(Collectors.groupingBy(RemarkInfoEntity::getBeRemarkUcUserId));

        //查BD信息
        List<Long> bdUcUserIds = list.stream()
                .filter(e -> e.getRemarkPersonType().equals(RemarkConstant.REMARK_PERSON_TYPE_BD))
                .map(e -> {
                    if (e.getChangedBy() != 0L) {
                        return e.getChangedBy();
                    } else {
                        return e.getCreatedBy();
                    }
                })
                .collect(Collectors.toList());
        log.info("getRemarkListByUcUserIds bdUcUserIds:{}", bdUcUserIds);
        Map<Long, BsUserInfoEntity> bdMap;
        if (CollUtil.isNotEmpty(bdUcUserIds)) {
            List<BsUserInfoEntity> bsUserInfoEntities = bsUserInfoService.selectByUcUserIds(bdUcUserIds);
            bdMap = bsUserInfoEntities.stream().collect(Collectors.toMap(BsUserInfoEntity::getUcUserId, v -> v, (v1, v2) -> v1));
        } else {
            bdMap = Collections.emptyMap();
        }
        log.info("getRemarkListByUcUserIds bdMap:{}", bdMap);

        //查健管信息
        List<Long> daUcUserIds = list.stream()
                .filter(e -> e.getRemarkPersonType().equals(RemarkConstant.REMARK_PERSON_TYPE_BD_AND_DA))
                .map(e -> {
                    if (e.getChangedBy() != 0L) {
                        return e.getChangedBy();
                    } else {
                        return e.getRemarkId();
                    }
                })
                .collect(Collectors.toList());
        Map<Long, DaDoctorAssistantEntity> daMap;
        if (CollUtil.isNotEmpty(daUcUserIds)) {
            List<DaDoctorAssistantEntity> daDoctorAssistantEntities = daDoctorAssistantService.selectByUcUserIds(daUcUserIds);
            daMap = daDoctorAssistantEntities.stream().collect(Collectors.toMap(DaDoctorAssistantEntity::getUcUserId, v -> v, (v1, v2) -> v1));
        } else {
            daMap = Collections.emptyMap();
        }

        List<PatientRemarkVO> resultList = new ArrayList<>();

        groupedMap.forEach((ucUserId, entityList) -> {
            // 按id降序排序
            List<RemarkInfoEntity> sortedList = entityList.stream()
                    .sorted(Comparator.comparing(RemarkInfoEntity::getId).reversed())
                    .collect(Collectors.toList());

            RemarkInfoEntity type2Entity = null;
            RemarkInfoEntity type3Entity = null;

            for (RemarkInfoEntity entity : sortedList) {
                Integer remarkType = entity.getBeRemarkType();
                if (type2Entity == null && remarkType == 2) {
                    type2Entity = entity;
                }
                if (type3Entity == null && remarkType == 3) {
                    type3Entity = entity;
                }
                // 提前退出循环，如果已找到两种类型的数据
                if (type2Entity != null && type3Entity != null) {
                    break;
                }
            }

            // 转换并添加到结果列表
            if (type2Entity != null) {
                Long searchUcUserId = null;
                if (type2Entity.getChangedBy() != 0L) {
                    searchUcUserId = type2Entity.getChangedBy();
                } else {
                    searchUcUserId = type2Entity.getCreatedBy();
                }
                PatientRemarkVO patientRemarkVO = BeanUtil.copyProperties(type2Entity, PatientRemarkVO.class);
                if (type2Entity.getRemarkPersonType().equals(RemarkConstant.REMARK_PERSON_TYPE_BD)) {
                    patientRemarkVO.setRemarkRole("BD");
                    patientRemarkVO.setRemarkName(Objects.isNull(bdMap.get(searchUcUserId)) ? null : bdMap.get(searchUcUserId).getUserName());
                }
                if (type2Entity.getRemarkPersonType().equals(RemarkConstant.REMARK_PERSON_TYPE_BD_AND_DA)) {
                    patientRemarkVO.setRemarkRole("健管");
                    patientRemarkVO.setRemarkName(Objects.isNull(daMap.get(searchUcUserId)) ? null : daMap.get(searchUcUserId).getRealName());
                }
                resultList.add(patientRemarkVO);
            }
            if (type3Entity != null) {
                Long searchUcUserId = null;
                if (type3Entity.getChangedBy() != 0L) {
                    searchUcUserId = type3Entity.getChangedBy();
                } else {
                    searchUcUserId = type3Entity.getCreatedBy();
                }
                PatientRemarkVO patientRemarkVO = BeanUtil.copyProperties(type3Entity, PatientRemarkVO.class);
                if (type3Entity.getRemarkPersonType().equals(RemarkConstant.REMARK_PERSON_TYPE_BD)) {
                    patientRemarkVO.setRemarkRole("BD");
                    patientRemarkVO.setRemarkName(Objects.isNull(bdMap.get(searchUcUserId)) ? null : bdMap.get(searchUcUserId).getUserName());
                }
                if (type3Entity.getRemarkPersonType().equals(RemarkConstant.REMARK_PERSON_TYPE_BD_AND_DA)) {
                    patientRemarkVO.setRemarkRole("健管");
                    patientRemarkVO.setRemarkName(Objects.isNull(daMap.get(searchUcUserId)) ? null : daMap.get(searchUcUserId).getRealName());
                }
                resultList.add(patientRemarkVO);
            }
        });

        return resultList;
    }
}
