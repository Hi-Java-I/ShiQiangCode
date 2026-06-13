package com.drstrong.health.datasync.service.cure;

import cn.hutool.json.JSONUtil;
import com.drstrong.health.datasync.constants.constant.BaseConstant;
import com.drstrong.health.datasync.model.ehp.entity.DrMessageConsultChargeEntity;
import com.drstrong.health.datasync.service.data.CanalDataOperationHandler;
import com.drstrong.health.datasync.service.data.ICanalDataOperation;
import com.drstrong.health.datasync.service.ehp.CureConsultService;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * dr_message_consult_charge 业务处理类
 *
 * @author liuqiuyi
 * @date 2023/2/8 14:19
 */
@Slf4j
@Service
public class DrMessageConsultChargeOperationImpl implements ICanalDataOperation<DrMessageConsultChargeEntity> {
    @Resource
    CureConsultService cureConsultService;

    @Value("${start.insert:false}")
    private Boolean startInsert;

    /**
     * 要关注的表名,这里指要接收哪张表的 binlog
     *
     * @return 表名
     * @author liuqiuyi
     * @date 2022/11/11 14:43
     */
    @Override
    public String operationTableName() {
        return "dr_message_consult_charge";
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
        return BaseConstant.DR_MESSAGE_CONSULT_CHARGE;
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
    public List<DrMessageConsultChargeEntity> conver(List<?> data) {
        return CanalDataOperationHandler.mapper.convertValue(data, new TypeReference<List<DrMessageConsultChargeEntity>>() {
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
    public void doInsert(List<DrMessageConsultChargeEntity> data) {
        if (startInsert) {
            data.forEach(drMessageConsultChargeEntity -> cureConsultService.insetConsultFeeConfig(drMessageConsultChargeEntity));
        } else {
            log.info("当前insert开关未开启,不插入数据,获取到的参数为:{}", JSONUtil.toJsonStr(data));
        }
    }

    /**
     * 执行更新操作
     *
     * @param data 表数据
     * @author liuqiuyi
     * @date 2022/11/11 14:44
     */
    @Override
    public void doUpdate(List<DrMessageConsultChargeEntity> data) {
        data.forEach(drMessageConsultChargeEntity -> cureConsultService.updateConsultFeeConfig(drMessageConsultChargeEntity));
    }

    /**
     * 执行删除操作
     *
     * @param data 表数据
     * @author liuqiuyi
     * @date 2022/11/11 14:44
     */
    @Override
    public void doDelete(List<DrMessageConsultChargeEntity> data) {
        data.forEach(drMessageConsultChargeEntity -> cureConsultService.deleteConsultFeeConfig(drMessageConsultChargeEntity));
    }
}
