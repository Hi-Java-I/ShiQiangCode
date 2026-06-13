package com.drstrong.health.user.service.ucenter.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.strong.common.utils.CollectionUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.constant.GlobalConstant;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.user.dao.UcScanRecordDao;
import com.drstrong.health.user.domain.source.JumpProjectOrDoctorInfo;
import com.drstrong.health.user.domain.source.UcUserSourceInfo;
import com.drstrong.health.user.dto.request.UcScanAccompanyRequest;
import com.drstrong.health.user.dto.response.UcScanRecordResponse;
import com.drstrong.health.user.entity.PatientEntity;
import com.drstrong.health.user.entity.UcScanRecordEntity;
import com.drstrong.health.user.enums.UcUserSourceEnum;
import com.drstrong.health.user.properties.usercenter.UcUserSourceProperties;
import com.drstrong.health.user.service.patient.IPatientService;
import com.drstrong.health.user.service.ucenter.IUcScanRecordService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * <p>
 * 用户扫码记录表 服务实现类
 * </p>
 *
 * @author zhaoyingjie@cnstrong.cn
 * @since 2021-11-11
 */
@Service
@Slf4j
public class UcScanRecordServiceImpl extends ServiceImpl<UcScanRecordDao, UcScanRecordEntity> implements IUcScanRecordService {

    @Resource
    private UcUserSourceProperties ucUserSourceProperties;

    @Resource
    private IPatientService patientService;

    @Override
    @Async("asyncServiceExecutor")
    public void recordScan(UcUserSourceInfo ucUserSourceInfo) {
        if (null == ucUserSourceInfo) {
            return;
        }
        // 1.只记录解螺旋机构的扫码记录 - 可以nacos动态配置
//        if (ucUserSourceProperties.getScanRecordSourceList().contains(ucUserSourceInfo.getSource())) {
        save(buildByUcUserSourceInfo(ucUserSourceInfo));
//        }
    }

    private UcScanRecordEntity buildByUcUserSourceInfo(UcUserSourceInfo ucUserSourceInfo) {
        UcScanRecordEntity scanRecord = new UcScanRecordEntity();
        Optional<UcUserSourceInfo> optional = Optional.ofNullable(ucUserSourceInfo);
        scanRecord.setInviteeOpenId(optional.map(UcUserSourceInfo::getInviteeOpenId).orElse(CharSequenceUtil.EMPTY));
        scanRecord.setInviteeUnionId(optional.map(UcUserSourceInfo::getInviteeUnionId).orElse(CharSequenceUtil.EMPTY));
        scanRecord.setUserSource(optional.map(UcUserSourceInfo::getSource).orElse(UcUserSourceEnum.UNKNOWN.getValue()));
        scanRecord.setInviterId(optional.map(UcUserSourceInfo::getInviterId).orElse(GlobalConstant.ADMIN));
        scanRecord.setInviteeAccountType(optional.map(UcUserSourceInfo::getInviteeAccountType).orElse(0));
        scanRecord.setInviterAccountType(optional.map(UcUserSourceInfo::getInviterAccountType).orElse(0));
        scanRecord.setRemarks(optional.map(UcUserSourceInfo::getRemarks).orElse(CharSequenceUtil.EMPTY));
        scanRecord.setChangedBy(GlobalConstant.ADMIN);
        scanRecord.setCreatedBy(GlobalConstant.ADMIN);
        scanRecord.setDelFlag(YesNoEnum.NO.getValue());
        return scanRecord;
    }

