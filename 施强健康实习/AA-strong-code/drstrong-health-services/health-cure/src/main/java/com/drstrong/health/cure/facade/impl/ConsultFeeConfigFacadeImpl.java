package com.drstrong.health.cure.facade.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.lang.Assert;
import cn.hutool.core.text.StrPool;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.drstrong.health.common.enums.AccountTypeEnum;
import com.drstrong.health.common.enums.ConsultFeeConfigServiceTypeEnum;
import com.drstrong.health.common.enums.cure.ConsultFeeConfigStatusEnum;
import com.drstrong.health.common.exception.BusinessException;
import com.drstrong.health.common.request.cure.CureChargeFeeRequest;
import com.drstrong.health.common.response.cure.CureConsultFeeResponse;
import com.drstrong.health.cure.dto.cure.ConsultFeeConfigSaveDTO;
import com.drstrong.health.cure.entity.cure.ConsultFeeConfigEntity;
import com.drstrong.health.cure.enums.ConsultTypeEnum;
import com.drstrong.health.cure.facade.ConsultFeeConfigFacade;
import com.drstrong.health.cure.mapper.DoctorMapper;
import com.drstrong.health.cure.request.cure.SaveOrUpdatePatientConsultFeeRequest;
import com.drstrong.health.cure.request.cure.UpdateGlobalConsultFeeRequest;
import com.drstrong.health.cure.response.cure.GlobalConsultFeeResponse;
import com.drstrong.health.cure.service.ILogService;
import com.drstrong.health.cure.service.cure.ConsultFeeConfigService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author liuqiuyi
 * @date 2025/10/29 14:34
 */
@Slf4j
@Service
public class ConsultFeeConfigFacadeImpl implements ConsultFeeConfigFacade {
    private static final Integer BATCH_SIZE = 1000;
    @Resource
    ConsultFeeConfigService consultFeeConfigService;
    @Resource
    ILogService logService;

    // 39/10/24 依次为 收费（元）/问诊次数（-1代表无限）/问诊时长（小时）
    @Value("#{'${init.global.config.list:39/10/24,69/10/24,149/10/24}'.split(',')}")
    private List<String> initGlobalConsultFeeConfigList;

    // 100/-1/15 依次为 收费（元）/问诊次数（-1代表无限）/问诊时长（分钟）
    @Value("#{'${init.global.config.phone.list:100/-1/15,200/-1/30}'.split(',')}")
    private List<String> initPhoneGlobalConsultFeeConfigList;

    // 200/-1/15 依次为 收费（元）/问诊次数（-1代表无限）/问诊时长（分钟）
    @Value("#{'${init.global.config.phone.list:200/-1/15,400/-1/30}'.split(',')}")
    private List<String> initVideoGlobalConsultFeeConfigList;

    // 依次是最小问诊时长（分），最大问诊时长（分），最小问诊费用（分），最大问诊费用（分）
    @Value("#{'${init.global.config.phone.range:1,1440,100,10000000}'.split(',')}")
    private List<String> phoneConsultFeeConfigRange;

    // 依次是最小问诊时长（分），最大问诊时长（分），最小问诊费用（分），最大问诊费用（分）
    @Value("#{'${init.global.config.video.range:1,1440,100,10000000}'.split(',')}")
    private List<String> videoConsultFeeConfigRange;
    @Autowired
    private DoctorMapper doctorMapper;

    /**
     * 保存或者更新医患图文咨询费
     *
     * @param consultFeeConfigSaveDto
     * @author liuqiuyi
     * @date 2025/10/29 14:42
     */
    @Override
    public void saveOrUpdateConsultFee(ConsultFeeConfigSaveDTO consultFeeConfigSaveDto) {
        log.info("保存或者更新医患图文咨询费入参：{}", JSONUtil.toJsonStr(consultFeeConfigSaveDto));
        // 1.入参校验
        checkSaveOrUpdateParam(consultFeeConfigSaveDto);
        // 2.保存或者更新
        Long consultFeeConfigId = consultFeeConfigService.saveOrUpdateFeeConfigAsLock(consultFeeConfigSaveDto);
        // 3.保存操作日志
        logService.sendSaveOrUpdateConsultFeeConfigLog(consultFeeConfigSaveDto, consultFeeConfigId);
    }

    /**
     * 批量保存或者更新指定患者的图文咨询费
     *
     * @param saveOrUpdatePatientConsultFeeRequest
     * @author liuqiuyi
     * @date 2025/10/29 17:36
     */
    @Override
    public void listSaveOrUpdatePatientConsultFee(SaveOrUpdatePatientConsultFeeRequest saveOrUpdatePatientConsultFeeRequest) {
        Assert.isTrue(ObjectUtil.notEqual(saveOrUpdatePatientConsultFeeRequest.getTimes(), 0L), () -> new BusinessException("问诊对话次数不能为0"));
        saveOrUpdatePatientConsultFeeRequest.setCharge(saveOrUpdatePatientConsultFeeRequest.getCharge() * 100);
        saveOrUpdatePatientConsultFeeRequest.setDuration(saveOrUpdatePatientConsultFeeRequest.getDuration() * 60);

        List<Long> logConfigIds = Lists.newArrayList();
        // 1.批量更新的场景
        if (CollectionUtil.isNotEmpty(saveOrUpdatePatientConsultFeeRequest.getConsultFeeConfigIdList())) {
            List<List<Long>> splits = CollectionUtil.split(saveOrUpdatePatientConsultFeeRequest.getConsultFeeConfigIdList(), BATCH_SIZE);
            for (List<Long> split : splits) {
                saveOrUpdatePatientConsultFeeRequest.setConsultFeeConfigIdList(Sets.newHashSet(split));
                List<Long> configIds = consultFeeConfigService.listUpdatePatientConsultFeeAsLock(saveOrUpdatePatientConsultFeeRequest);
                logConfigIds.addAll(configIds);
            }
        }
        // 2.批量插入的场景
        if (CollectionUtil.isNotEmpty(saveOrUpdatePatientConsultFeeRequest.getUcPatientIdList())) {
            Assert.notNull(saveOrUpdatePatientConsultFeeRequest.getUcDoctorId(), () -> new BusinessException("医生账户中心Id不能为空"));
            List<List<Long>> splits = CollectionUtil.split(saveOrUpdatePatientConsultFeeRequest.getUcPatientIdList(), BATCH_SIZE);
            for (List<Long> split : splits) {
                saveOrUpdatePatientConsultFeeRequest.setUcPatientIdList(Sets.newHashSet(split));
                List<Long> configIds = consultFeeConfigService.listSavePatientConsultFeeAsLock(saveOrUpdatePatientConsultFeeRequest);
                logConfigIds.addAll(configIds);
            }
        }
        // 3.保存操作日志
        logService.sendSaveOrUpdatePatientConsultFeeConfigLog(saveOrUpdatePatientConsultFeeRequest, logConfigIds);
    }

    /**
     * 删除指定患者的图文咨询费
     *
     * @param saveOrUpdatePatientConsultFeeRequest
     * @author liuqiuyi
     * @date 2025/11/1 10:25
     */
    @Override
    public void deletePatientConsultFee(SaveOrUpdatePatientConsultFeeRequest saveOrUpdatePatientConsultFeeRequest) {
        log.info("删除指定患者的图文咨询费入参：{}", JSONUtil.toJsonStr(saveOrUpdatePatientConsultFeeRequest));
        Assert.notNull(saveOrUpdatePatientConsultFeeRequest.getConsultFeeConfigIdList(), () -> new BusinessException("要删除的图文咨询费ID不能为空"));
        List<ConsultFeeConfigEntity> consultFeeConfigEntityList = consultFeeConfigService.listByIds(saveOrUpdatePatientConsultFeeRequest.getConsultFeeConfigIdList());
        Assert.isTrue(CollectionUtil.isNotEmpty(consultFeeConfigEntityList), () -> new BusinessException("要删除的图文咨询费不存在"));
        // 如果是医生操作的，校验绑定关系
        if (Objects.nonNull(saveOrUpdatePatientConsultFeeRequest.getUcDoctorId())) {
            consultFeeConfigEntityList.stream().filter(consultFeeConfigEntity -> ObjectUtil.notEqual(consultFeeConfigEntity.getUcDoctorId(), saveOrUpdatePatientConsultFeeRequest.getUcDoctorId()))
                    .findFirst()
                    .ifPresent(consultFeeConfigEntity -> {
                        throw new BusinessException("无权操作，不处理");
                    });
        }
        // 根据id逻辑删除
        consultFeeConfigService.deleteConsultFeeByIdList(saveOrUpdatePatientConsultFeeRequest);
        // 记录日志
        logService.sendDeletePatientConsultFee(saveOrUpdatePatientConsultFeeRequest);
    }

