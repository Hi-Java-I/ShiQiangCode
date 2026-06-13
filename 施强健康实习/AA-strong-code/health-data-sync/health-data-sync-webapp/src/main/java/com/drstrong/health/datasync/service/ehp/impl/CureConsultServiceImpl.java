package com.drstrong.health.datasync.service.ehp.impl;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.ConsultFeeConfigServiceTypeEnum;
import com.drstrong.health.datasync.dao.mybatis.ehp.CureConsultMapper;
import com.drstrong.health.datasync.model.ehp.entity.ConsultFeeConfigEntity;
import com.drstrong.health.datasync.model.ehp.entity.CureConsult;
import com.drstrong.health.datasync.model.ehp.entity.DrMessageConsultChargeEntity;
import com.drstrong.health.datasync.service.ehp.CureConsultService;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

/**
 * <p>
 * 问诊 服务实现类
 * </p>
 *
 * @author mybatis plus generator
 * @since 2022-11-09
 */
@Slf4j
@Service
public class CureConsultServiceImpl extends ServiceImpl<CureConsultMapper, CureConsult> implements CureConsultService {
    private final static Integer PAGE_SIZE = 1000;
    private final static List<Integer> DEFAULT_FEE_CONFIG_LIST = Lists.newArrayList(3900, 6900, 14900);
    // 电话问诊默认价格为 300元/15分钟 和 600元/30分钟
    private final static List<String> DEFAULT_PHONE_FEE_CONFIG_LIST = Lists.newArrayList("30000 15", "60000 30");

    @Override
    public void insetConsultFeeConfig(DrMessageConsultChargeEntity drMessageConsultChargeEntity) {
        checkAndBuildUcId(drMessageConsultChargeEntity);
        // 保存数据
        ConsultFeeConfigEntity consultFeeConfigEntity = ConsultFeeConfigEntity.builder()
                .ucDoctorId(drMessageConsultChargeEntity.getUcDoctorId())
                .ucPatientId(drMessageConsultChargeEntity.getUcPatientId())
                .charge(drMessageConsultChargeEntity.getCharge())
                .times(-1L)
                .duration(1440L)
                .configStatus(1)
                .version(0)
                .delFlag(0)
                .createdBy(drMessageConsultChargeEntity.getUcDoctorId())
                .createdAt(DateUtil.toLocalDateTime(drMessageConsultChargeEntity.getCreatedAt()))
                .changedBy(drMessageConsultChargeEntity.getUcDoctorId())
                .changedAt(DateUtil.toLocalDateTime(drMessageConsultChargeEntity.getChangedAt()))
                .build();
        // 设置服务类型为图文咨询
        consultFeeConfigEntity.setServiceType(ConsultFeeConfigServiceTypeEnum.GRAPHIC_CONSULTATION.getValue());
        getBaseMapper().batchInsertConsultFeeConfig(Lists.newArrayList(consultFeeConfigEntity));
    }

    private void checkAndBuildUcId(DrMessageConsultChargeEntity drMessageConsultChargeEntity) {
        // 如果医生ucId为0,查询一下
        if (ObjectUtil.equal(0L, drMessageConsultChargeEntity.getUcDoctorId())) {
            List<DrMessageConsultChargeEntity> drMessageConsultChargeEntityList = getBaseMapper().queryUcIdByDoctorIds(Sets.newHashSet(drMessageConsultChargeEntity.getDoctorId()));
            if (CollectionUtil.isEmpty(drMessageConsultChargeEntityList)) {
                log.error("根据doctorId查不到ucId,不处理,参数为:{}", JSONUtil.toJsonStr(drMessageConsultChargeEntity));
                return;
            }
            drMessageConsultChargeEntity.setUcDoctorId(drMessageConsultChargeEntityList.get(0).getUcDoctorId());
        }
        // 如果患者 ucId 为0,但是患者 id 不为 0,查询一下
        if (ObjectUtil.notEqual(0L, drMessageConsultChargeEntity.getPatientId()) && ObjectUtil.equal(0L, drMessageConsultChargeEntity.getUcPatientId())) {
            List<DrMessageConsultChargeEntity> drMessageConsultChargeEntityList = getBaseMapper().queryUcIdByPatientIds(Sets.newHashSet(drMessageConsultChargeEntity.getPatientId()));
            if (CollectionUtil.isEmpty(drMessageConsultChargeEntityList)) {
                log.error("根据patientId查不到ucId,不处理,参数为:{}", JSONUtil.toJsonStr(drMessageConsultChargeEntity));
                return;
            }
            drMessageConsultChargeEntity.setUcPatientId(drMessageConsultChargeEntityList.get(0).getUcPatientId());
        }
    }

