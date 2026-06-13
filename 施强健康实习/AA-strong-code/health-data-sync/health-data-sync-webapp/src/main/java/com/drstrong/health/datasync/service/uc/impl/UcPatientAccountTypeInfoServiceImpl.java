package com.drstrong.health.datasync.service.uc.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.datasync.config.DsName;
import com.drstrong.health.datasync.dao.mybatis.ehp.UcPatientAccountTypeInfoDoMapper;
import com.drstrong.health.datasync.model.ehp.entity.UcPatientAccountTypeInfoDO;
import com.drstrong.health.datasync.service.uc.UcPatientAccountTypeInfoService;
import com.drstrong.health.datasync.utils.RedisKeyUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.klock.annotation.Dlock;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;

import java.util.Objects;

/**
 * @author liuqiuyi
 * @date 2023/1/18 16:07
 */
@Slf4j
@Service
@DS(DsName.EHP)
public class UcPatientAccountTypeInfoServiceImpl extends ServiceImpl<UcPatientAccountTypeInfoDoMapper, UcPatientAccountTypeInfoDO> implements UcPatientAccountTypeInfoService {
    @Autowired
    DataSourceTransactionManager dataSourceTransactionManager;

    @Autowired
    TransactionDefinition transactionDefinition;

    @Override
    @Dlock(prefix = RedisKeyUtils.UC_USER_UNION_ID, name = "#lockKey", waitTime = 2, leaseTime = 3)
    public void saveOrUpdate(UcPatientAccountTypeInfoDO saveOrUpdateParam, String lockKey) {
        if (Objects.isNull(saveOrUpdateParam)) {
            return;
        }
        TransactionStatus transactionStatus = dataSourceTransactionManager.getTransaction(transactionDefinition);
        try {
            // 查询新表中是否存在
            LambdaQueryWrapper<UcPatientAccountTypeInfoDO> queryWrapper = new LambdaQueryWrapper<UcPatientAccountTypeInfoDO>()
                    .eq(UcPatientAccountTypeInfoDO::getUcUserId, saveOrUpdateParam.getUcUserId())
                    .eq(UcPatientAccountTypeInfoDO::getPlatformId, saveOrUpdateParam.getPlatformId())
                    .eq(UcPatientAccountTypeInfoDO::getAccountType, 0);
            UcPatientAccountTypeInfoDO patientAccountTypeInfoDO = baseMapper.selectOne(queryWrapper);
            if (Objects.isNull(patientAccountTypeInfoDO)) {
                baseMapper.insert(saveOrUpdateParam);
            } else {
                saveOrUpdateParam.setId(patientAccountTypeInfoDO.getId());
                baseMapper.updateById(saveOrUpdateParam);
            }
        } catch (Exception e) {
            dataSourceTransactionManager.rollback(transactionStatus);
            log.error("保存或更新uc_patient_account_type_info数据失败,手动回滚事务!参数为:{},异常信息为:", JSONUtil.toJsonStr(saveOrUpdateParam), e);
            return;
        }
        dataSourceTransactionManager.commit(transactionStatus);
    }
}