    private void checkSaveOrUpdateParam(ConsultFeeConfigSaveDTO consultFeeConfigSaveDto) {
        Assert.notNull(consultFeeConfigSaveDto.getTimes(), () -> new BusinessException("图文问诊对话次数不能为空"));
        Assert.isTrue(ObjectUtil.notEqual(consultFeeConfigSaveDto.getTimes(), 0L), () -> new BusinessException("问诊对话次数不能为0"));
        // 1.如果是更新操作，校验数据是否存在
        if (consultFeeConfigSaveDto.getConsultFeeConfigId() != null) {
            ConsultFeeConfigEntity consultFeeConfigEntity = consultFeeConfigService.getById(consultFeeConfigSaveDto.getConsultFeeConfigId());
            Assert.notNull(consultFeeConfigEntity, () -> new BusinessException("要更新的数据不存在"));
            Assert.isTrue(ObjectUtil.equal(consultFeeConfigSaveDto.getUcDoctorId(), consultFeeConfigEntity.getUcDoctorId()), () -> new BusinessException("无权操作，不处理"));
            consultFeeConfigSaveDto.setUcPatientId(consultFeeConfigEntity.getUcPatientId());
            consultFeeConfigSaveDto.setUcDoctorId(consultFeeConfigEntity.getUcDoctorId());
        } else {
            Assert.notNull(consultFeeConfigSaveDto.getUcDoctorId(), () -> new BusinessException("医生账户中心Id不能为空"));
            Assert.notNull(consultFeeConfigSaveDto.getUcPatientId(), () -> new BusinessException("患者账户中心Id不能为空"));
        }
        // 2.转换单位
        consultFeeConfigSaveDto.setCharge(consultFeeConfigSaveDto.getCharge() * 100);
        consultFeeConfigSaveDto.setDuration(consultFeeConfigSaveDto.getDuration() * 60);
        // 3.如果uc_patient_id=0时，charge必须要>0
        if (ObjectUtil.equal(consultFeeConfigSaveDto.getUcPatientId(), 0L)) {
            Assert.isTrue(consultFeeConfigSaveDto.getCharge() > 0, () -> new BusinessException("图文咨询费不能小于等于0"));
        } else {
            // 先根据医患id查询一遍，如果有则认为是更新操作（因为有些页面拿到的配置id可能不是当前医患的）
            List<ConsultFeeConfigEntity> consultFeeConfigEntityList = consultFeeConfigService.listByUcIdAndStatus(consultFeeConfigSaveDto.getUcDoctorId(), consultFeeConfigSaveDto.getUcPatientId(), null, ConsultFeeConfigServiceTypeEnum.GRAPHIC_CONSULTATION.getValue());
            if (CollectionUtil.isNotEmpty(consultFeeConfigEntityList)) {
                consultFeeConfigSaveDto.setConsultFeeConfigId(consultFeeConfigEntityList.get(0).getId());
            }
        }
    }

    /**
     * 查询医生全局图文咨询费列表
     *
     * @param ucDoctorId
     * @author liuqiuyi
     * @date 2025/10/29 21:00
     */
    @Override
    public List<GlobalConsultFeeResponse> queryGlobalConsultFee(Long ucDoctorId, Integer configStatus) {
        Assert.notNull(ucDoctorId, () -> new BusinessException("医生账户中心Id不能为空"));
        // 查询医生全局图文咨询费
        List<ConsultFeeConfigEntity> consultFeeConfigEntityList = consultFeeConfigService.listByUcIdAndStatus(ucDoctorId, 0L, configStatus, ConsultFeeConfigServiceTypeEnum.GRAPHIC_CONSULTATION.getValue());
        if (CollectionUtil.isEmpty(consultFeeConfigEntityList)) {
            return Lists.newArrayList();
        }
        // 返回前进行单位转换
        return consultFeeConfigEntityList.stream().map(consultFeeConfigEntity -> GlobalConsultFeeResponse.builder()
                .consultFeeConfigId(consultFeeConfigEntity.getId())
                .charge(consultFeeConfigEntity.getCharge() / 100)
                .times(consultFeeConfigEntity.getTimes())
                .duration(consultFeeConfigEntity.getDuration() / 60)
                .configStatus(consultFeeConfigEntity.getConfigStatus())
                .build()).collect(Collectors.toList());
    }

    @Override
    public List<GlobalConsultFeeResponse> queryGlobalVideoConsultFee(Long ucDoctorId, Integer configStatus) {
        Assert.notNull(ucDoctorId, () -> new BusinessException("医生账户中心Id不能为空"));
        // 查询医生全局电话咨询费
        List<ConsultFeeConfigEntity> consultFeeConfigEntityList = consultFeeConfigService.listByUcIdAndStatus(ucDoctorId, 0L, configStatus, ConsultFeeConfigServiceTypeEnum.VIDEO_CONSULTATION.getValue());
        if (CollectionUtil.isEmpty(consultFeeConfigEntityList)) {
            return Lists.newArrayList();
        }
        // 返回前进行单位转换
        return consultFeeConfigEntityList.stream().map(consultFeeConfigEntity -> GlobalConsultFeeResponse.builder()
                .consultFeeConfigId(consultFeeConfigEntity.getId())
                .charge(consultFeeConfigEntity.getCharge() / 100)
                .times(consultFeeConfigEntity.getTimes())
                .duration(consultFeeConfigEntity.getDuration())
                .configStatus(consultFeeConfigEntity.getConfigStatus())
                .build()).collect(Collectors.toList());
    }

    /**
     *  查询医生全局全部咨询费列表
     *
     * @param ucDoctorId
     * @param configStatus
     * @return {@link List }<{@link GlobalConsultFeeResponse }>
     */
    @Override
    public List<GlobalConsultFeeResponse> queryAllGlobalConsultFee(Long ucDoctorId, Integer configStatus) {
        Assert.notNull(ucDoctorId, () -> new BusinessException("医生账户中心Id不能为空"));
        // 查询医生全局全部咨询费
        List<ConsultFeeConfigEntity> consultFeeConfigEntityList = consultFeeConfigService.listByUcIdAndStatus(ucDoctorId, 0L, configStatus, null);
        if (CollectionUtil.isEmpty(consultFeeConfigEntityList)) {
            return Lists.newArrayList();
        }
        // 返回前进行单位转换
        return consultFeeConfigEntityList.stream().map(consultFeeConfigEntity -> GlobalConsultFeeResponse.builder()
                .consultFeeConfigId(consultFeeConfigEntity.getId())
                .charge(consultFeeConfigEntity.getCharge() / 100)
                .times(consultFeeConfigEntity.getTimes())
                .serviceType(consultFeeConfigEntity.getServiceType())
                // 如果为电话问诊返回单位为分钟，否则为小时
                .duration(getDurationByServiceType(consultFeeConfigEntity))
                .configStatus(consultFeeConfigEntity.getConfigStatus())
                .build()).collect(Collectors.toList());
    }

    private Long getDurationByServiceType(ConsultFeeConfigEntity entity) {
        switch (entity.getServiceType()) {
            case 0:
                // 图文咨询,转为小时
                return entity.getDuration() / 60;
            case 1:
                // 视频咨询
                return entity.getDuration();
            case 2:
                // 电话咨询
                return entity.getDuration();
            default:
                return 0L;
        }
    }


