package cn.strong.letao.work.order.core.mq.config;

import cn.hutool.core.lang.Assert;
import cn.strong.common.utils.Asserts;
import cn.strong.letao.work.SpringBootTests;
import cn.strong.letao.work.order.model.dto.UrlDTO;
import cn.strong.letao.work.task.config.LetaoPushConfig;
import org.junit.jupiter.api.Test;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * @author 张敏
 * @date 2024-04-15 14:16
 */
public class LetaoPushConfigTest extends SpringBootTests {

    @Resource
    private LetaoPushConfig letaoPushConfig;

    @Test
    public void test() {
        String url = letaoPushConfig.getLeotaoPushMessageUrl(1, 1L);
        System.out.println(url);
    }

    @Test
    public void getLeotaoPushMessageTaskTypeUrl() {
        String url = letaoPushConfig.getLeotaoPushMessageTaskTypeUrl(1, 1L, null);
        String urlTest = "https://letao.cnstrong.cn/letao-portal-mobile/#/freeLogin?type=1&id=1&hideTalkTitle=1";
        Assert.isTrue(url.equals(urlTest));

        System.out.println(url);
    }


    @Test
    public void getLeotaoPushMessageTaskTypeUrl1() {
        String url = letaoPushConfig.getLeotaoPushMessageTaskTypeUrl(1, 1L, new ArrayList<>());
        String urlTest = "https://letao.cnstrong.cn/letao-portal-mobile/#/freeLogin?type=1&id=1&hideTalkTitle=1";
        Assert.isTrue(url.equals(urlTest));

        System.out.println(url);
    }

    @Test
    public void getLeotaoPushMessageTaskTypeUrl2() {
        List<UrlDTO> userDTOList = new ArrayList<>();
        UrlDTO user = new UrlDTO();
        user.setType(1);
        userDTOList.add(user);

        String url = letaoPushConfig.getLeotaoPushMessageTaskTypeUrl(1, 1L, userDTOList);
        String urlTest = "https://letao.cnstrong.cn/letao-portal-mobile/#/freeLogin?type=1&id=1&hideTalkTitle=1";
        Assert.isTrue(url.equals(urlTest));

        System.out.println(url);
    }


    @Test
    public void getLeotaoPushMessageTaskTypeUrl3() {
        List<UrlDTO> userDTOList = new ArrayList<>();
        UrlDTO user = new UrlDTO();
        user.setType(0);
        userDTOList.add(user);

        String url = letaoPushConfig.getLeotaoPushMessageTaskTypeUrl(1, 1L, userDTOList);
        String urlTest = "https://letao.cnstrong.cn/letao-portal-mobile/#/freeLogin?type=1&id=1&hideTalkTitle=1";
        Assert.isTrue(url.equals(urlTest));

        System.out.println(url);
    }

    @Test
    public void getLeotaoPushMessageTaskTypeUrl4() {
        List<UrlDTO> userDTOList = new ArrayList<>();
        UrlDTO user = new UrlDTO();
        user.setType(0);
        user.setUrl("123");
        userDTOList.add(user);

        String url = letaoPushConfig.getLeotaoPushMessageTaskTypeUrl(1, 1L, userDTOList);
        String urlTest = "https://letao.cnstrong.cn/letao-portal-mobile/#/freeLogin?type=1&id=1";
        Asserts.isTrue(url.equals(urlTest));

        System.out.println(url);
    }

    @Test
    public void getLeotaoPushMessageTaskTypeUrl5() {
        List<UrlDTO> userDTOList = new ArrayList<>();
        UrlDTO user = new UrlDTO();
        user.setType(0);
        user.setUrl("123");
        userDTOList.add(user);

        UrlDTO user1 = new UrlDTO();
        user1.setType(2);
        user1.setUrl("123");
        userDTOList.add(user1);

        String url = letaoPushConfig.getLeotaoPushMessageTaskTypeUrl(1, 1L, userDTOList);
        String urlTest = "https://letao.cnstrong.cn/letao-portal-mobile/#/freeLogin?type=1&id=1";
        Asserts.isTrue(url.equals(urlTest));

        System.out.println(url);
    }


    @Test
    public void getLeotaoPushMessageTaskTypeUrl6() {
        List<UrlDTO> userDTOList = new ArrayList<>();
        UrlDTO user = new UrlDTO();
        user.setType(0);
        user.setUrl("123");
        userDTOList.add(user);


        UrlDTO user1 = new UrlDTO();
        user1.setType(2);
        userDTOList.add(user1);

        String url = letaoPushConfig.getLeotaoPushMessageTaskTypeUrl(1, 1L, userDTOList);
        String urlTest = "https://letao.cnstrong.cn/letao-portal-mobile/#/freeLogin?type=1&id=1";
        Asserts.isTrue(url.equals(urlTest));

        System.out.println(url);
    }
}
