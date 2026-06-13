package com.drstrong.ai.assistant.core.node.edge;

import cn.hutool.core.util.StrUtil;
import com.alibaba.cloud.ai.graph.OverAllState;
import com.drstrong.ai.assistant.model.constants.EdgeConstant;
import com.drstrong.ai.assistant.model.constants.GraphResultConstant;
import com.drstrong.ai.assistant.model.constants.NodeConstant;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.Objects;

/**
 * @author chuangyin
 * @date 2025/10/17 18:02
 * @description: 复诊提醒 ，复诊意愿边
 */
@Component(value= EdgeConstant.REMINDER_WISH_JUDGE_EDGE)
@Slf4j
public class ReminderWishJudgeEdge extends AbstractEdgeAction{

 @Override
 public String apply(OverAllState overAllState) throws Exception {
  Flux<ChatResponse> chatResponseFlux = (Flux<ChatResponse>) overAllState.value(NodeConstant.REMINDER_WISH_JUDGE_NODE).orElse(null);
  if (Objects.isNull(chatResponseFlux)) {
   return GraphResultConstant.YES;
  }
  Flux<String> stringFlux = chatResponseFlux.map(chatResponse -> chatResponse.getResult().getOutput().getText());
  String questionJudge = stringFlux.reduce((s1, s2) -> s1 + "" + s2).block();
  if (StrUtil.isEmpty(questionJudge)) {
   return GraphResultConstant.YES;
  }
  if (questionJudge.contains(GraphResultConstant.REMINDER_COMPLETE_FOLLOW_UP)) {
   return GraphResultConstant.REMINDER_COMPLETE_FOLLOW_UP;
  }
  if (questionJudge.contains(GraphResultConstant.MODIFIED_DATE)) {
   return GraphResultConstant.MODIFIED_DATE;
  }
  return GraphResultConstant.YES;
 }
}
