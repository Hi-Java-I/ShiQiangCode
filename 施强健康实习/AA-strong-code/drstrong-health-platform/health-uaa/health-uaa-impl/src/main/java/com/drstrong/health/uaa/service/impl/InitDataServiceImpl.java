package com.drstrong.health.uaa.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.drstrong.health.uaa.domain.BsUserInfo;
import com.drstrong.health.uaa.domain.UcPostInfo;
import com.drstrong.health.uaa.domain.erp.Staff;
import com.drstrong.health.uaa.properties.UaaProperties;
import com.drstrong.health.uaa.service.IBsUserInfoService;
import com.drstrong.health.uaa.service.IInitDataService;
import com.drstrong.health.uaa.service.IUcPostInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class InitDataServiceImpl implements IInitDataService {
    private static final String BATCH_STAFF_INFO_URL = "/strong-crm/erp/info/baseInfoList";

    @Resource
    private UaaProperties uaaProperties;

    @Resource
    private IBsUserInfoService bsUserInfoService;

    @Resource
    private IUcPostInfoService ucPostInfoService;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void initAssistantRole() {
        //1.读取所有的销售信息
        List<BsUserInfo> listAll = bsUserInfoService.list();

        // 按照岗位进行分组
        Map<String, List<BsUserInfo>> map = listAll.stream().filter(x -> null != x.getTitleId()).filter(y -> null != y.getCompanyId()).collect(Collectors.groupingBy(x -> getKey(x.getTitleId(), x.getCompanyId())));

        // 获得按岗位分组后的erpId
        List<String> erpIdSet = getErpIdList(map);
        List<Staff> staffInfoList = getStaffInfo(erpIdSet);
        Map<String, Staff> staffMap = staffInfoList.stream().filter(x -> null != x.getJobId()).filter(y -> null != y.getCompanyId()).collect(Collectors.toMap(key -> getKey(key.getJobId().longValue(), key.getCompanyId().longValue()), x -> x, (v1, v2) -> v1));

        staffMap.keySet().forEach(key -> {
            if (CharSequenceUtil.isNotBlank(key)) {
                UcPostInfo ucPostInfo = buildUcPostInfo(staffMap.get(key));

                List<BsUserInfo> bsUserInfoList = map.get(key);
                if (CollUtil.isNotEmpty(bsUserInfoList)) {
                    bsUserInfoList.forEach(bsUserInfo -> {
                        log.info("[初始化用户信息]，用户参数：{}", JSON.toJSONString(bsUserInfo));
                        if (null != bsUserInfo && null != bsUserInfo.getUcUserId() && 0 != bsUserInfo.getUcUserId()) {
                            ucPostInfoService.generatePostInfoAndBindRole(bsUserInfo.getUcUserId(), ucPostInfo);
                        }
                    });
                }
            }
        });

    }

    @Override
    public void initAssistantCompany() {
        //1.读取所有的销售信息
        List<BsUserInfo> listAll = bsUserInfoService.list();

        List<String> erpIdList = listAll.stream().map(BsUserInfo::getErpId).collect(Collectors.toList());
        List<Staff> staffList = getStaffInfo(erpIdList);

        Map<String, Integer> erpIdCompanyRelation = staffList.stream().collect(Collectors.toMap(Staff::getStaffSn, Staff::getCompanyId));

        listAll.forEach(x -> {
            Integer companyId = erpIdCompanyRelation.get(x.getErpId());
            companyId = null == companyId ? 0 : companyId;
            bsUserInfoService.updateCompanyIdById(x.getId(), companyId.longValue());
        });
    }

    private List<String> getErpIdList(Map<String, List<BsUserInfo>> map) {
        Set<String> erpIdSet = new HashSet<>();
        // 进行数据初始化
        map.keySet().forEach(key -> {
            if (CharSequenceUtil.isNotBlank(key)) {
                List<BsUserInfo> list = map.get(key);
                if (CollUtil.isNotEmpty(list)) {
                    erpIdSet.add(list.get(0).getErpId());
                }
            }
        });
        return new ArrayList<>(erpIdSet);
    }

    private UcPostInfo buildUcPostInfo(Staff staff) {
        UcPostInfo ucPostInfo = null;
        if (null != staff) {
            ucPostInfo = new UcPostInfo();
            ucPostInfo.setPostId(staff.getJobId());
            ucPostInfo.setCompanyId(staff.getCompanyId());
            ucPostInfo.setPostName(staff.getJobName());
            ucPostInfo.setCompanyName(staff.getCompanyName());
            ucPostInfo.init();
        }
        return ucPostInfo;
    }

    public List<Staff> getStaffInfo(List<String> erpId) {
        List<Staff> result = new ArrayList<>();
        List<List<String>> erpLists = CollUtil.splitList(erpId, 50);
        erpLists.forEach(erpList -> {
            HashMap<String, Object> param = new HashMap<>();
            param.put("staffSnList", erpList);
            String resultStr = HttpUtil.get( uaaProperties.getCrmUrl() + BATCH_STAFF_INFO_URL, param);
            JSONObject jsonObject = JSON.parseObject(resultStr);
            result.addAll(JSON.parseArray(jsonObject.getString("data"), Staff.class));
        });
        return result;
    }

    private String getKey(Long titleId, Long companyId) {
        return String.format("%s-%s", titleId, companyId);
    }
}
