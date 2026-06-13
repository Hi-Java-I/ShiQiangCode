package cn.strong.letao.work.task.config;

import cn.strong.common.utils.CollectionUtils;
import cn.strong.leke.common.utils.StringUtils;
import cn.strong.letao.work.order.constants.task.UrlTypeEnum;
import cn.strong.letao.work.order.model.dto.UrlDTO;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Objects;

/**
 * @author 张敏
 * @date 2024-04-15 14:04
 */
@Configuration
@Data
@Slf4j
public class LetaoPushConfig {

    /**
     * 给业务线
     */
    @Value("${letao.push.message.isEnable:false}")
    public Boolean leotaoPushMessageIsEnable;

    /**
     * 当前机构用户缓存变更
     */
    @Value("${leotao.push.message.url:https://letao.cnstrong.cn/letao-portal-mobile/#}")
    public String leotaoPushMessageUrl;


    public String getLeotaoPushMessageUrl(Integer type, Long taskId) {
        String pushMessageUrl = this.leotaoPushMessageUrl;
        if (pushMessageUrl.endsWith("/")) {
            pushMessageUrl = pushMessageUrl.substring(0, pushMessageUrl.length() - 1);
        }

        return String.format(pushMessageUrl + "/freeLogin?type=%d&id=%d&hideLetalkTitle=1", type, taskId);
    }

    public String getLeotaoPushMessageTaskTypeUrl(Integer type, Long taskId, List<UrlDTO> userDTOList) {
        String pushMessageUrl = this.leotaoPushMessageUrl;
        if (pushMessageUrl.endsWith("/")) {
            pushMessageUrl = pushMessageUrl.substring(0, pushMessageUrl.length() - 1);
        }

        if (CollectionUtils.isEmpty(userDTOList)) {
            return String.format(pushMessageUrl + "/freeLogin?type=%d&id=%d&hideLetalkTitle=1", type, taskId);
        }

        boolean hasH5Url = userDTOList.stream()
                .filter(urlDTO -> Objects.equals(urlDTO.getType(), UrlTypeEnum.DEFAULT.getCode()) || Objects.equals(urlDTO.getType(), UrlTypeEnum.H5.getCode()))
                .anyMatch(urlDTO -> StringUtils.isNotEmpty(urlDTO.getUrl()));

        if (hasH5Url) {
            return String.format(pushMessageUrl + "/freeLogin?type=%d&id=%d", type, taskId);
        }

        return String.format(pushMessageUrl + "/freeLogin?type=%d&id=%d&hideLetalkTitle=1", type, taskId);
    }

}
