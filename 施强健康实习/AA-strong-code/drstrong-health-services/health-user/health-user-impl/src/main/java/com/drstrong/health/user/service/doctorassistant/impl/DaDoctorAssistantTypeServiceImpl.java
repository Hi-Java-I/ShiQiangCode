package com.drstrong.health.user.service.doctorassistant.impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.user.dao.DaDoctorAssistantTypeDao;
import com.drstrong.health.user.entity.DaDoctorAssistantEntity;
import com.drstrong.health.user.entity.DaDoctorAssistantTypeEntity;
import com.drstrong.health.user.service.doctorassistant.IDaDoctorAssistantService;
import com.drstrong.health.user.service.doctorassistant.IDaDoctorAssistantTypeService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Set;


/**
 * <p>
 * 医生助手信息表 服务实现类
 * </p>
 *
 * @author lilinqian@cnstrong.cn
 * @since 2021-12-28
 */
@Service
@Slf4j
public class DaDoctorAssistantTypeServiceImpl extends ServiceImpl<DaDoctorAssistantTypeDao, DaDoctorAssistantTypeEntity> implements IDaDoctorAssistantTypeService {

    @Autowired
    private IDaDoctorAssistantService daDoctorAssistantService;

    @Override
    public boolean saveAssistantType(Long UcUserId,Integer workOrderType) {
        log.info("根据用户中心id查询注册基本信息:{}，保存数据，如果没有就返回，如果有，存id,还有类型:{}",UcUserId,workOrderType);
        DaDoctorAssistantEntity daDoctorAssistantEntity = daDoctorAssistantService.selectByUcUserId(UcUserId);
        if (daDoctorAssistantEntity != null){
            List<DaDoctorAssistantTypeEntity> list = this.baseMapper.selectByUcUserId(daDoctorAssistantEntity.getId());
            if (CollectionUtils.isEmpty(list)){
                log.info("未添加，新增数据{}",daDoctorAssistantEntity);
                DaDoctorAssistantTypeEntity typeEntity = DaDoctorAssistantTypeEntity.builder()
                        .workOrderType(workOrderType)
                        .daDoctorAssistantId(daDoctorAssistantEntity.getId())
                        .createdBy(daDoctorAssistantEntity.getCreatedBy())
                        .changedBy(daDoctorAssistantEntity.getChangedBy()).build();
                this.save(typeEntity);
            }
        }
        return false;
    }

    @Override
    public void saveAssistantType(DaDoctorAssistantEntity user) {
        DaDoctorAssistantTypeEntity typeEntity = DaDoctorAssistantTypeEntity.builder()
                .workOrderType(DaDoctorAssistantTypeEntity.WORK_TYPE_ASS)
                .daDoctorAssistantId(user.getId())
                .createdBy(user.getCreatedBy())
                .changedBy(user.getChangedBy()).build();
        this.save(typeEntity);
    }

    @Override
    public Set<Long> selectDaDoctorAssistantUcId(Integer type) {
        return baseMapper.selectDaDoctorAssistantUcId(type);
    }
}
