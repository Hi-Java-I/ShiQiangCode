package com.drstrong.health.datasync.service.uc.operation;

import com.drstrong.health.common.enums.DelFlagEnum;
import com.drstrong.health.datasync.constants.constant.BaseConstant;
import com.drstrong.health.datasync.dao.mybatis.ehp.UcUserMapper;
import com.drstrong.health.datasync.model.ehp.entity.UcPatientAccountTypeInfoDO;
import com.drstrong.health.datasync.model.ehp.entity.UcUserEntity;
import com.drstrong.health.datasync.service.data.CanalDataOperationHandler;
import com.drstrong.health.datasync.service.data.ICanalDataOperation;
import com.drstrong.health.datasync.service.uc.UcPatientAccountTypeInfoService;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * @author liuqiuyi
 * @date 2023/1/18 15:46
 */
@Slf4j
@Service
public class UcUserOperationImpl implements ICanalDataOperation<UcUserEntity> {
    @Resource
    UcUserMapper ucUserMapper;

    @Resource
    UcPatientAccountTypeInfoService ucPatientAccountTypeInfoService;

    /**
     * 要关注的表名,这里指要接收哪张表的 binlog
     *
     * @return 表名
     * @author liuqiuyi
     * @date 2022/11/11 14:43
     */
    @Override
    public String operationTableName() {
        return "uc_user";
    }

    /**
     * 标识当前的业务场景,用于区分同一张表但不同业务的处理需求
     *
     * @return 表名
     * @author liuqiuyi
     * @date 2022/11/11 14:43
     */
    @Override
    public String businessUniqueType() {
        return BaseConstant.UC_USER_UNION_ID_MOVE;
    }

    /**
     * 数据转换
     *
     * @param data 原始数据
     * @return 转换后的数据
     * @author liuqiuyi
     * @date 2022/11/11 14:44
     */
    @Override
    public List<UcUserEntity> conver(List<?> data) {
        return CanalDataOperationHandler.mapper.convertValue(data, new TypeReference<List<UcUserEntity>>() {
        });
    }

    /**
     * 执行插入操作
     *
     * @param data 表数据
     * @author liuqiuyi
     * @date 2022/11/11 14:44
     */
    @Override
    public void doInsert(List<UcUserEntity> data) {
        data.forEach(ucUserEntity -> {
            Long id = ucUserEntity.getId();
            // 1.根据主键反查一次，获取最新的数据
            ucUserEntity = ucUserMapper.selectById(id);
            if (Objects.isNull(ucUserEntity)) {
                log.error("{}的用户信息未查询到,可能已经被删除，不处理！", id);
                return;
            }
            if (StringUtils.isBlank(ucUserEntity.getUnionId())) {
                log.info("{}用户unionId为空，不处理！", ucUserEntity.getId());
                return;
            }
            // 2.组装数据，保存到新库中
            LocalDateTime now = LocalDateTime.now();
            UcPatientAccountTypeInfoDO saveOrUpdateParam = UcPatientAccountTypeInfoDO.builder()
                    .ucUserId(ucUserEntity.getId())
                    .accountType(0)
                    .platformId(ucUserEntity.getUnionId())
                    .createdAt(now)
                    .changedAt(now)
                    .createdBy(0L)
                    .changedBy(0L)
                    .delFlag(DelFlagEnum.NO.getValue())
                    .build();
            ucPatientAccountTypeInfoService.saveOrUpdate(saveOrUpdateParam, saveOrUpdateParam.getUcUserId() + saveOrUpdateParam.getPlatformId());
        });
    }

    /**
     * 执行更新操作
     *
     * @param data 表数据
     * @author liuqiuyi
     * @date 2022/11/11 14:44
     */
    @Override
    public void doUpdate(List<UcUserEntity> data) {
        doInsert(data);
    }

    /**
     * 执行删除操作
     *
     * @param data 表数据
     * @author liuqiuyi
     * @date 2022/11/11 14:44
     */
    @Override
    public void doDelete(List<UcUserEntity> data) {
        log.info("{} 表的删除操作暂不处理！", operationTableName());
    }
}