    /**
     *  查询医生全局电话咨询费列表
     *
     * @param ucDoctorId
     * @param configStatus
     * @return {@link List }<{@link GlobalConsultFeeResponse }>
     */
    @Override
    public List<GlobalConsultFeeResponse> queryGlobalPhoneConsultFee(Long ucDoctorId, Integer configStatus) {
        Assert.notNull(ucDoctorId, () -> new BusinessException("医生账户中心Id不能为空"));
        // 查询医生全局电话咨询费
        List<ConsultFeeConfigEntity> consultFeeConfigEntityList = consultFeeConfigService.listByUcIdAndStatus(ucDoctorId, 0L, configStatus, ConsultFeeConfigServiceTypeEnum.PHONE_CONSULTATION.getValue());
        if (CollectionUtil.isEmpty(consultFeeConfigEntityList)) {
            return Lists.newArrayList();
        }
        // 返回前进行单位转换
        return consultFeeConfigEntityList.stream().map(consultFeeConfigEntity -> GlobalConsultFeeResponse.builder()
                .consultFeeConfigId(consultFeeConfigEntity.getId())
                .charge(consultFeeConfigEntity.getCharge() / 100)
                .times(consultFeeConfigEntity.getTimes())
                .duration(consultFeeConfigEntity.getDuration())
                .configStatus(consultFeeConfigEntity.getConfigStatus())
                .build()).collect(Collectors.toList());
    }

    /**
     * 更新医生全局图文咨询费的启用状态
     *
     * @param updateGlobalConsultFeeRequest
     * @author liuqiuyi
     * @date 2025/10/29 21:10
     */
    @Override
    public void updateGlobalConsultFeeStatus(UpdateGlobalConsultFeeRequest updateGlobalConsultFeeRequest) {
        log.info("更新医生全局图文咨询费的启用状态入参：{}", JSONUtil.toJsonStr(updateGlobalConsultFeeRequest));
        Assert.notNull(ConsultFeeConfigStatusEnum.fromCode(updateGlobalConsultFeeRequest.getConfigStatus()), () -> new BusinessException("状态值错误"));
        // 1.校验数据是否存在
        ConsultFeeConfigEntity consultFeeConfigEntity = consultFeeConfigService.getById(updateGlobalConsultFeeRequest.getConsultFeeConfigId());
        Assert.notNull(consultFeeConfigEntity, () -> new BusinessException("要更新的数据不存在"));
        // 2.进行状态变更
        consultFeeConfigService.updateConfigStatus(updateGlobalConsultFeeRequest);
        // 3.记录日志
        logService.sendUpdateGlobalConsultFeeStatusLog(updateGlobalConsultFeeRequest);
    }

    /**
     * 删除医生全局图文咨询费
     *
     * @param updateGlobalConsultFeeRequest
     * @author liuqiuyi
     * @date 2025/10/29 21:28
     */
    @Override
    public void deleteGlobalConsultFee(UpdateGlobalConsultFeeRequest updateGlobalConsultFeeRequest) {
        log.info("删除医生全局图文咨询费入参：{}", JSONUtil.toJsonStr(updateGlobalConsultFeeRequest));
        // 1.校验数据是否存在
        ConsultFeeConfigEntity consultFeeConfigEntity = consultFeeConfigService.getById(updateGlobalConsultFeeRequest.getConsultFeeConfigId());
        Assert.notNull(consultFeeConfigEntity, () -> new BusinessException("要更新的数据不存在"));
        // 2.删除配置项
        consultFeeConfigService.deleteConsultFeeById(updateGlobalConsultFeeRequest);
        // 3.记录日志
        logService.sendDeleteGlobalConsultFeeLog(updateGlobalConsultFeeRequest);
    }

    /**
     * 根据医生查询医患图文咨询费列表
     *
     * @param cureChargeFeeRequest 包含医生ID、患者ID（可选）、配置状态（可选）的查询请求对象
     * @return 图文咨询费用配置响应列表，包含配置ID、医生ID、患者ID、费用金额及次数等信息
     */
    @Override
    public List<CureConsultFeeResponse> queryConsultFeeConfigByUcDoctorId(CureChargeFeeRequest cureChargeFeeRequest) {
        log.info("根据医生查询医患图文咨询费列表：{}", JSONUtil.toJsonStr(cureChargeFeeRequest));
        // 校验医生账户中心ID是否为空
        Assert.notNull(cureChargeFeeRequest.getUcDoctorId(), () -> new BusinessException("医生账户中心Id不能为空"));
        Assert.isTrue(ObjectUtil.isNotNull(cureChargeFeeRequest.getUcPatientId()) || CollectionUtil.isNotEmpty(cureChargeFeeRequest.getUcPatientIds()), () -> new BusinessException("患者账户中心Id不能为空"));
        // 调用服务层方法获取符合条件的咨询费配置实体列表
        List<ConsultFeeConfigEntity> consultFeeConfigEntityList;
        // 如果没有传递查询图文咨询类型，设置为图文咨询。
        cureChargeFeeRequest.setServiceType(ConsultFeeConfigServiceTypeEnum.GRAPHIC_CONSULTATION.getValue());
        if (CollectionUtil.isEmpty(cureChargeFeeRequest.getUcPatientIds())) {
            consultFeeConfigEntityList = consultFeeConfigService.listByUcIdAndStatus(cureChargeFeeRequest.getUcDoctorId(), cureChargeFeeRequest.getUcPatientId(), cureChargeFeeRequest.getConfigStatus(), cureChargeFeeRequest.getServiceType());
        } else {
            consultFeeConfigEntityList = consultFeeConfigService.listByUcIdAndStatus(cureChargeFeeRequest.getUcDoctorId(), cureChargeFeeRequest.getUcPatientIds(), cureChargeFeeRequest.getConfigStatus(), cureChargeFeeRequest.getServiceType());
        }
        // 如果没有找到匹配的数据，则返回空列表
        return buildCureConsultFeeResponses(consultFeeConfigEntityList);
    }

    /**
     * 根据医生查询医患咨询费列表
     *
     * @param cureChargeFeeRequest 包含医生ID、患者ID（可选）、配置状态（可选）的查询请求对象
     * @return 电话咨询费用配置响应列表，包含配置ID、医生ID、患者ID、费用金额及次数等信息
     */
    @Override
    public List<CureConsultFeeResponse> queryConsultFeeConfigByUcDoctorIdPublic(CureChargeFeeRequest cureChargeFeeRequest) {
        log.info("根据医生查询医患{}费列表：{}", ConsultFeeConfigServiceTypeEnum.getServiceTypeName(cureChargeFeeRequest.getServiceType()),JSONUtil.toJsonStr(cureChargeFeeRequest));
        // 校验医生账户中心ID是否为空
        Assert.notNull(cureChargeFeeRequest.getUcDoctorId(), () -> new BusinessException("医生账户中心Id不能为空"));
        // 调用服务层方法获取符合条件的咨询费配置实体列表
        List<ConsultFeeConfigEntity> consultFeeConfigEntityList;

        // 如果传递了状态，根据状态查询，否则查询已启用的
        if (ObjectUtil.isNull(cureChargeFeeRequest.getConfigStatus())) {
            cureChargeFeeRequest.setConfigStatus(ConsultFeeConfigStatusEnum.ENABLED.getCode());
        }

        if (CollectionUtil.isEmpty(cureChargeFeeRequest.getUcPatientIds())) {
            cureChargeFeeRequest.setUcPatientId(cureChargeFeeRequest.getUcPatientId() == null ? 0L : cureChargeFeeRequest.getUcPatientId());
            consultFeeConfigEntityList = consultFeeConfigService.listByUcIdAndStatus(cureChargeFeeRequest.getUcDoctorId(), cureChargeFeeRequest.getUcPatientId(), cureChargeFeeRequest.getConfigStatus(), cureChargeFeeRequest.getServiceType());
        } else {
            if (cureChargeFeeRequest.getUcPatientId() != null) {
                cureChargeFeeRequest.getUcPatientIds().add(cureChargeFeeRequest.getUcPatientId());
            }
            consultFeeConfigEntityList = consultFeeConfigService.listByUcIdAndStatus(cureChargeFeeRequest.getUcDoctorId(), cureChargeFeeRequest.getUcPatientIds(), cureChargeFeeRequest.getConfigStatus(), cureChargeFeeRequest.getServiceType());
        }
        // 如果没有找到匹配的数据，则返回空列表
        return buildCureConsultFeeResponses(consultFeeConfigEntityList);
    }

