package com.drstrong.health.im.service;

import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.im.domain.dto.MultMsgSaveDTO;
import com.drstrong.health.im.domain.vo.ChatRecordVO;

import java.util.List;

public interface IImMultMsgService {

    CommonResponse<String> saveAndSend(MultMsgSaveDTO multMsgSaveDTO);

    CommonResponse<List<ChatRecordVO>> get(String multMsgId);
}
