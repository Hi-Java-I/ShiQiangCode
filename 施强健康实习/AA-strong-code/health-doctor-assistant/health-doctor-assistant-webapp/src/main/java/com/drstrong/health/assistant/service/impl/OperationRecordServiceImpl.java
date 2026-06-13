package com.drstrong.health.assistant.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.assistant.dao.OperationRecordDao;
import com.drstrong.health.assistant.entity.OperationRecord;
import com.drstrong.health.assistant.model.request.OperationRecordRequest;
import com.drstrong.health.common.model.Result;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.common.utils.UserUtil;
import com.drstrong.health.user.api.UcUserFacade;
import com.drstrong.health.user.vo.SimpleUcUserVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 待办日程表 服务实现类
 * </p>
 *
 * @author xushaohua
 * @since 2023-05-23
 */
@Service
@Slf4j
public class OperationRecordServiceImpl extends ServiceImpl<OperationRecordDao, OperationRecord> implements IOperationRecordService {

    @Autowired
    private UcUserFacade ucUserFacade;

    @Override
    public void saveOperationRecord(OperationRecordRequest operationRecordRequest) {

        OperationRecord record = BeanMapper.map(operationRecordRequest, OperationRecord.class);
        Long userId = UserUtil.getUserId();
        record.setOperationRole(UserUtil.getRole());
        record.setOperationUserId(userId);
        record.setChangedBy(userId.toString());
        record.setCreatedBy(userId.toString());
        Result<SimpleUcUserVO> response = ucUserFacade.getUcUserInfoById(userId);
        if (response.isSuccess() && response.getData() != null) {
            record.setOperationName(response.getData().getRealName());
        }

        this.save(record);
    }

    @Override
    public List<OperationRecord> getByOperationBusinessIdAndType(Long operationBusinessId, Integer operationType) {
        // 查询  根据时间倒叙排列
        return this.list(Wrappers.<OperationRecord>lambdaQuery()
                .eq(OperationRecord::getOperationType, operationType)
                .eq(OperationRecord::getOperationBusinessId, operationBusinessId)
                .orderByDesc(OperationRecord::getId));
    }

    @Override
    public OperationRecord getLastWorkOrderOperation(Long operationBusinessId) {
        List<OperationRecord> records = getByOperationBusinessIdAndType(operationBusinessId, 1);
        if (CollectionUtil.isEmpty(records)) {
            return null;
        }
        return records.get(0);
    }
}