    /**
     * 根据患者查询医患图文咨询费列表
     *
     * @param cureChargeFeeRequest
     * @author liuqiuyi
     * @date 2025/10/31 10:19
     */
    @Override
    public List<CureConsultFeeResponse> queryConsultFeeConfigByUcPatientId(CureChargeFeeRequest cureChargeFeeRequest) {
        log.info("根据患者查询医患图文咨询费列表：{}", JSONUtil.toJsonStr(cureChargeFeeRequest));
        // 校验患者账户中心ID是否为空
        Assert.notNull(cureChargeFeeRequest.getUcPatientId(), () -> new BusinessException("患者账户中心Id不能为空"));
        Assert.isTrue(ObjectUtil.isNotNull(cureChargeFeeRequest.getUcDoctorId()) || CollectionUtil.isNotEmpty(cureChargeFeeRequest.getUcDoctorIds()), () -> new BusinessException("医生账户中心Id不能为空"));
        // 调用服务层方法获取符合条件的咨询费配置实体列表
        List<ConsultFeeConfigEntity> consultFeeConfigEntityList;
        if (CollectionUtil.isEmpty(cureChargeFeeRequest.getUcDoctorIds())) {
            consultFeeConfigEntityList = consultFeeConfigService.listByUcIdAndStatus(cureChargeFeeRequest.getUcDoctorId(), cureChargeFeeRequest.getUcPatientId(), cureChargeFeeRequest.getConfigStatus(), cureChargeFeeRequest.getServiceType());
        } else {
            consultFeeConfigEntityList = consultFeeConfigService.listByUcIdAndStatus(cureChargeFeeRequest.getUcDoctorIds(), cureChargeFeeRequest.getUcPatientId(), cureChargeFeeRequest.getConfigStatus(), cureChargeFeeRequest.getServiceType());
        }
        return buildCureConsultFeeResponses(consultFeeConfigEntityList);
    }

    private static List<CureConsultFeeResponse> buildCureConsultFeeResponses(List<ConsultFeeConfigEntity> consultFeeConfigEntityList) {
        // 如果没有找到匹配的数据，则返回空列表
        if (CollectionUtil.isEmpty(consultFeeConfigEntityList)) {
            return Lists.newArrayList();
        }
        // 将实体对象转换为响应对象，并收集为列表返回
        return consultFeeConfigEntityList.stream().map(consultFeeConfigEntity -> CureConsultFeeResponse.builder()
                .consultFeeConfigId(consultFeeConfigEntity.getId())
                .ucDoctorId(consultFeeConfigEntity.getUcDoctorId())
                .ucPatientId(consultFeeConfigEntity.getUcPatientId())
                .charge(consultFeeConfigEntity.getCharge())
                .times(consultFeeConfigEntity.getTimes())
                .duration(consultFeeConfigEntity.getDuration())
                .configStatus(consultFeeConfigEntity.getConfigStatus())
                .build()
        ).collect(Collectors.toList());
    }

    /**
     * 根据医生查询医患图文咨询费列表(每对医患按规则返回一条)
     *
     * @param cureChargeFeeRequest
     * @author liuqiuyi
     * @date 2025/10/30 14:32
     */
    @Override
    public List<CureConsultFeeResponse> queryConsultFeeConfigByUcDoctorIdFindOne(CureChargeFeeRequest cureChargeFeeRequest) {
        // 1.先查询医患设置的费用项目，目前一对医患只能有一种收费规则
        List<CureConsultFeeResponse> cureConsultFeeResponseList = queryConsultFeeConfigByUcDoctorId(cureChargeFeeRequest);
        Map<Long, CureConsultFeeResponse> ucPatientIdFeeConfigMap = cureConsultFeeResponseList.stream().collect(Collectors.toMap(CureConsultFeeResponse::getUcPatientId, dto -> dto, (v1, v2) -> v1));
        // 2.如果医患没有单独配置过，取医生全局的配置
        ConsultFeeConfigEntity doctorDefaultConfigEntity = null;
        List<ConsultFeeConfigEntity> consultFeeConfigEntityList = consultFeeConfigService.listByUcIdAndStatus(cureChargeFeeRequest.getUcDoctorId(), 0L, ConsultFeeConfigStatusEnum.ENABLED.getCode(), cureChargeFeeRequest.getServiceType());
        if (CollectionUtil.isNotEmpty(consultFeeConfigEntityList)) {
            consultFeeConfigEntityList.sort(Comparator.comparing(ConsultFeeConfigEntity::getCharge));
            doctorDefaultConfigEntity = consultFeeConfigEntityList.get(0);
        }
        // 3.如果都没有配置过，取系统全局配置
        ConsultFeeConfigEntity globalDefaultConfigEntity = consultFeeConfigService.getGlobalDefault();
        // 4.组装结果
        List<CureConsultFeeResponse> consultFeeResponseList = Lists.newArrayList();
        Set<Long> ucPatientIds = CollectionUtil.defaultIfEmpty(cureChargeFeeRequest.getUcPatientIds(), Sets.newHashSet());
        if (ObjectUtil.isNotNull(cureChargeFeeRequest.getUcPatientId())) {
            ucPatientIds.add(cureChargeFeeRequest.getUcPatientId());
        }
        for (Long ucPatientId : ucPatientIds) {
            CureConsultFeeResponse cureConsultFeeResponse = buildPatientFeeConfigFindOneByDoctorId(ucPatientId, cureChargeFeeRequest.getUcDoctorId(), ucPatientIdFeeConfigMap, doctorDefaultConfigEntity, globalDefaultConfigEntity);
            consultFeeResponseList.add(cureConsultFeeResponse);
        }
        return consultFeeResponseList;
    }


    /**
     *  根据医生查询医患电话咨询费列表(每对医患按规则返回一条)
     *
     * @param cureChargeFeeRequest
     * @return {@link List }<{@link CureConsultFeeResponse }>
     */
    @Override
    public List<CureConsultFeeResponse> queryPhoneConsultFeeConfigByUcDoctorIdFindOne(CureChargeFeeRequest cureChargeFeeRequest) {
        // 明确是查询电话咨询
        cureChargeFeeRequest.setServiceType(ConsultFeeConfigServiceTypeEnum.PHONE_CONSULTATION.getValue());
        // 1.先查询医患设置的费用项目，目前一对医患只能有一种收费规则
        List<CureConsultFeeResponse> cureConsultFeeResponseList = queryConsultFeeConfigByUcDoctorIdPublic(cureChargeFeeRequest);
        Map<Long, CureConsultFeeResponse> ucPatientIdFeeConfigMap = cureConsultFeeResponseList.stream().collect(Collectors.toMap(CureConsultFeeResponse::getUcPatientId, dto -> dto, (v1, v2) -> v1));
        // 2.如果医患没有单独配置过，取医生全局的配置
        ConsultFeeConfigEntity doctorDefaultConfigEntity = null;
        List<ConsultFeeConfigEntity> consultFeeConfigEntityList = consultFeeConfigService.listByUcIdAndStatus(cureChargeFeeRequest.getUcDoctorId(), 0L, ConsultFeeConfigStatusEnum.ENABLED.getCode(), cureChargeFeeRequest.getServiceType());
        log.info("取医生全局的电话咨询配置，consultFeeConfigEntityList:{}", consultFeeConfigEntityList);
        if (CollectionUtil.isNotEmpty(consultFeeConfigEntityList)) {
            consultFeeConfigEntityList.sort(Comparator.comparing(ConsultFeeConfigEntity::getCharge));
            doctorDefaultConfigEntity = consultFeeConfigEntityList.get(0);
        }
        // 3.组装结果
        List<CureConsultFeeResponse> consultFeeResponseList = Lists.newArrayList();
        Set<Long> ucPatientIds = CollectionUtil.defaultIfEmpty(cureChargeFeeRequest.getUcPatientIds(), Sets.newHashSet());
        if (ObjectUtil.isNotNull(cureChargeFeeRequest.getUcPatientId())) {
            ucPatientIds.add(cureChargeFeeRequest.getUcPatientId());
        }
        for (Long ucPatientId : ucPatientIds) {
            CureConsultFeeResponse cureConsultFeeResponse = buildPhonePatientFeeConfigFindOneByDoctorId(ucPatientId, cureChargeFeeRequest.getUcDoctorId(), ucPatientIdFeeConfigMap, doctorDefaultConfigEntity);
            if (ObjectUtil.isNotNull(cureConsultFeeResponse)) {
                consultFeeResponseList.add(cureConsultFeeResponse);
            }
        }
        return consultFeeResponseList;
    }

