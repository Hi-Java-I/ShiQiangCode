package com.drstrong.ai.assistant.convert;

import com.drstrong.ai.assistant.mapper.query.AiSceneQuery;
import com.drstrong.ai.assistant.model.request.AiSceneCloseRequest;
import com.drstrong.ai.assistant.model.request.AiSceneEnableRequest;
import com.drstrong.ai.assistant.model.request.AiSceneListRequest;
import com.drstrong.ai.assistant.model.request.AiSceneSaveRequest;
import com.drstrong.ai.assistant.model.response.AiSceneResponse;
import com.drstrong.ai.assistant.pojo.DO.AiSceneDO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValueCheckStrategy;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 医患场景convert
 *
 * @author ：leonis wu
 * @version ：1.0.0
 * @date ：Created in 15:13 2025/7/3
 * @description ：医患场景convert
 */
@Mapper(nullValueCheckStrategy = NullValueCheckStrategy.ALWAYS)
public interface AiSceneConvert {
     AiSceneConvert INSTANCE = Mappers.getMapper(AiSceneConvert.class);

    AiSceneDO convertReqToDo(AiSceneSaveRequest saveRequest);

    AiSceneQuery convertReqToQuery(AiSceneSaveRequest saveRequest);

    AiSceneResponse convertDoToRes(AiSceneDO aiSceneDO);

    AiSceneQuery convertReqToQuery(AiSceneListRequest listRequest);

    List<AiSceneResponse> convertDoToRes(List<AiSceneDO> aiSceneDOS);

    AiSceneQuery convertReqToQuery(AiSceneCloseRequest closeRequest);

    AiSceneQuery convertReqToQuery(AiSceneEnableRequest request);
}
