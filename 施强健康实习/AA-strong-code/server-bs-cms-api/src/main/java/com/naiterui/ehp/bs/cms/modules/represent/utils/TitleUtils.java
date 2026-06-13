package com.naiterui.ehp.bs.cms.modules.represent.utils;

import com.naiterui.ehp.bs.cms.modules.represent.dto.RepresentInfoDTO;
import com.naiterui.ehp.bs.cms.modules.represent.service.RepresentCommonService;
import com.naiterui.ehp.bs.cms.modules.represent.vo.UserTitle;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Auther: lw
 * @Date: 2020/11/23
 * @Description:
 */
@Component
public class TitleUtils {
    
    @Autowired
    private RepresentCommonService commonService;

    private static TitleUtils titleUtils;

    @PostConstruct
    public void init(){
        titleUtils = this;
    }

    /**
     * 根据职位id获取名字和按照职位排序
     * @param recordList
     */
    public static List<RepresentInfoDTO> handlerTitleIdToNameAndOrder(List<RepresentInfoDTO> recordList) {
        List<RepresentInfoDTO> orderRecordList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(recordList)) {
            List<UserTitle> userTitleList = titleUtils.commonService.getAllUserTitle();
            Set<Long> existTitleSet = userTitleList.stream().map(UserTitle::getId).collect(Collectors.toSet());
            List<RepresentInfoDTO> hasTitleRepresentList = recordList.stream().filter(r -> existTitleSet.contains(r.getUserTitleId()) ).collect(Collectors.toList());
            Map<Long, List<RepresentInfoDTO>> userTitleIdMap = hasTitleRepresentList.stream().collect(Collectors.groupingBy(RepresentInfoDTO::getUserTitleId));
            userTitleList.forEach(u -> {
                Long id = u.getId();
                List<RepresentInfoDTO> representInfoDTOList = userTitleIdMap.get(id);
                if (CollectionUtils.isNotEmpty(representInfoDTOList)) {
                    representInfoDTOList.forEach(r -> r.setUserTitleName(u.getTitleName()));
                    orderRecordList.addAll(representInfoDTOList);
                }
            });
            List<RepresentInfoDTO> noHasTitleRepresentList = recordList.stream().filter(r -> !existTitleSet.contains(r.getUserTitleId())).collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(noHasTitleRepresentList)) {
                noHasTitleRepresentList = noHasTitleRepresentList.stream().sorted(Comparator.comparing(RepresentInfoDTO::getRepresentId).reversed()).collect(Collectors.toList());
                orderRecordList.addAll(noHasTitleRepresentList);
            }
        }
        return orderRecordList;
    }
}