    @Override
    public List<CureConsultFeeResponse> queryVideoConsultFeeConfigByUcDoctorIdFindOne(CureChargeFeeRequest cureChargeFeeRequest) {
        // 明确是查询视频咨询
        cureChargeFeeRequest.setServiceType(ConsultFeeConfigServiceTypeEnum.VIDEO_CONSULTATION.getValue());
        // 1.先查询医患设置的费用项目，目前一对医患只能有一种收费规则
        List<CureConsultFeeResponse> cureConsultFeeResponseList = queryVideoConsultFeeConfigByUcDoctorId(cureChargeFeeRequest);
        Map<Long, CureConsultFeeResponse> ucPatientIdFeeConfigMap = cureConsultFeeResponseList.stream().collect(Collectors.toMap(CureConsultFeeResponse::getUcPatientId, dto -> dto, (v1, v2) -> v1));
        // 2.如果医患没有单独配置过，取医生全局的配置
        ConsultFeeConfigEntity doctorDefaultConfigEntity = null;
        List<ConsultFeeConfigEntity> consultFeeConfigEntityList = consultFeeConfigService.listByUcIdAndStatus(cureChargeFeeRequest.getUcDoctorId(), 0L, ConsultFeeConfigStatusEnum.ENABLED.getCode(), cureChargeFeeRequest.getServiceType());
        log.info("取医生全局的视频咨询配置，consultFeeConfigEntityList:{}", consultFeeConfigEntityList);
        if (CollectionUtil.isNotEmpty(consultFeeConfigEntityList)) {
            consultFeeConfigEntityList.sort(Comparator.comparing(ConsultFeeConfigEntity::getCharge));
            doctorDefaultConfigEntity = consultFeeConfigEntityList.get(0);
        }
        // 3.组装结果
        List<CureConsultFeeResponse> consultFeeResponseList = Lists.newArrayList();
        Set<Long> ucPatientIds = CollectionUtil.defaultIfEmpty(cureChargeFeeRequest.getUcPatientIds(), Sets.newHashSet());
        if (ObjectUtil.isNotNull(cureChargeFeeRequest.getUcPatientId())) {
            ucPatientIds.add(cureChargeFeeRequest.getUcPatientId());
        }
        for (Long ucPatientId : ucPatientIds) {
            CureConsultFeeResponse cureConsultFeeResponse = buildVideoPatientFeeConfigFindOneByDoctorId(ucPatientId, cureChargeFeeRequest.getUcDoctorId(), ucPatientIdFeeConfigMap, doctorDefaultConfigEntity);
            if (ObjectUtil.isNotNull(cureConsultFeeResponse)) {
                consultFeeResponseList.add(cureConsultFeeResponse);
            }
        }
        return consultFeeResponseList;
    }

    private CureConsultFeeResponse buildVideoPatientFeeConfigFindOneByDoctorId(Long ucPatientId, Long ucDoctorId, Map<Long, CureConsultFeeResponse> ucPatientIdFeeConfigMap, ConsultFeeConfigEntity doctorDefaultConfigEntity) {
        // 1.优先取医患单独配置
        if (ucPatientIdFeeConfigMap.containsKey(ucPatientId)) {
            return ucPatientIdFeeConfigMap.get(ucPatientId);
        }
        // 2.其次取医生全局配置
        if (ObjectUtil.isNotNull(doctorDefaultConfigEntity)) {
            CureConsultFeeResponse cureConsultFeeResponse = new CureConsultFeeResponse();
            BeanUtil.copyProperties(doctorDefaultConfigEntity, cureConsultFeeResponse);
            cureConsultFeeResponse.setConsultFeeConfigId(doctorDefaultConfigEntity.getId());
            cureConsultFeeResponse.setUcDoctorId(ucDoctorId);
            cureConsultFeeResponse.setUcPatientId(ucPatientId);
            return cureConsultFeeResponse;
        }
        // 3.都没有配置，返回null（视频咨询没有全局兜底配置）
        return null;
    }

    private List<CureConsultFeeResponse> queryVideoConsultFeeConfigByUcDoctorId(CureChargeFeeRequest cureChargeFeeRequest) {
        log.info("根据医生查询医患视频咨询费列表：{}", JSONUtil.toJsonStr(cureChargeFeeRequest));
        // 校验医生账户中心ID是否为空
        Assert.notNull(cureChargeFeeRequest.getUcDoctorId(), () -> new BusinessException("医生账户中心Id不能为空"));
        // 调用服务层方法获取符合条件的咨询费配置实体列表
        List<ConsultFeeConfigEntity> consultFeeConfigEntityList;
        // 如果没有传递查询视频类型，设置为视频咨询。
        cureChargeFeeRequest.setServiceType(ConsultFeeConfigServiceTypeEnum.VIDEO_CONSULTATION.getValue());

        // 如果传递了状态，根据状态查询，否则查询已启用的
        if (ObjectUtil.isNull(cureChargeFeeRequest.getConfigStatus())) {
            cureChargeFeeRequest.setConfigStatus(ConsultFeeConfigStatusEnum.ENABLED.getCode());
        }

        if (CollectionUtil.isEmpty(cureChargeFeeRequest.getUcPatientIds())) {
            cureChargeFeeRequest.setUcPatientId(cureChargeFeeRequest.getUcPatientId() == null ? 0L : cureChargeFeeRequest.getUcPatientId());
            consultFeeConfigEntityList = consultFeeConfigService.listByUcIdAndStatus(cureChargeFeeRequest.getUcDoctorId(), cureChargeFeeRequest.getUcPatientId(), cureChargeFeeRequest.getConfigStatus(), cureChargeFeeRequest.getServiceType());
        } else {
            if (cureChargeFeeRequest.getUcPatientId() != null) {
                cureChargeFeeRequest.getUcPatientIds().add(cureChargeFeeRequest.getUcPatientId());
            }
            consultFeeConfigEntityList = consultFeeConfigService.listByUcIdAndStatus(cureChargeFeeRequest.getUcDoctorId(), cureChargeFeeRequest.getUcPatientIds(), cureChargeFeeRequest.getConfigStatus(), cureChargeFeeRequest.getServiceType());
        }
        // 如果没有找到匹配的数据，则返回空列表
        return buildCureConsultFeeResponses(consultFeeConfigEntityList);
    }


    /**
     * 根据医生查询医患图文咨询费列表(返回所有满足条件的规则)
     *
     * @param cureChargeFeeRequest
     * @author liuqiuyi
     * @date 2025/10/31 15:52
     */
    @Override
    public List<CureConsultFeeResponse> queryConsultFeeConfigByUcIdFindAll(CureChargeFeeRequest cureChargeFeeRequest) {
        // 1.先查询医患设置的费用项目，目前一对医患只能有一种收费规则
        List<CureConsultFeeResponse> cureConsultFeeResponseList = queryConsultFeeConfigByUcDoctorId(cureChargeFeeRequest);
        Map<Long, CureConsultFeeResponse> ucPatientIdFeeConfigMap = cureConsultFeeResponseList.stream().collect(Collectors.toMap(CureConsultFeeResponse::getUcPatientId, dto -> dto, (v1, v2) -> v1));
        // 2.如果医患没有单独配置过，取医生全局的配置
        List<ConsultFeeConfigEntity> doctorDefaultConfigEntityList = consultFeeConfigService.listByUcIdAndStatus(cureChargeFeeRequest.getUcDoctorId(), 0L, ConsultFeeConfigStatusEnum.ENABLED.getCode(), cureChargeFeeRequest.getServiceType());
        // 3.如果都没有配置过，取系统全局配置
        ConsultFeeConfigEntity globalDefaultConfigEntity = consultFeeConfigService.getGlobalDefault();
        // 4.组装结果
        Set<Long> ucPatientIds = CollectionUtil.defaultIfEmpty(cureChargeFeeRequest.getUcPatientIds(), Sets.newHashSet());
        if (ObjectUtil.isNotNull(cureChargeFeeRequest.getUcPatientId())) {
            ucPatientIds.add(cureChargeFeeRequest.getUcPatientId());
        }
        return buildPatientFeeConfigFindAllByDoctorId(ucPatientIds, cureChargeFeeRequest.getUcDoctorId(), ucPatientIdFeeConfigMap, doctorDefaultConfigEntityList, globalDefaultConfigEntity);
    }