    @Override
    public void updateConsultFeeConfig(DrMessageConsultChargeEntity drMessageConsultChargeEntity) {
        checkAndBuildUcId(drMessageConsultChargeEntity);
        // 只处理服务类型为图文问诊
        int i = getBaseMapper().updateByUcDoctorIdAndUcPatientId(drMessageConsultChargeEntity.getUcDoctorId(), drMessageConsultChargeEntity.getUcPatientId(), drMessageConsultChargeEntity.getCharge());
        if (i <= 0) {
            log.error("根据ucDoctorId和ucPatientId更新数据失败,参数为:{}", JSONUtil.toJsonStr(drMessageConsultChargeEntity));
        }
    }

    @Override
    public void deleteConsultFeeConfig(DrMessageConsultChargeEntity drMessageConsultChargeEntity) {
        checkAndBuildUcId(drMessageConsultChargeEntity);
        // 只处理服务类型为图文问诊
        int i = getBaseMapper().deleteByUcDoctorIdAndUcPatientId(drMessageConsultChargeEntity.getUcDoctorId(), drMessageConsultChargeEntity.getUcPatientId());
        if (i <= 0) {
            log.error("根据ucDoctorId和ucPatientId更新数据失败,参数为:{}", JSONUtil.toJsonStr(drMessageConsultChargeEntity));
        }
    }


    /**
     * 初始化医生默认的全局诊费,开关关闭
     *
     * @param doctorIds
     * @author liuqiuyi
     * @date 2025/11/6 11:00
     */
    @Override
    public void initGloabFeeConfig(Set<Long> doctorIds) {
        log.info("初始化医生默认的全局诊费,开关关闭,参数为:{}", doctorIds);
        // 查询医生 ucId
        List<Long> dbUcDoctorIdList = getBaseMapper().queryUcDoctorIdByIds(doctorIds);
        if (CollectionUtil.isEmpty(dbUcDoctorIdList)) {
            log.warn("未查询到任何医生信息,不处理");
            return;
        }
        // 分批处理数据,每次 1000 条
        List<List<Long>> ucDoctorIdListBatch = Lists.partition(dbUcDoctorIdList, 1000);
        Integer configStatus = 0;
        for (List<Long> ucDoctorIdList : ucDoctorIdListBatch) {
            List<ConsultFeeConfigEntity> consultFeeConfigEntityList = Lists.newArrayListWithCapacity(1000);
            for (Long ucDoctorId : ucDoctorIdList) {
                if (ObjectUtil.equals(ucDoctorId, 7967850L)) {
                    log.info("吴爱勤医生初始化数据,改成初始化数据，同时打开开关");
                    configStatus = 1;
                } else {
                    configStatus = 0;
                }
                // 初始化服务类型为电话咨询的医生
                for (String value : DEFAULT_PHONE_FEE_CONFIG_LIST) {
                    String[] strings = value.split(" ");
                    ConsultFeeConfigEntity consultFeeConfigEntity = ConsultFeeConfigEntity.builder()
                            .ucDoctorId(ucDoctorId)
                            .ucPatientId(0L)
                            .charge(Long.valueOf(strings[0]))
                            .duration(Long.valueOf(strings[1]))
                            .times(-1L)
                            .configStatus(configStatus)
                            .version(0)
                            .delFlag(0)
                            .createdBy(0L)
                            .createdAt(LocalDateTime.now())
                            .changedBy(0L)
                            .changedAt(LocalDateTime.now())
                            .build();
                    // 设置服务类型为电话咨询
                    consultFeeConfigEntity.setServiceType(ConsultFeeConfigServiceTypeEnum.PHONE_CONSULTATION.getValue());
                    consultFeeConfigEntityList.add(consultFeeConfigEntity);
                }
            }
            try {
                getBaseMapper().batchInsertConsultFeeConfig(consultFeeConfigEntityList);
            } catch (Exception e) {
                log.error("批量保存医生默认图文咨询费失败,需要重跑,医生id为:{}", ucDoctorIdList);
            }
        }
    }
}
