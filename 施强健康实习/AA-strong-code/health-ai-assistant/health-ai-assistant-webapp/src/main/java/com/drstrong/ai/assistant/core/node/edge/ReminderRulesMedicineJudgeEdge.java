package com.drstrong.ai.assistant.core.node.edge;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.model.constants.EdgeConstant;
import com.drstrong.ai.assistant.model.constants.GraphParamConstant;
import com.drstrong.ai.assistant.model.constants.GraphResultConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.Objects;

/**
 * @author chuangyin
 * @date 2025/10/18 09:37
 * @description: 复诊提醒，是否规则内药物判断
 */
@Component(value = EdgeConstant.REMINDER_RULES_MEDICINE_JUDGE_EDGE)
@Slf4j
public class ReminderRulesMedicineJudgeEdge extends AbstractEdgeAction {


 @Override
 public String apply(OverAllState overAllState) throws Exception {
     String inProgressScene = overAllState.value(GraphParamConstant.RULES_MEDICINE, String.class).orElse(null);
     log.info("复诊跟踪，最近一次处方是否已经购买判断结果：{}", inProgressScene);
     if (StringUtils.isBlank(inProgressScene)) {
         return GraphResultConstant.NO;
     }
       return GraphResultConstant.YES;
 }
}