    /**
     * 根据医生id和患者id查询医生图文咨询费(仅返回指定医患的配置,不返回其余全局配置)
     *
     * @param cureChargeFeeRequest
     * @author liuqiuyi
     * @date 2025/11/8 16:37
     */
    @Override
    public CureConsultFeeResponse queryConsultFeeConfigByUcIdFindOne(CureChargeFeeRequest cureChargeFeeRequest) {
        List<CureConsultFeeResponse> cureConsultFeeResponses = queryConsultFeeConfigByUcDoctorId(cureChargeFeeRequest);
        if (CollectionUtil.isEmpty(cureConsultFeeResponses)) {
            return null;
        }
        // 转换单位
        CureConsultFeeResponse cureConsultFeeResponse = cureConsultFeeResponses.get(0);
        cureConsultFeeResponse.setCharge(cureConsultFeeResponse.getCharge() / 100);
        cureConsultFeeResponse.setDuration(cureConsultFeeResponse.getDuration() / 60);
        return cureConsultFeeResponse;
    }

    private List<CureConsultFeeResponse> buildPatientFeeConfigFindAllByDoctorId(Set<Long> ucPatientIds, Long ucDoctorId,
                                                                                Map<Long, CureConsultFeeResponse> ucPatientIdFeeConfigMap,
                                                                                List<ConsultFeeConfigEntity> doctorDefaultConfigEntityList,
                                                                                ConsultFeeConfigEntity globalDefaultConfigEntity) {
        List<CureConsultFeeResponse> consultFeeResponseList = Lists.newArrayListWithCapacity(ucPatientIds.size());
        for (Long ucPatientId : ucPatientIds) {
            CureConsultFeeResponse cureConsultFeeResponse = ucPatientIdFeeConfigMap.get(ucPatientId);
            if (ObjectUtil.isNotNull(cureConsultFeeResponse)) {
                consultFeeResponseList.add(cureConsultFeeResponse);
                continue;
            }
            if (CollectionUtil.isNotEmpty(doctorDefaultConfigEntityList)) {
                doctorDefaultConfigEntityList.sort(Comparator.comparing(ConsultFeeConfigEntity::getCharge));
                for (ConsultFeeConfigEntity doctorDefaultConfigEntity : doctorDefaultConfigEntityList) {
                    cureConsultFeeResponse = BeanUtil.copyProperties(doctorDefaultConfigEntity, CureConsultFeeResponse.class);
                    cureConsultFeeResponse.setConsultFeeConfigId(doctorDefaultConfigEntity.getId());
                    cureConsultFeeResponse.setUcPatientId(ucPatientId);
                    consultFeeResponseList.add(cureConsultFeeResponse);
                }
                continue;
            }
            cureConsultFeeResponse = BeanUtil.copyProperties(globalDefaultConfigEntity, CureConsultFeeResponse.class);
            cureConsultFeeResponse.setConsultFeeConfigId(globalDefaultConfigEntity.getId());
            cureConsultFeeResponse.setUcDoctorId(ucDoctorId);
            cureConsultFeeResponse.setUcPatientId(ucPatientId);
            consultFeeResponseList.add(cureConsultFeeResponse);
        }
        return consultFeeResponseList;
    }

    private CureConsultFeeResponse buildPatientFeeConfigFindOneByDoctorId(Long ucPatientId, Long ucDoctorId,
                                                                          Map<Long, CureConsultFeeResponse> ucPatientIdFeeConfigMap,
                                                                          ConsultFeeConfigEntity doctorDefaultConfigEntity,
                                                                          ConsultFeeConfigEntity globalDefaultConfigEntity) {
        CureConsultFeeResponse cureConsultFeeResponse = ucPatientIdFeeConfigMap.get(ucPatientId);
        if (ObjectUtil.isNotNull(cureConsultFeeResponse)) {
            return cureConsultFeeResponse;
        }
        if (ObjectUtil.isNotNull(doctorDefaultConfigEntity)) {
            cureConsultFeeResponse = BeanUtil.copyProperties(doctorDefaultConfigEntity, CureConsultFeeResponse.class);
            cureConsultFeeResponse.setConsultFeeConfigId(doctorDefaultConfigEntity.getId());
            cureConsultFeeResponse.setUcPatientId(ucPatientId);
            return cureConsultFeeResponse;
        }
        cureConsultFeeResponse = BeanUtil.copyProperties(globalDefaultConfigEntity, CureConsultFeeResponse.class);
        cureConsultFeeResponse.setConsultFeeConfigId(globalDefaultConfigEntity.getId());
        cureConsultFeeResponse.setUcDoctorId(ucDoctorId);
        cureConsultFeeResponse.setUcPatientId(ucPatientId);
        return cureConsultFeeResponse;
    }

    private CureConsultFeeResponse buildPhonePatientFeeConfigFindOneByDoctorId(Long ucPatientId, Long ucDoctorId,
                                                                          Map<Long, CureConsultFeeResponse> ucPatientIdFeeConfigMap,
                                                                          ConsultFeeConfigEntity doctorDefaultConfigEntity) {
        CureConsultFeeResponse cureConsultFeeResponse = ucPatientIdFeeConfigMap.get(ucPatientId);
        if (ObjectUtil.isNotNull(cureConsultFeeResponse)) {
            return cureConsultFeeResponse;
        }
        if (ObjectUtil.isNotNull(doctorDefaultConfigEntity)) {
            cureConsultFeeResponse = BeanUtil.copyProperties(doctorDefaultConfigEntity, CureConsultFeeResponse.class);
            cureConsultFeeResponse.setConsultFeeConfigId(doctorDefaultConfigEntity.getId());
            cureConsultFeeResponse.setUcPatientId(ucPatientId);
            return cureConsultFeeResponse;
        }
        return null;
    }

    /**
     * 根据患者查询医患图文咨询费列表(每对医患按规则返回一条)
     *
     * @param cureChargeFeeRequest
     * @author liuqiuyi
     * @date 2025/10/31 10:19
     */
    @Override
    public List<CureConsultFeeResponse> queryConsultFeeConfigByUcPatientIdFindOne(CureChargeFeeRequest cureChargeFeeRequest) {
        // 1.先查询医患设置的费用项目，目前一对医患只能有一种收费规则
        List<CureConsultFeeResponse> cureConsultFeeResponseList = queryConsultFeeConfigByUcPatientId(cureChargeFeeRequest);
        Map<Long, CureConsultFeeResponse> ucDoctorIdFeeConfigMap = cureConsultFeeResponseList.stream().collect(Collectors.toMap(CureConsultFeeResponse::getUcDoctorId, dto -> dto, (v1, v2) -> v1));
        // 2.如果医患没有单独配置过，取医生全局的配置
        Set<Long> ucDoctorIds = CollectionUtil.defaultIfEmpty(cureChargeFeeRequest.getUcDoctorIds(), Sets.newHashSet());
        if (ObjectUtil.isNotNull(cureChargeFeeRequest.getUcDoctorId())) {
            ucDoctorIds.add(cureChargeFeeRequest.getUcDoctorId());
        }
        Map<Long, List<ConsultFeeConfigEntity>> ucDoctorIdFeeConfigListMap = consultFeeConfigService.listByUcIdAndStatus(ucDoctorIds, 0L, ConsultFeeConfigStatusEnum.ENABLED.getCode(), cureChargeFeeRequest.getServiceType()).stream().collect(Collectors.groupingBy(ConsultFeeConfigEntity::getUcDoctorId));
        Map<Long, ConsultFeeConfigEntity> ucDoctorIdDefaultConfigEntityMap = Maps.newHashMapWithExpectedSize(ucDoctorIdFeeConfigListMap.size());
        ucDoctorIdFeeConfigListMap.forEach((key, ucDoctorIdFeeConfigList) -> {
            if (CollectionUtil.isNotEmpty(ucDoctorIdFeeConfigList)) {
                ucDoctorIdFeeConfigList.sort(Comparator.comparing(ConsultFeeConfigEntity::getCharge));
                ConsultFeeConfigEntity doctorDefaultConfigEntity = ucDoctorIdFeeConfigList.get(0);
                ucDoctorIdDefaultConfigEntityMap.put(key, doctorDefaultConfigEntity);
            }
        });
        // 3.如果都没有配置过，取系统全局配置
        ConsultFeeConfigEntity globalDefaultConfigEntity = consultFeeConfigService.getGlobalDefault();
        // 4.组装结果
        List<CureConsultFeeResponse> consultFeeResponseList = Lists.newArrayList();
        for (Long ucDoctorId : ucDoctorIds) {
            CureConsultFeeResponse cureConsultFeeResponse = buildPatientFeeConfigByPatientId(cureChargeFeeRequest.getUcPatientId(), ucDoctorId, ucDoctorIdFeeConfigMap, ucDoctorIdDefaultConfigEntityMap, globalDefaultConfigEntity);
            consultFeeResponseList.add(cureConsultFeeResponse);
        }
        return consultFeeResponseList;
    }

