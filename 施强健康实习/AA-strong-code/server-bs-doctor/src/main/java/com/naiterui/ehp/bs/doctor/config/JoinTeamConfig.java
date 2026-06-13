package com.naiterui.ehp.bs.doctor.config;

import cn.hutool.core.collection.CollectionUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 医生团队配置项
 *
 * @author liuqiuyi
 * @date 2025/1/9 11:00
 */
@Configuration
public class JoinTeamConfig {

    /**
     * 创建团队
     */
    private static final String ADD_TEAM = "addTeam";

    /**
     * 扫一扫加入团队
     */
    private static final String JOIN_TEAM = "joinTeam";

    @Value("#{${joinTeam.config.init}}")
    private Map<String, Boolean> joinTeamConfigInitMap;

    @Value("#{'${doctorTeam.permissions.create:0}'.split(',')}")
    private List<Long> createNewDoctorTeamDoctorIds;

    @Value("${doctorTeam.maxCount.manager:3}")
    private Integer doctorTeamMaxCountManager;

    @Value("${doctorTeam.maxCount.instructor:3}")
    private Integer doctorTeamMaxCountInstructor;

//    @Value("${doctorTeam.permissions.create:}") // 设置默认值为空字符串
//    private String createDoctorTeamDoctorIdsRaw;

//    @PostConstruct
//    private void init() {
//        if (StringUtils.hasText(createDoctorTeamDoctorIdsRaw)) {
//            this.createNewDoctorTeamDoctorIds = Arrays.stream(createDoctorTeamDoctorIdsRaw.split(","))
//                    .map(String::trim)
//                    .filter(s -> !s.isEmpty())
//                    .map(Long::valueOf)
//                    .collect(Collectors.toList());
//        } else {
//            this.createNewDoctorTeamDoctorIds = new ArrayList<>();
//        }
//    }

    public Boolean allowAddTeam() {
        return Objects.equals(Boolean.TRUE, joinTeamConfigInitMap.get(ADD_TEAM));
    }

    public Boolean allowJoinTeam() {
        return Objects.equals(Boolean.TRUE, joinTeamConfigInitMap.get(JOIN_TEAM));
    }

    /**
     * 判断医生是否有创建医生团队权限
     * @param doctorId 医生ID
     * @return 1：有权限，0：无权限
     */
    public Integer hasCreateTeamPermission(Long doctorId) {
        if (doctorId == null || CollectionUtil.isEmpty(createNewDoctorTeamDoctorIds)) {
            return 0;
        }
        return createNewDoctorTeamDoctorIds.contains(doctorId) ? 1 : 0;
    }

    public Integer getTeamMaxCountManager() {
        return doctorTeamMaxCountManager;
    }

    public Integer getTeamMaxCountInstructor() {
        return doctorTeamMaxCountInstructor;
    }

}
