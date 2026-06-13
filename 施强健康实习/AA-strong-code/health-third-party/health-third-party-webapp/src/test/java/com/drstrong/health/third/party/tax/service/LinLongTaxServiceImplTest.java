package com.drstrong.health.third.party.tax.service;

import com.drstrong.health.third.party.model.tax.linlong.request.*;
import com.drstrong.health.third.party.tax.linlong.dto.request.LinLongRequest;
import com.drstrong.health.third.party.tax.linlong.utils.LinLongRequestUtils;
import com.drstrong.health.third.party.util.ConverUtils;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import javax.annotation.Resource;

/**
 * @author zhaoyingjie@cnstrong.cn
 * @data 2022/9/16 11:33
 */
@SpringBootTest
@RunWith(SpringRunner.class)
public class LinLongTaxServiceImplTest {
    @Resource(name = "linLongTaxServiceImpl")
    private ITaxService linLongTaxServiceImpl;

    @Resource
    private LinLongRequestUtils linLongRequestUtils;

    /**
     * :http://linggongapi.linlongyun.site/open/user/batch, result:{"code":500,"data":null,"message":"服务器错误"}
     */
    @Test
    public void userAudit() {
        String base64font = ConverUtils.netSourceToBase64("https://filetest.drstrong.cn/doctor/images/idCard/1001014/cf6b821c-27f6-40e2-bbbe-92bf4ea307ae.jpg", "GET");
        String base64Back = ConverUtils.netSourceToBase64("https://filetest.drstrong.cn/doctor/images/idCard/1001014/78607d0b-dab9-4375-b970-ed2336b11a09.jpg", "GET");

        // Arrange
        UserAuditRequest request = new UserAuditRequest();
        request.setUserName("郑耕耘");
        request.setMobile("13811112223");
        request.setIdNo("330126195310183913");
        request.setIdFront(base64font);
        request.setIdBack(base64Back);
        request.setBankNo("110101199003071815");
        request.setTenantId(1);
        // Act
        linLongTaxServiceImpl.userAudit(request);
    }

    /**
     * [远程调用霖珑云失败]url:http://linggongapi.linlongyun.site/open/user/biz/status, result:{"code":500,"data":null,"message":"数据不存在"}
     */
    @Test
    public void userBizAudit() {
        UserBizStatusRequest request = new UserBizStatusRequest();
        request.setIdNo("421223198911182935");
        request.setTenantId(2);
        // Act
        linLongTaxServiceImpl.userBizAudit(request);
    }

    /**
     *  [远程调用霖珑云失败]url:http://linggongapi.linlongyun.site/open/user/file, result:{"code":500,"data":null,"message":"暂未配置企业相关信息"}
     */
    @Test
    public void userFile() {
        String fileBase64 = ConverUtils.netSourceToBase64("https://file.drstrong.cn/user/6746656/feedback/006b057e47b34811bc07cff310a398ac", "GET");
        UserFileRequest request = new UserFileRequest();
        request.setIdNo("330126195310183913");
        request.setUserName("郑耕耘");
        request.setTenantId(1);
        request.setFile(fileBase64);
        // Act
        linLongTaxServiceImpl.userFile(request);
    }

    /**
     * [远程调用霖珑云失败]url:http://linggongapi.linlongyun.site/open/contract/apply, result:{"code":500,"data":null,"message":"企业基础信息未配置"}
     */
    @Test
    public void contractApply() {
        ContractApplyRequest request = new ContractApplyRequest();
        request.setIdNo("330126195310183913");
        request.setUserName("郑耕耘");
        request.setTenantId(1);
        request.setContractTemplateCode("C-SQDLXY");
        // Act
        linLongTaxServiceImpl.contractApply(request);
    }

    /**
     * [远程调用霖珑云失败]url:http://linggongapi.linlongyun.site/open/user/contract/list/query, result:{"code":500,"data":null,"message":"企业基础信息未配置，请联系管理员"}
     * 海南：2份业务承揽
     * 桐庐：2份业务承揽
     */
    @Test
    public void userContractListQuery() {
        UserContractListQueryRequest request = new UserContractListQueryRequest();
        request.setIdNo("330126195310183913");
        request.setUserName("郑耕耘");
        request.setTenantId(1);
        // Act
        linLongTaxServiceImpl.userContractListQuery(request);
    }

    /**
     * 404
     */
    @Test
    public void testQueryUserStatus() {
        // Arrange
        QueryUserStatusRequest queryUserStatusRequest = new QueryUserStatusRequest();
        queryUserStatusRequest.setIdNo("330126195310183913");
        queryUserStatusRequest.setUserName("郑耕耘");
        queryUserStatusRequest.setTenantId(1);

        // Act
        linLongTaxServiceImpl.queryUserStatus(queryUserStatusRequest);
    }

    @Test
    public void test() {
        LinLongRequest linLongRequest = new LinLongRequest();
        linLongRequest.setUrl("http://linggongapi.linlongyun.site/park/query");
        linLongRequestUtils.execute(linLongRequest);
    }
}