    private CureConsultFeeResponse buildPatientFeeConfigByPatientId(Long ucPatientId, Long ucDoctorId,
                                                                    Map<Long, CureConsultFeeResponse> ucDoctorIdFeeConfigMap,
                                                                    Map<Long, ConsultFeeConfigEntity> ucDoctorIdDefaultConfigEntityMap,
                                                                    ConsultFeeConfigEntity globalDefaultConfigEntity) {
        CureConsultFeeResponse cureConsultFeeResponse = ucDoctorIdFeeConfigMap.get(ucDoctorId);
        if (ObjectUtil.isNotNull(cureConsultFeeResponse)) {
            return cureConsultFeeResponse;
        }
        if (ucDoctorIdDefaultConfigEntityMap.containsKey(ucDoctorId)) {
            ConsultFeeConfigEntity consultFeeConfigEntity = ucDoctorIdDefaultConfigEntityMap.get(ucDoctorId);
            cureConsultFeeResponse = BeanUtil.copyProperties(consultFeeConfigEntity, CureConsultFeeResponse.class);
            cureConsultFeeResponse.setConsultFeeConfigId(consultFeeConfigEntity.getId());
            cureConsultFeeResponse.setUcPatientId(ucPatientId);
            return cureConsultFeeResponse;
        }
        cureConsultFeeResponse = BeanUtil.copyProperties(globalDefaultConfigEntity, CureConsultFeeResponse.class);
        cureConsultFeeResponse.setConsultFeeConfigId(globalDefaultConfigEntity.getId());
        cureConsultFeeResponse.setUcDoctorId(ucDoctorId);
        cureConsultFeeResponse.setUcPatientId(ucPatientId);
        return cureConsultFeeResponse;
    }

    /**
     * 初始化医生全局图文咨询费(新医生审核通过后执行该步骤)
     *
     * @param ucDoctorId
     * @author liuqiuyi
     * @date 2025/11/6 12:02
     */
    @Override
    public void initGlobalConsultFee(Long ucDoctorId) {
        log.info("初始化医生全局图文咨询费,参数为:{}", ucDoctorId);
        if (CollectionUtil.isEmpty(initGlobalConsultFeeConfigList)) {
            log.warn("未配置全局图文咨询费初始化配置,不初始化医生默认的图文咨询费");
            return;
        }
        // 根据配置初始化
        for (String consultFeeConfig : initGlobalConsultFeeConfigList) {
            String[] split = consultFeeConfig.split(StrPool.SLASH);
            ConsultFeeConfigSaveDTO consultFeeConfigSaveDTO = ConsultFeeConfigSaveDTO.builder()
                    .operatorId(ucDoctorId)
                    .operatorRole(AccountTypeEnum.DOCTOR.getValue())
                    .ucDoctorId(ucDoctorId)
                    .ucPatientId(0L)
                    .charge(Long.valueOf(split[0]))
                    .times(Long.valueOf(split[1]))
                    .duration(Long.valueOf(split[2]))
                    .configStatus(ConsultFeeConfigStatusEnum.DISABLED.getCode())
                    .build();
            // 设置服务类型为图文咨询
            consultFeeConfigSaveDTO.setServiceType(ConsultFeeConfigServiceTypeEnum.GRAPHIC_CONSULTATION.getValue());
            try {
                saveOrUpdateConsultFee(consultFeeConfigSaveDTO);
            } catch (Exception e) {
                log.warn("当前医生已经存在相同配置的图文咨询费,初始化时忽略,参数为:{}", JSONUtil.toJsonStr(consultFeeConfigSaveDTO), e);
            }
        }
    }


    /**
     *  初始化医生全局电话咨询费(新医生审核通过后执行该步骤)
     *
     * @param ucDoctorId
     */
    @Override
    public void initPhoneGlobalConsultFee(Long ucDoctorId) {
        initPublicGlobalConsultFee(ucDoctorId, ConsultFeeConfigServiceTypeEnum.PHONE_CONSULTATION);
    }

    /**
     *  初始化医生全局视频咨询费(新医生审核通过后执行该步骤)
     *
     * @param ucDoctorId
     */
    @Override
    public void initVideoGlobalConsultFee(Long ucDoctorId) {
        initPublicGlobalConsultFee(ucDoctorId, ConsultFeeConfigServiceTypeEnum.VIDEO_CONSULTATION);
    }

    private void initPublicGlobalConsultFee(Long ucDoctorId, ConsultFeeConfigServiceTypeEnum typeEnum) {
        List<String> initPublicGlobalConsultFeeConfigList = null;
        if (typeEnum.equals(ConsultFeeConfigServiceTypeEnum.PHONE_CONSULTATION)) {
            initPublicGlobalConsultFeeConfigList = initPhoneGlobalConsultFeeConfigList;
        } else if (typeEnum.equals(ConsultFeeConfigServiceTypeEnum.VIDEO_CONSULTATION)) {
            initPublicGlobalConsultFeeConfigList = initVideoGlobalConsultFeeConfigList;
        } else {
            log.info("尚未配置该服务类型的医生全局咨询费。");
            return;
        }

        log.info("初始化医生全局{}费,参数为:{}", typeEnum.getDescription(), ucDoctorId);
        if (CollectionUtil.isEmpty(initPhoneGlobalConsultFeeConfigList)) {
            log.warn("未配置全局{}费初始化配置,不初始化医生默认的{}费", typeEnum.getDescription(), typeEnum.getDescription());
            return;
        }
        // 根据配置初始化
        for (String consultFeeConfig : initPublicGlobalConsultFeeConfigList) {
            String[] split = consultFeeConfig.split(StrPool.SLASH);
            ConsultFeeConfigSaveDTO consultFeeConfigSaveDTO = ConsultFeeConfigSaveDTO.builder()
                    .operatorId(ucDoctorId)
                    .operatorRole(AccountTypeEnum.DOCTOR.getValue())
                    .ucDoctorId(ucDoctorId)
                    .ucPatientId(0L)
                    .charge(Long.valueOf(split[0]))
                    .times(Long.valueOf(split[1]))
                    .duration(Long.valueOf(split[2]))
                    .configStatus(ConsultFeeConfigStatusEnum.DISABLED.getCode())
                    .build();
            // 设置服务类型
            consultFeeConfigSaveDTO.setServiceType(typeEnum.getValue());
            try {
                if (typeEnum.equals(ConsultFeeConfigServiceTypeEnum.PHONE_CONSULTATION)) {
                    saveOrUpdatePhoneConsultFee(consultFeeConfigSaveDTO);
                } else if (typeEnum.equals(ConsultFeeConfigServiceTypeEnum.VIDEO_CONSULTATION)) {
                    saveOrUpdateVideoConsultFee(consultFeeConfigSaveDTO);
                }
            } catch (Exception e) {
                log.warn("当前医生已经存在相同配置的电话咨询费,初始化时忽略,参数为:{}", JSONUtil.toJsonStr(consultFeeConfigSaveDTO), e);
            }
        }
    }

