package com.drstrong.health.im.manager;

import com.drstrong.health.im.domain.dto.MessageOperationDTO;

public interface MessageOperationManager {

    void commonMessageOperate(MessageOperationDTO dto);

    void doHandleSaveOrUpdateMessageOperation(MessageOperationDTO dto);

    void doHandleMessageOperationStats(MessageOperationDTO dto);
}