    /**
     * 查询最后一次的扫码来源
     *
     * @param unionId
     * @param source
     * @author liuqiuyi
     * @date 2025/3/4 20:13
     */
    @Override
    public UcScanRecordResponse queryLastScanRecord(String unionId, Integer source) {
        if (StrUtil.isBlank(unionId)) {
            return null;
        }
        UcScanRecordEntity ucScanRecordEntity = lambdaQuery().eq(UcScanRecordEntity::getInviteeUnionId, unionId)
                .eq(UcScanRecordEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(Objects.nonNull(source), UcScanRecordEntity::getUserSource, source)
                .orderByDesc(UcScanRecordEntity::getId)
                .last("limit 1")
                .select(UcScanRecordEntity::getInviteeUnionId,
                        UcScanRecordEntity::getUserSource,
                        UcScanRecordEntity::getInviterId,
                        UcScanRecordEntity::getCreatedAt)
                .one();
        if (Objects.isNull(ucScanRecordEntity)) {
            return null;
        }
        log.info("根据unionId查询到的最后一次扫码记录的id为:{},unionId:{},source:{}", ucScanRecordEntity.getId(), unionId, source);
        return UcScanRecordResponse.builder()
                .inviteeUnionId(ucScanRecordEntity.getInviteeUnionId())
                .userSource(ucScanRecordEntity.getUserSource())
                .scanTime(ucScanRecordEntity.getCreatedAt())
                .doctorUcId(ucScanRecordEntity.getInviterId())
                .build();
    }

    /**
     * 批量查询最后一次的扫码来源
     *
     * @param unionId
     * @param sources
     * @author liuqiuyi
     * @date 2025/3/4 20:13
     */
    @Override
    public UcScanRecordResponse queryLastScanListRecord(String unionId, List<Integer> sources) {
        if (StrUtil.isBlank(unionId)) {
            return null;
        }
        UcScanRecordEntity ucScanRecordEntity = lambdaQuery().eq(UcScanRecordEntity::getInviteeUnionId, unionId)
                .eq(UcScanRecordEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .in(CollectionUtils.isNotEmpty(sources), UcScanRecordEntity::getUserSource, sources)
                .orderByDesc(UcScanRecordEntity::getId)
                .last("limit 1")
                .select(UcScanRecordEntity::getInviteeUnionId,
                        UcScanRecordEntity::getUserSource,
                        UcScanRecordEntity::getInviterId,
                        UcScanRecordEntity::getCreatedAt)
                .one();
        if (Objects.isNull(ucScanRecordEntity)) {
            return null;
        }
        log.info("批量根据unionId查询到的最后一次扫码记录的id为:{},unionId:{},source:{}", ucScanRecordEntity.getId(), unionId, sources);
        return UcScanRecordResponse.builder()
                .inviteeUnionId(ucScanRecordEntity.getInviteeUnionId())
                .userSource(ucScanRecordEntity.getUserSource())
                .scanTime(ucScanRecordEntity.getCreatedAt())
                .doctorUcId(ucScanRecordEntity.getInviterId())
                .build();
    }

    @Override
    public List<UcScanRecordResponse> queryTodayScanRecord(String unionId) {
        if (StrUtil.isBlank(unionId)) {
            return Lists.newArrayList();
        }
        List<UcScanRecordEntity> ucScanRecordEntities = lambdaQuery()
                .eq(UcScanRecordEntity::getInviteeUnionId, unionId)
                .eq(UcScanRecordEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .between(UcScanRecordEntity::getCreatedAt, DateUtil.beginOfDay(new Date()), DateUtil.endOfDay(new Date()))
                .orderByDesc(UcScanRecordEntity::getId)
                .select(UcScanRecordEntity::getInviteeUnionId,
                        UcScanRecordEntity::getRemarks,
                        UcScanRecordEntity::getUserSource,
                        UcScanRecordEntity::getInviterId,
                        UcScanRecordEntity::getCreatedAt)
                .list();
        return ucScanRecordEntities.stream()
                .map(o -> UcScanRecordResponse.builder()
                        .inviteeUnionId(o.getInviteeUnionId())
                        .userSource(o.getUserSource())
                        .scanTime(o.getCreatedAt())
                        .doctorUcId(o.getInviterId())
                        .remarks(o.getRemarks())
                        .build())
                .collect(Collectors.toList());


    }

    @Override
    public List<UcScanRecordResponse> queryReceiveScanRecordList(UcScanAccompanyRequest request) {
        Ensure.that(request).isNotNull().orThrowBusinessException("参数不能为空");
        if (Objects.isNull(request.getUnionId()) || CollUtil.isEmpty(request.getSources())){
            return Lists.newArrayList();
        }
        List<UcScanRecordEntity> ucScanRecordEntities = lambdaQuery()
                .eq(UcScanRecordEntity::getInviteeUnionId, request.getUnionId())
                .eq(UcScanRecordEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .in(UcScanRecordEntity::getUserSource, request.getSources())
                .orderByDesc(UcScanRecordEntity::getId)
                .select(UcScanRecordEntity::getInviteeUnionId,
                        UcScanRecordEntity::getRemarks,
                        UcScanRecordEntity::getUserSource,
                        UcScanRecordEntity::getInviterId,
                        UcScanRecordEntity::getCreatedAt)
                .list();
        return ucScanRecordEntities.stream()
                .map(o -> UcScanRecordResponse.builder()
                        .inviteeUnionId(o.getInviteeUnionId())
                        .userSource(o.getUserSource())
                        .scanTime(o.getCreatedAt())
                        .doctorUcId(o.getInviterId())
                        .remarks(o.getRemarks())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public UcScanRecordEntity queryLastRecordByUcUserIdAndSource(Long ucDoctorId, Integer source) {
        if (null == ucDoctorId || null == source) {
            return null;
        }
        Long userId = UserUtil.getUserId();
        List<PatientEntity> patientEntities = patientService.selectByUcUserId(userId);
        List<String> unionId = patientEntities.stream().map(PatientEntity::getUnionId).filter(CharSequenceUtil::isNotEmpty).distinct().collect(Collectors.toList());
        if (CollUtil.isEmpty(unionId)) {
            return null;
        }
        UcScanRecordEntity project = getUcScanRecordEntity(source, unionId.get(0));
        UcScanRecordEntity doctor = getUcScanRecordEntity(ucDoctorId, unionId.get(0));

        Long projectId = Optional.ofNullable(project).map(UcScanRecordEntity::getId).orElse(0L);
        Long doctorId = Optional.ofNullable(doctor).map(UcScanRecordEntity::getId).orElse(0L);
        UcScanRecordEntity lastScanRecord = projectId >= doctorId ? project : doctor;
        log.info("查询最后一次扫码记录 ucDoctorId:{},source:{}, project:{}, doctor:{}, lastScanRecord:{}", ucDoctorId, source, projectId, doctorId, lastScanRecord);
        return lastScanRecord;
    }

    @Override
    public JumpProjectOrDoctorInfo JumpProjectOrDoctorInfo(Long ucUserId, Integer source) {
        UcScanRecordEntity ucScanRecordEntity = queryLastRecordByUcUserIdAndSource(ucUserId, source);
        JumpProjectOrDoctorInfo jumpProjectOrDoctorInfo = new JumpProjectOrDoctorInfo();
        if (null == ucScanRecordEntity) {
            return jumpProjectOrDoctorInfo;
        }

        /**
         * 最新扫码来源为医生个人码  则跳转三方会话  为项目码  则查询是否绑定
         */
        if (Objects.equals(UcUserSourceEnum.WECHAT_DOCTOR_CODE.getValue(), Optional.of(ucScanRecordEntity).map(UcScanRecordEntity::getUserSource).orElse(0))) {
            log.info("最新扫码来源为医生个人码 ucDoctorId:{},source:{}", ucUserId, source);
            jumpProjectOrDoctorInfo.setJumpProjectFlag(1);
            jumpProjectOrDoctorInfo.setSource(ucScanRecordEntity.getUserSource());
            jumpProjectOrDoctorInfo.setUcDoctorId(ucScanRecordEntity.getInviterId());
        }
        return jumpProjectOrDoctorInfo;
    }

    private UcScanRecordEntity getUcScanRecordEntity(Long ucDoctorId, String unionId) {
        LambdaQueryWrapper<UcScanRecordEntity> doctorWrapper = Wrappers.<UcScanRecordEntity>lambdaQuery().eq(UcScanRecordEntity::getInviteeUnionId, unionId)
                .eq(UcScanRecordEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(UcScanRecordEntity::getUserSource, UcUserSourceEnum.WECHAT_DOCTOR_CODE.getValue())
                .eq(UcScanRecordEntity::getInviterId, ucDoctorId)
                .orderByDesc(UcScanRecordEntity::getId)
                .last("limit 1");
        return getOne(doctorWrapper);
    }

    private UcScanRecordEntity getUcScanRecordEntity(Integer source, String unionId) {
        LambdaQueryWrapper<UcScanRecordEntity> queryChainWrapper = Wrappers.<UcScanRecordEntity>lambdaQuery().eq(UcScanRecordEntity::getInviteeUnionId, unionId)
                .eq(UcScanRecordEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(UcScanRecordEntity::getUserSource, source)
                .orderByDesc(UcScanRecordEntity::getId)
                .last("limit 1");
        return getOne(queryChainWrapper);
    }

    /**
     * unionId必传 其他可选
     * @param sources
     * @param unionId
     * @param limit
     * @return
     */
    public List<UcScanRecordEntity> getUcScanRecordEntityList(List<Integer> sources, String unionId, Integer limit) {
        // unionId必传  （为空时 会造成无索引查询 甚至全表查询  因此返回空）
        if (StrUtil.isBlank(unionId)) {
            return Lists.newArrayList();
        }
        LambdaQueryWrapper<UcScanRecordEntity> queryWrapper = Wrappers.<UcScanRecordEntity>lambdaQuery()
                .eq(UcScanRecordEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(UcScanRecordEntity::getInviteeUnionId, unionId)
                .in(CollectionUtil.isNotEmpty(sources), UcScanRecordEntity::getUserSource, sources)
                .orderByDesc(UcScanRecordEntity::getId);
        if (limit != null) {
            queryWrapper.last("limit " + limit);
        }
        return this.list(queryWrapper);
    }

    /**
     * 根据unionId查询扫码记录
     *
     * @param unionId
     * @author liuqiuyi
     * @date 2025/8/28 9:54
     */
    @Override
    public List<Long> listScanRecordIdByUnionId(String unionId) {
        if (StrUtil.isBlank(unionId)) {
            return Lists.newArrayList();
        }
        List<UcScanRecordEntity> ucScanRecordEntityList = lambdaQuery().eq(UcScanRecordEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .eq(UcScanRecordEntity::getInviteeUnionId, unionId)
                .select(UcScanRecordEntity::getId)
                .list();
        return ucScanRecordEntityList.stream().map(UcScanRecordEntity::getId).collect(Collectors.toList());
    }

    /**
     * 根据主键id更新信息
     *
     * @param ids
     * @param unionId
     * @param openId
     * @author liuqiuyi
     * @date 2025/8/28 10:10
     */
    @Override
    public boolean updateScanRecordEntityByIds(List<Long> ids, String unionId, String openId) {
        return lambdaUpdate().in(UcScanRecordEntity::getId, ids)
                .set(StrUtil.isNotBlank(unionId), UcScanRecordEntity::getInviteeUnionId, unionId)
                .set(StrUtil.isNotBlank(openId), UcScanRecordEntity::getInviteeOpenId, openId)
                .update();
    }

    @Override
    public UcScanRecordResponse queryLastSmartScan(String remark, List<Integer> sources) {
        if (remark == null){
            return null;
        }
        LambdaQueryWrapper<UcScanRecordEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UcScanRecordEntity::getDelFlag, DelFlagEnum.NO.getValue())
                .in(UcScanRecordEntity::getUserSource, sources)
                .eq(UcScanRecordEntity::getRemarks, remark)
                .last("limit 1");
        UcScanRecordEntity ucScanRecordEntity = this.getOne(queryWrapper);
        if (Objects.isNull(ucScanRecordEntity)) {
            return null;
        }
        log.info("根据remark查询最后一次扫码记录:{},remark:{},source:{}", ucScanRecordEntity.getId(), remark, sources);
        return UcScanRecordResponse.builder()
                .inviteeUnionId(ucScanRecordEntity.getInviteeUnionId())
                .userSource(ucScanRecordEntity.getUserSource())
                .scanTime(ucScanRecordEntity.getCreatedAt())
                .doctorUcId(ucScanRecordEntity.getInviterId())
                .build();
    }
}
