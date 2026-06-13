package cn.strong.letao.work.task.message;

import cn.strong.common.utils.CollectionUtils;
import cn.strong.letao.work.task.entity.TaskInfo;
import cn.strong.letao.work.order.model.dto.MessageBaseInfoDTO;
import cn.strong.letao.work.order.model.dto.MessageDTO;
import cn.strong.letao.work.order.model.dto.MessageInfoDTO;
import cn.strong.letao.work.order.model.dto.UrlContentDTO;
import cn.strong.letao.work.order.model.request.task.TaskExtraInfoDTO;
import cn.strong.letao.work.task.facade.TaskTypeConfigFacade;
import cn.strong.letao.work.task.entity.TaskTypeConfig;
import cn.strong.letao.work.task.utils.TemplateUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Sets;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @Author zsc
 * @Description 消息相关处理
 * @Date 2023/8/29 下午 03:05
 */
@Component
@Slf4j
public class MessageManger {

    @Resource
    private TaskTypeConfigFacade taskTypeConfigFacade;

    public void buildMessageInfo(MessageInfoDTO messageInfoDTO, Long operatorId, Long orgRootId, TaskInfo taskInfo) {
        MessageBaseInfoDTO baseMessage = messageInfoDTO.getMessageBaseInfoDTO();
        baseMessage.setOperatorId(operatorId);
        baseMessage.setOrgRootId(orgRootId);
        Map<Integer, MessageDTO> messageDTOList = messageInfoDTO.getMessageDTOList();
        if (CollectionUtils.isNotEmpty(messageDTOList.values())) {
            // 设置跳转链接
            String targetUrl = null;
            List<TaskTypeConfig> values = new ArrayList<>(taskTypeConfigFacade.getTaskTypeConfigMapByIds(Sets.newHashSet(taskInfo.getTaskTypeId())).values());
            if (CollectionUtils.isNotEmpty(values)) {
                TaskTypeConfig taskTypeConfig = values.get(0);
                targetUrl = getTargetUrl(taskTypeConfig.getUrl(), taskInfo.getTaskExtraInfo());
            }
            String finalTargetUrl = targetUrl;
            messageDTOList.values().forEach(m -> {
                // 设置业务code（taskId）
                m.setProducerBizCode(taskInfo.getId().toString());
                // 跳转链接
                m.setLink(StringUtils.isBlank(m.getLink()) ? finalTargetUrl : m.getLink());
            });
        }
    }

    private String getTargetUrl(String url, String taskExtraInfo) {
        if (StringUtils.isBlank(url)) {
            return url;
        }

        List<String> templateContentVariables = TemplateUtils.getTemplateContentVariables(url);
        if (CollectionUtils.isEmpty(templateContentVariables)) {
            return url;
        }

        TaskExtraInfoDTO taskExtraInfoDTO = JSON.parseObject(taskExtraInfo, TaskExtraInfoDTO.class);
        if (Objects.isNull(taskExtraInfoDTO)) {
            return url;
        }
        List<UrlContentDTO> urlContentDTOList = taskExtraInfoDTO.getUrlContentDTOList();
        Map<String, String> templateVariables = CollectionUtils.toMap(urlContentDTOList, UrlContentDTO::getKey, UrlContentDTO::getValue);
        return TemplateUtils.parseTemplateContent(url, templateVariables);
    }
}
