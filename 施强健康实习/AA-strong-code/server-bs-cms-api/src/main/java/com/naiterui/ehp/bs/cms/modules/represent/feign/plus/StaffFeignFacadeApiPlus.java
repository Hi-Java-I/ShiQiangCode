package com.naiterui.ehp.bs.cms.modules.represent.feign.plus;

import cn.hutool.http.HttpRequest;
import cn.strong.common.utils.CollectionUtils;
import com.alibaba.fastjson.JSON;
import com.drstrong.health.common.utils.StringUtils;
import com.naiterui.ehp.bs.cms.modules.represent.feign.response.StaffDetailInfo;
import com.naiterui.ehp.bs.cms.modules.represent.feign.response.StaffInfoResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * @author aliangstory
 */
@Component
@Slf4j
public class StaffFeignFacadeApiPlus {

     @Value("${erp.link}")
     public String erpLinkUrl;

    /**
     * 员工基本信息查询
     *
     * @param staffSn 员工档案号
     * @return List<StaffInfoResponse>
     */
    public List getBaseStaff(String staffSn) {
        if (StringUtils.isEmpty(staffSn)) {
            return new ArrayList<>();
        }

        String strReqUrl = erpLinkUrl + String.format("/CheckUser/getBaseStaff?staffSn=%s", staffSn);
        try {
            log.info("调用ERP的接口，获取个人档案信息，请求参数:{}", strReqUrl);
            HttpRequest httpRequest = HttpRequest.get(strReqUrl);
            String strResult = httpRequest.execute().body();
            log.info("调用ERP的接口，获取个人档案信息，返回结果:{}", strResult);

           if(org.apache.commons.lang3.StringUtils.isNotEmpty(strResult)){
               StaffInfoResponse staffInfoResponse = JSON.parseObject(strResult, StaffInfoResponse.class);
               if(Objects.nonNull(staffInfoResponse) && staffInfoResponse.isSuccess()){
                  return staffInfoResponse.getData();
               }
               return Collections.EMPTY_LIST;
           }
        } catch (Exception ex) {
            log.error("调用ERP获取用户的信息接口出现异常，异常信息:{}", ex.getMessage());
            return Collections.EMPTY_LIST;
        }
        return Collections.EMPTY_LIST;
    }

    /**
     * 员工基本信息查询
     *
     * @param staffSnList 员工档案号
     * @return List<StaffInfoResponse>
     */
    public List<StaffDetailInfo> getBaseStaffList(List<String> staffSnList) {
        if (CollectionUtils.isEmpty(staffSnList)) {
            return new ArrayList<>();
        }

        String strReqUrl = erpLinkUrl + "/ServiceBD/ThirdWebApi/GetStaffBaseInfoList";
        try {
            //log.info("批量调用ERP个人档案信息的接口，请求参数:{}", strReqUrl);
            String strResult = HttpRequest.post(strReqUrl).form("staffSns",String.join(",",staffSnList)).execute().body();
            //log.info("批量调用ERP个人档案信息的接口，返回结果:{}", strResult);

            if (org.apache.commons.lang3.StringUtils.isNotEmpty(strResult)) {
                StaffInfoResponse staffInfoResponse = JSON.parseObject(strResult, StaffInfoResponse.class);
                if(Objects.nonNull(staffInfoResponse) && staffInfoResponse.isSuccess()){
                    return staffInfoResponse.getData();
                }
            }
            return Collections.EMPTY_LIST;
        } catch (Exception ex) {
            log.error("批量调用ERP个人档案信息的接口出现异常，异常信息:{}", ex.getMessage());
            return Collections.EMPTY_LIST;
        }
    }
}