    /**
     *  保存或者更新医患电话咨询费
     *
     * @param consultFeeConfigSaveDTO
     */
    @Override
    public void saveOrUpdatePhoneConsultFee(ConsultFeeConfigSaveDTO consultFeeConfigSaveDTO) {
        // 1.入参校验
        checkPhoneSaveOrUpdateParam(consultFeeConfigSaveDTO);
        // 2.保存或者更新
        Long consultFeeConfigId = consultFeeConfigService.saveOrUpdatePublicFeeConfigAsLock(consultFeeConfigSaveDTO);
        // 3.保存操作日志
        logService.sendSaveOrUpdateConsultFeeConfigLog(consultFeeConfigSaveDTO, consultFeeConfigId);
    }

    /**
     *  保存或者更新医患视频咨询费
     *
     * @param consultFeeConfigSaveDTO
     */
    @Override
    public void saveOrUpdateVideoConsultFee(ConsultFeeConfigSaveDTO consultFeeConfigSaveDTO) {
        // 1.入参校验
        checkVideoSaveOrUpdateParam(consultFeeConfigSaveDTO);
        // 2.保存或者更新
        Long consultFeeConfigId = consultFeeConfigService.saveOrUpdatePublicFeeConfigAsLock(consultFeeConfigSaveDTO);
        // 3.保存操作日志
        logService.sendSaveOrUpdateConsultFeeConfigLog(consultFeeConfigSaveDTO, consultFeeConfigId);
    }


    @Override
    public List<CureConsultFeeResponse> queryConsultFeeConfigByConsultTypeFindOne(CureChargeFeeRequest cureChargeFeeRequest) {
        Integer serviceType = cureChargeFeeRequest.getServiceType();
        if (ObjectUtil.isNull(serviceType)) {
            throw new BusinessException("服务类型不能为空");
        }
        if (ObjectUtil.equals(serviceType, ConsultTypeEnum.IMAGE_TEXT.getValue())) {
            return queryConsultFeeConfigByUcPatientIdFindOne(cureChargeFeeRequest);
        } else if (ObjectUtil.equals(serviceType, ConsultTypeEnum.PHONE_CONSULT.getValue())) {
            return queryPhoneConsultFeeConfigByUcDoctorIdFindOne(cureChargeFeeRequest);
        } else if (ObjectUtil.equals(serviceType, ConsultTypeEnum.AUDIO_VIDEO.getValue())) {
            return queryVideoConsultFeeConfigByUcDoctorIdFindOne(cureChargeFeeRequest);
        }
        return Collections.emptyList();
    }





    /**
     *  电话咨询参数检验
     *
     * @param consultFeeConfigSaveDTO
     */
    private void checkPhoneSaveOrUpdateParam(ConsultFeeConfigSaveDTO consultFeeConfigSaveDTO) {
        checkPhoneAndVideoBaseParam(consultFeeConfigSaveDTO);
        // 设置为电话咨询
        consultFeeConfigSaveDTO.setServiceType(ConsultFeeConfigServiceTypeEnum.PHONE_CONSULTATION.getValue());
        // 判断电话问诊时长和电话咨询费数值是否合理
        List<Long> config = phoneConsultFeeConfigRange.stream().map(Long::valueOf).collect(Collectors.toList());
        Assert.isTrue(consultFeeConfigSaveDTO.getDuration() >= config.get(0) && consultFeeConfigSaveDTO.getDuration() <= config.get(1) , () -> new BusinessException("电话咨询时长要在" + config.get(0) + "-" + config.get(1) + "分钟之间"));
        Assert.isTrue( consultFeeConfigSaveDTO.getCharge() >= config.get(2) && consultFeeConfigSaveDTO.getCharge() <= config.get(3) , () -> new BusinessException("电话咨询费要在" + (config.get(2) / 100) + "-" + (config.get(3) / 100) + "元之间"));
        if (!ObjectUtil.equal(consultFeeConfigSaveDTO.getUcPatientId(), 0L)) {
            // 先根据医患id查询一遍，如果有则认为是更新操作（因为有些页面拿到的配置id可能不是当前医患的）
            List<ConsultFeeConfigEntity> consultFeeConfigEntityList = consultFeeConfigService.listByUcIdAndStatus(consultFeeConfigSaveDTO.getUcDoctorId(), consultFeeConfigSaveDTO.getUcPatientId(), null, ConsultFeeConfigServiceTypeEnum.PHONE_CONSULTATION.getValue());
            if (CollectionUtil.isNotEmpty(consultFeeConfigEntityList)) {
                consultFeeConfigSaveDTO.setConsultFeeConfigId(consultFeeConfigEntityList.get(0).getId());
            }
        }
    }

    /**
     *  视频咨询参数检验
     *
     * @param consultFeeConfigSaveDTO
     */
    private void checkVideoSaveOrUpdateParam(ConsultFeeConfigSaveDTO consultFeeConfigSaveDTO) {
        checkPhoneAndVideoBaseParam(consultFeeConfigSaveDTO);
        // 设置服务类型为视频咨询
        consultFeeConfigSaveDTO.setServiceType(ConsultFeeConfigServiceTypeEnum.VIDEO_CONSULTATION.getValue());
        List<Long> config = videoConsultFeeConfigRange.stream().map(Long::valueOf).collect(Collectors.toList());
        // 判断视频问诊时长和电话咨询费数值是否合理
        Assert.isTrue(consultFeeConfigSaveDTO.getDuration() >= config.get(0) && consultFeeConfigSaveDTO.getDuration() <= config.get(1) , () -> new BusinessException("视频咨询时长要在" + config.get(0) + "-" + config.get(1) + "分钟之间"));
        Assert.isTrue( consultFeeConfigSaveDTO.getCharge() >= config.get(2) && consultFeeConfigSaveDTO.getCharge() <= config.get(3) , () -> new BusinessException("视频咨询费要在" + (config.get(2) / 100) + "-" + (config.get(3) / 100) + "元之间"));
        if (!ObjectUtil.equal(consultFeeConfigSaveDTO.getUcPatientId(), 0L)) {
            // 先根据医患id查询一遍，如果有则认为是更新操作（因为有些页面拿到的配置id可能不是当前医患的）
            List<ConsultFeeConfigEntity> consultFeeConfigEntityList = consultFeeConfigService.listByUcIdAndStatus(consultFeeConfigSaveDTO.getUcDoctorId(), consultFeeConfigSaveDTO.getUcPatientId(), null, ConsultFeeConfigServiceTypeEnum.VIDEO_CONSULTATION.getValue());
            if (CollectionUtil.isNotEmpty(consultFeeConfigEntityList)) {
                consultFeeConfigSaveDTO.setConsultFeeConfigId(consultFeeConfigEntityList.get(0).getId());
            }
        }
    }

    private void checkPhoneAndVideoBaseParam(ConsultFeeConfigSaveDTO consultFeeConfigSaveDTO) {
        // 如果是更新操作，校验数据是否存在
        if (consultFeeConfigSaveDTO.getConsultFeeConfigId() != null) {
            ConsultFeeConfigEntity consultFeeConfigEntity = consultFeeConfigService.getById(consultFeeConfigSaveDTO.getConsultFeeConfigId());
            Assert.notNull(consultFeeConfigEntity, () -> new BusinessException("要更新的数据不存在"));
            Assert.isTrue(ObjectUtil.equal(consultFeeConfigSaveDTO.getUcDoctorId(), consultFeeConfigEntity.getUcDoctorId()), () -> new BusinessException("无权操作，不处理"));
            consultFeeConfigSaveDTO.setUcPatientId(consultFeeConfigEntity.getUcPatientId());
            consultFeeConfigSaveDTO.setUcDoctorId(consultFeeConfigEntity.getUcDoctorId());
            consultFeeConfigSaveDTO.setConfigStatus(consultFeeConfigEntity.getConfigStatus());
        } else {
            Assert.notNull(consultFeeConfigSaveDTO.getUcDoctorId(), () -> new BusinessException("医生账户中心Id不能为空"));
            Assert.notNull(consultFeeConfigSaveDTO.getUcPatientId(), () -> new BusinessException("患者账户中心Id不能为空"));
        }
        // 前端传递的是元，要转换成分
        consultFeeConfigSaveDTO.setCharge(consultFeeConfigSaveDTO.getCharge() * 100);
        // 电话咨询和视频咨询的咨询次数为-1，表示无限
        consultFeeConfigSaveDTO.setTimes(-1L);
    }

}
