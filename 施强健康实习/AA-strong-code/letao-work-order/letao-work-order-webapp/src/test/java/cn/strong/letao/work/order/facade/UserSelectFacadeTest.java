package cn.strong.letao.work.order.facade;

import cn.strong.common.utils.JsonUtils;
import cn.strong.letao.work.SpringBootTests;
import cn.strong.user.account.common.model.CommonUserInfo;
import org.junit.jupiter.api.Test;

import javax.annotation.Resource;

/**
 * @author <a href="mailto:wf2311@163.com">wf2311</a>
 * @since 2022/7/25 10:00.
 */
class UserSelectFacadeTest extends SpringBootTests {
    @Resource
    private UserSelectFacade userSelectFacade;

    @Test
    void selectUserInfoByErpStaffSn() {
        CommonUserInfo userInfo = userSelectFacade.selectUserInfoByErpStaffSn("210396694");
        System.out.println(JsonUtils.toJSONString(userInfo));
    }

    @Test
    void selectUserInfoByErpStaffSnNotNormalStatus() {
        String erpStaffSn = "13076315";

        CommonUserInfo userInfo;
        try {
            userInfo = userSelectFacade.selectUserInfoByErpStaffSn(erpStaffSn, Boolean.FALSE, Boolean.FALSE);
            System.out.println(JsonUtils.toJSONString(userInfo));
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            userInfo = userSelectFacade.selectUserInfoByErpStaffSn(erpStaffSn, Boolean.FALSE, null);
            System.out.println(JsonUtils.toJSONString(userInfo));
        } catch (Exception e) {
            e.printStackTrace();
        }
        try {
            userInfo = userSelectFacade.selectUserInfoByErpStaffSn(erpStaffSn, Boolean.FALSE, Boolean.TRUE);
            System.out.println(JsonUtils.toJSONString(userInfo));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Test
    void selectUserInfoById() {
    }

    @Test
    void selectUserInfoByLoginName() {
    }

    @Test
    void getLeader() {
        CommonUserInfo userInfo = userSelectFacade.selectUserInfoByErpStaffSn("170612916");
        System.out.println(JsonUtils.toJSONString(userInfo));
        CommonUserInfo leader = userSelectFacade.getLeader(userInfo);
        System.out.println(JsonUtils.toJSONString(leader));
    }
}