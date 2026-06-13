package com.drstrong.health.common.response.doctor;

import cn.hutool.core.collection.CollectionUtil;
import com.drstrong.health.common.enums.UserTypeEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Author: zsy
 * @Date: 2025/5/14 09:48
 */
@Data
public class DoctorTeamDetailResponse implements Serializable {

    @ApiModelProperty(value = "主键")
    private Long id;

    @ApiModelProperty(value = "团队类型：1-普通医生团队 2-新医生团队")
    private Integer teamType;

    @ApiModelProperty(value = "环信群组id")
    private String groupId;

    @ApiModelProperty(value = "团长用户中心id")
    private Long ucTeamLeaderId;

    @ApiModelProperty(value = "团长id")
    private Long teamLeaderId;

    @ApiModelProperty(value = "团长名称")
    private String teamLeaderName;

    @ApiModelProperty(value = "团队名称")
    private String teamName;

    @ApiModelProperty(value = "团队头像")
    private String headImage;

    @ApiModelProperty(value = "团队成员数")
    private Integer memberCount;

    @ApiModelProperty(value = "医院ID")
    private Integer hospitalId;

    @ApiModelProperty(value = "医院名称")
    private String hospitalName;

    @ApiModelProperty(value = "科室id")
    private Integer departmentId;

    @ApiModelProperty(value = "科室名称")
    private String departmentName;

    @ApiModelProperty(value = "团队公告")
    private String teamNotice;

    @ApiModelProperty(value = "团队简介")
    private String teamIntroduction;

    @ApiModelProperty(value = "解散标志：0未解散，1已解散")
    private Integer dismissFlag;

    @ApiModelProperty(value = "团队成员")
    private List<DoctorTeamMemberResponse> doctorTeamMemberResponseList;

    /**
     * 获取所有医生id（包括团长、上级专家）
     */
    public List<Long> getAllDoctorIdList() {
        return getAllDoctorIds(DoctorTeamMemberResponse::getMemberId, teamLeaderId);
    }

    /**
     * 获取所有医生UC id（包括团长、上级专家）
     */
    public List<Long> getAllUcDoctorIdList() {
        return getAllDoctorIds(DoctorTeamMemberResponse::getUcMemberId, ucTeamLeaderId);
    }

    /**
     * 通用方法：获取所有医生ID（包括团长/上级专家），通过传入ID获取函数决定取哪个字段
     */
    private List<Long> getAllDoctorIds(Function<DoctorTeamMemberResponse, Long> idGetter, Long leaderId) {
        List<Long> doctorIds = new ArrayList<>();
        doctorIds.add(leaderId);

        if (CollectionUtil.isNotEmpty(doctorTeamMemberResponseList)) {
            List<Long> memberIds = doctorTeamMemberResponseList.stream()
                    .filter(item -> UserTypeEnum.isDoctor(item.getMemberType()) && item.getExitFlag() == 0)
                    .map(idGetter)
                    .collect(Collectors.toList());
            doctorIds.addAll(memberIds);
        }

        return doctorIds;
    }

    /**
     * 判断角色
     */
    public Integer getGroupRole(Long ucDoctorId) {
        if (ucTeamLeaderId.equals(ucDoctorId)) {
            return 0;
        }

        return doctorTeamMemberResponseList.stream()
                .filter(item -> UserTypeEnum.isDoctor(item.getMemberType()) && item.getExitFlag() == 0)
                .filter(item -> item.getUcMemberId().equals(ucDoctorId))
                .map(DoctorTeamMemberResponse::getGroupRole)
                .findFirst()
                .orElse(-1);
    }

    /**
     * 判断医生是否在团队
     */
    public boolean isDoctorInTeam(Long ucDoctorId) {
        return getAllUcDoctorIdList().contains(ucDoctorId);
    }

    /**
     * 查询医生团队成员信息
     * 不区分是否退团
     */
    public DoctorTeamMemberResponse getDoctorTeamMemberResponse(Long ucDoctorId) {
        return doctorTeamMemberResponseList.stream()
                .filter(item -> UserTypeEnum.isDoctor(item.getMemberType()))
                .filter(item -> item.getUcMemberId().equals(ucDoctorId))
                .min(Comparator.comparingInt(DoctorTeamMemberResponse::getExitFlag))
                .orElse(null);
    }

}
