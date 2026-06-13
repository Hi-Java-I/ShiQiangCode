package com.drstrong.health.im.service.mongo.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.drstrong.health.common.ensure.Ensure;
import com.drstrong.health.common.enums.ImGroupTypeEnum;
import com.drstrong.health.common.enums.UserTypeEnum;
import com.drstrong.health.common.model.CommonResponse;
import com.drstrong.health.common.utils.BeanMapper;
import com.drstrong.health.im.constants.CommonConstant;
import com.drstrong.health.im.constants.Constant;
import com.drstrong.health.im.domain.dto.MassGroupDTO;
import com.drstrong.health.im.domain.dto.MassGroupNewDTO;
import com.drstrong.health.im.domain.mongo.GroupMember;
import com.drstrong.health.im.domain.mongo.ImGroup;
import com.drstrong.health.im.service.mongo.ImGroupMongoService;
import com.drstrong.health.imapi.domain.dto.*;
import com.mongodb.client.result.UpdateResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.*;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @description: mongo相关操作实现类
 * @author: xushaohua
 * @date: 2021-8-16
 */
@Service
@Slf4j
public class ImGroupMongoServiceImpl implements ImGroupMongoService {

    private static final String COLLECTION_IM_GROUP = "im_group";

    @Autowired
    private MongoTemplate mongoTemplate;

    @Override
    public void saveGroupInfo(ImGroup imGroup) {
        mongoTemplate.save(imGroup, COLLECTION_IM_GROUP);
    }

    @Override
    public ImGroup getGroupInfo(String groupId) {
        return mongoTemplate.findOne(Query.query(Criteria.where("groupId").is(groupId)), ImGroup.class);
    }

    @Override
    public List<GroupMember> getGroupMembersInfo(String groupId) {
        Query query = Query.query(Criteria.where("groupId").is(groupId)
                // .and("groupType").is(Constant.GROUP_TYPE.DOCTOR_TO_PATIENT)
        );
        // 只查询群成员字段
        query.fields().include("groupMembers").include("ownerInfo");
        ImGroup group = mongoTemplate.findOne(query, ImGroup.class);
        List<GroupMember> groupMembers = new ArrayList<>();
        if (group != null) {
            groupMembers.add(group.getOwnerInfo());
            List<GroupMember> members = group.getGroupMembers();
            //为了防止出现只有医助的私聊群member为空异常，经同意于8.6日修改
//            groupMembers.addAll(members);
            if(!CollectionUtils.isEmpty(members)){
                groupMembers.addAll(members);
            }
            /*if (!CollectionUtils.isEmpty(members)) {
                List<GroupMember> list = members.stream().filter(i -> i.getDeleteFlag() == null || !i.getDeleteFlag()).collect(Collectors.toList());
                if (!CollectionUtils.isEmpty(list)) {
                    groupMembers.addAll(list);
                }
            }*/
        }
        return groupMembers;
    }

    @Override
    public String getGroupIdByOwnerAndPatient(Long owner, Long patientUserId) {
        ImGroup info = mongoTemplate.findOne(Query.query(Criteria.where("owner").is(owner)
                .and("groupBusinessId").is(String.valueOf(patientUserId))
                .and("groupType").is(Constant.GROUP_TYPE.DOCTOR_TO_PATIENT)), ImGroup.class);
        return info == null ? null : info.getGroupId();
    }
    @Override
    public ImGroup getGroupByOwnerAndBusinessIdAndType(Long owner, String groupBusinessId, int type) {
        ImGroup info = mongoTemplate.findOne(Query.query(Criteria.where("owner").is(owner)
                .and("deleteFlag").ne(Boolean.TRUE)
                .and("groupBusinessId").is(groupBusinessId).and("groupType").is(type)), ImGroup.class);
        return info;
    }


    @Override
    public CommonResponse<ImGroup> checkAddGroupMember(String groupId, Long userId, Integer userType) {
        ImGroup info = mongoTemplate.findOne(Query.query(Criteria.where("groupId").is(groupId)), ImGroup.class);
        if (info == null) {
            return CommonResponse.fail("群组不存在");
        }
        List<GroupMember> groupMembers = info.getGroupMembers();
        if (CollectionUtils.isEmpty(groupMembers)) {
            return CommonResponse.success(info);
        }
        List<GroupMember> members = groupMembers.stream()
                .filter(i -> i.getUserId().equals(userId) && i.getIdentityType().equals(userType)).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(members) && !members.get(0).getDeleteFlag()) {
            // 如果已存在 则提示
            return CommonResponse.fail("该成员已在群组");
        }
        return CommonResponse.success(info);
    }

    @Override
    public List<ImGroup> getAllOwnerGroups(Long owner) {
        // 过滤一层，筛选出没有
        Query query = Query.query(Criteria.where("owner").is(owner).and("groupType").is(Constant.GROUP_TYPE.DOCTOR_TO_PATIENT));
        return mongoTemplate.find(query, ImGroup.class);
    }

    @Override
    public List<ImGroup> getGroupsByBusinessIdAndBDid(Long businessId, Integer groupType ,Long assistantId) {
        Query query = Query.query(Criteria.where("groupBusinessId").is(String.valueOf(businessId)).and("groupType").is(groupType)
                .and("groupMembers").elemMatch(Criteria.where("identityType").is(Constant.IDENTITY_TYPE.BD)
                        .and("deleteFlag").is(Boolean.FALSE).and("userId").is(assistantId))
        );
        return mongoTemplate.find(query, ImGroup.class);
    }

    @Override
    public Set<String> getAllOwnerGroupIds(Long owner) {
        // 过滤一层，筛选出没有
        Query query = Query.query(Criteria.where("owner").is(owner).and("groupType").is(Constant.GROUP_TYPE.DOCTOR_TO_PATIENT));
        // 只查询id字段即可
        query.fields().include("groupId");
        List<ImGroup> groups = mongoTemplate.find(query, ImGroup.class);
        return CollectionUtils.isEmpty(groups) ? new HashSet<>()
                : groups.stream().map(ImGroup::getGroupId).collect(Collectors.toSet());
    }

    @Override
    public String getGroupId(Long owner, Long userId) {
        Query query = Query.query(Criteria.where("owner").is(owner).and("groupBusinessId")
                .is(String.valueOf(userId)).and("groupType").is(Constant.GROUP_TYPE.DOCTOR_TO_PATIENT));
        query.fields().include("groupId");
        ImGroup group = mongoTemplate.findOne(query, ImGroup.class);
        return group == null ? null : group.getGroupId();
    }

    @Override
    public String getPatientToPlatformGroupId(Long owner) {
        Query query = Query.query(Criteria.where("owner").is(owner).and("groupType").is(Constant.GROUP_TYPE.PATIENT_TO_PLATFORM))
                        .limit(1).with(Sort.by(Sort.Order.desc("createTime")));
        query.fields().include("groupId");
        ImGroup group = mongoTemplate.findOne(query, ImGroup.class);
        return group == null ? null : group.getGroupId();
    }

    @Override
    public List<MassGroupDTO> getMassGroupByOwnerId(Long owner) {
        Query query = Query.query(Criteria.where("owner").is(owner).and("groupType").is(Constant.GROUP_TYPE.DOCTOR_TO_PATIENT));
        query.fields().include("groupId");
        query.fields().include("groupMembers");
        query.fields().include("ownerInfo");

        return convertToMassGroupInfoDTO(mongoTemplate.find(query, ImGroup.class));
    }

    private List<MassGroupNewDTO> convertToMassGroupNewInfoDTO(List<ImGroup> imGroups) {
        List<MassGroupNewDTO> result = new ArrayList<>();
        imGroups.forEach(imGroup -> {
            MassGroupNewDTO massGroupDTO = new MassGroupNewDTO();
            massGroupDTO.setGroupId(imGroup.getGroupId());
            massGroupDTO.setPatientName(Optional.ofNullable(imGroup.getOwnerInfo()).map(GroupMember::getUsername).orElse(StringUtils.EMPTY));
            massGroupDTO.setUcPatientId(Optional.ofNullable(imGroup.getOwnerInfo()).map(GroupMember::getUserId).orElse(0L));
            massGroupDTO.setUcDoctorId(Optional.of(Long.valueOf(imGroup.getGroupBusinessId())).orElse(0L));
            result.add(massGroupDTO);
        });
        return result;
    }

    private List<MassGroupDTO> convertToMassGroupInfoDTO(List<ImGroup> imGroups) {
        List<MassGroupDTO> result = new ArrayList<>();
        imGroups.forEach(imGroup -> {
            List<GroupMember> groupMembers = imGroup.getGroupMembers();
            if (CollUtil.isNotEmpty(groupMembers)) {
                Map<Integer, GroupMember> groupMemberMap = imGroup.getGroupMembers().stream().collect(Collectors.toMap(GroupMember::getIdentityType, y -> y, (v1, v2) -> v1));
                MassGroupDTO massGroupDTO = new MassGroupDTO();
                massGroupDTO.setGroupId(imGroup.getGroupId());
                massGroupDTO.setDoctorName(Optional.ofNullable(imGroup.getOwnerInfo()).map(GroupMember::getUsername).orElse(StringUtils.EMPTY));
                massGroupDTO.setPatientName(Optional.ofNullable(groupMemberMap.get(UserTypeEnum.PATIENT.getValue())).map(GroupMember::getUsername).orElse(StringUtils.EMPTY));
                result.add(massGroupDTO);
            }
        });
        return result;
    }

    @Override
    public List<MassGroupDTO> getMassGroupByOwnerIdAndPatientIdList(List<MassGroupInfoDTO> massGroupInfoDTOList) {
        List<MassGroupDTO> result = new ArrayList<>();
        massGroupInfoDTOList.forEach(massGroupInfoDTO -> {
            List<String> ucPatientIdList = massGroupInfoDTO.getUcPatientIdList().stream().map(String::valueOf).collect(Collectors.toList());
            Query query = Query.query(Criteria.where("owner").is(massGroupInfoDTO.getUcDoctorId()).and("groupBusinessId")
                    .in(ucPatientIdList).and("groupType").is(Constant.GROUP_TYPE.DOCTOR_TO_PATIENT));
            query.fields().include("groupId");
            query.fields().include("groupMembers");
            query.fields().include("ownerInfo");

            result.addAll(convertToMassGroupInfoDTO(mongoTemplate.find(query, ImGroup.class)));
        });
        return result;
    }

    @Override
    public void removeAssistantOff(Set<String> groupIds, Long assistantId) {
        log.info("批量删除医助开始: removeAssistantOff: groupIds.size={}, assistantId={}", groupIds.size(), assistantId);

        Query query = new Query();
        query.addCriteria(Criteria.where("groupId").in(groupIds));
        query.addCriteria(Criteria.where("groupMembers").elemMatch(Criteria.where("identityType")
                .is(Constant.IDENTITY_TYPE.BD).and("userId").is(assistantId)));
        UpdateResult result  =  mongoTemplate.updateMulti(query
                , new Update()
                        .set("groupMembers.$.deleteTime", new Date())
                        .set("groupMembers.$.deleteFlag", true), ImGroup.class);

        log.info("批量删除医助结束：removeAssistantOff result: matchedCount={}, modifiedCount={}"
                , result.getMatchedCount(), result.getModifiedCount());
    }

    @Override
    public void updateAssistantsStatusDelete(List<String> updateGroupIds, Long assistantId) {
        log.info("批量更新医助开始: updateAssistantsStatusDelete: assistantId={}, updateGroupIds.size={}"
                , assistantId, updateGroupIds.size());
        Query query = new Query();
        query.addCriteria(Criteria.where("groupId").in(updateGroupIds));
        query.addCriteria(Criteria.where("groupMembers").elemMatch(Criteria.where("identityType").is(Constant.IDENTITY_TYPE.BD).and("userId").is(assistantId)));
        UpdateResult result  =  mongoTemplate.updateMulti(query
                , new Update().set("groupMembers.$.joinTime", new Date())
                        .set("groupMembers.$.deleteTime", null)
                        .set("groupMembers.$.deleteFlag", false), ImGroup.class);
        log.info("updateAssistantsStatusDelete result: matchedCount={}, modifiedCount={}"
                , result.getMatchedCount(), result.getModifiedCount());
    }

    @Override
    public void addAssistantsOn(List<String> addGroupIds, GroupMember member) {
        log.info("新增医生助理及其信息到群组开始: addAssistantsOn: assistantDTO={}, addGroupIds.size={}"
                , member, addGroupIds.size());
        // 新增医生助理及其信息到群组
        Query query = Query.query(Criteria.where("groupId").in(addGroupIds));
        Update update = new Update().push("groupMembers", member);
        UpdateResult result = mongoTemplate.updateMulti(query, update, ImGroup.class);
        log.info("新增医生助理及其信息到群组结束: addAssistantsOn result: matchedCount={}, modifiedCount={}"
                , result.getMatchedCount(), result.getModifiedCount());
    }

    @Override
    public List<ImGroup> getGroupInfos(List<String> groupIds, Integer groupType) {
        if (CollectionUtils.isEmpty(groupIds)) {
            return new ArrayList<>();
        }
        Query query = Query.query(Criteria.where("groupId").in(groupIds));
        if (groupType != null) {
            query.addCriteria(Criteria.where("groupType").is(groupType));
        }
        // 不查询群成员信息
        // query.fields().exclude("groupMembers");
        return mongoTemplate.find(query, ImGroup.class);
    }

    @Override
    public List<ImGroup> getLatestGuideGroupList(){
        LocalDateTime now = LocalDateTime.now().minusMonths(3);
        Date date = Date.from(now.atZone(ZoneId.systemDefault()).toInstant());
        Query query = Query.query(Criteria.where("groupType").in(Constant.GROUP_TYPE.PATIENT_TO_PLATFORM).and("createTime").gt(date));
        return mongoTemplate.find(query, ImGroup.class);
    }


    @Override
    public String getPatientIdByGroupId(String groupId) {
        Query query = Query.query(Criteria.where("groupId").is(groupId).and("groupType").is(Constant.GROUP_TYPE.DOCTOR_TO_PATIENT));
        // 只查询患者id一个字段
        query.fields().include("groupBusinessId");
        ImGroup group = mongoTemplate.findOne(query, ImGroup.class);
        return group == null ? null : group.getGroupBusinessId();
    }

    @Override
    public void updateGroup(String newGroupId, String tempGroupId) {
        mongoTemplate.updateFirst(Query.query(Criteria.where("groupId").is(tempGroupId)),
                new Update().set("groupId", newGroupId), ImGroup.class);
    }

    @Override
    public void removeGroup(String tempGroupId) {
        mongoTemplate.remove(Query.query(Criteria.where("groupId").is(tempGroupId)), ImGroup.class);
    }

    @Override
    public void updateEmUser(EmUserDTO user) {
        // 更新医患群
        updatePatientDoctorGroupInfo(user);

        // 更新患者医助群
        updatePatientDaGroupInfo(user);
    }

    private void updatePatientDaGroupInfo(EmUserDTO user) {
        Query query = Query.query(Criteria.where("owner").is(user.getUserId())
                .and("groupType").is(CommonConstant.GROUP_PATIENT_DA));
        List<ImGroup> groups = mongoTemplate.find(query, ImGroup.class);
        if (CollUtil.isEmpty(groups)) {
            return;
        }
        for (ImGroup group : groups) {
            log.info("同步更新患者医助群患者信息，参数：{}, 群组信息：{}", user, group);
            Update update = new Update();
            update.set("updateTime", new Date());
            if (StringUtils.isNotEmpty(user.getHeadUrl())) {
                update.set("ownerInfo.headUrl", user.getHeadUrl());
            }
            if (StringUtils.isNotEmpty(user.getUsername())) {
                String newGroupName = user.getUsername() + "的患者医助群聊";
                update.set("ownerInfo.username", user.getUsername());
                update.set("groupName", newGroupName).set("description", newGroupName);
            }
            UpdateResult result = mongoTemplate.updateFirst(Query.query(Criteria.where("groupId")
                    .is(group.getGroupId())), update, ImGroup.class);
            log.info("updateEmUser result updatePatientDaGroupInfo: matchedCount={}, modifiedCount={}"
                    , result.getMatchedCount(), result.getModifiedCount());
        }
    }

    private void updatePatientDoctorGroupInfo(EmUserDTO user) {
        // 更新医患群信息
        Query query = Query.query(Criteria.where("groupBusinessId").is(user.getUserId().toString())
                .and("groupType").is(CommonConstant.GROUP_DOCTOR_PATIENT));
        List<ImGroup> groups = mongoTemplate.find(query, ImGroup.class);
        log.info("同步更新医患群患者信息，参数：{},更新群组数量：{},群组信息：{}", user, groups.size(), groups);
        if (!CollectionUtils.isEmpty(groups)) {
            for (ImGroup group : groups) {
                Update update = new Update();
                update.set("updateTime", new Date());
                if (StringUtils.isNotEmpty(user.getHeadUrl())) {
                    update.set("groupMembers.$.headUrl", user.getHeadUrl());
                }
                if (StringUtils.isNotEmpty(user.getUsername())) {
                    String newGroupName = group.getGroupName().split("-")[0] + "-" + user.getUsername();
                    String newDescription = newGroupName + "的医患群聊";
                    update.set("groupMembers.$.username", user.getUsername());
                    update.set("groupName", newGroupName).set("description", newDescription);
                }
                UpdateResult result = mongoTemplate.updateFirst(Query.query(Criteria.where("groupId").is(group.getGroupId())
                        .and("groupMembers.identityType").is(CommonConstant.GROUP_DOCTOR_PATIENT)), update, ImGroup.class);
                log.info("updateEmUser result: matchedCount={}, modifiedCount={}"
                        , result.getMatchedCount(), result.getModifiedCount());
            }
        }
    }

    @Override
    public void updateTeamName(ImGroup info) {
        if (Objects.nonNull(info.getGroupId()) && Objects.nonNull(info.getGroupId())){
            mongoTemplate.updateFirst(new Query().addCriteria(Criteria.where("groupId").is(info.getGroupId()))
                    , new Update().set("groupName", info.getGroupName()), ImGroup.class);
        }
    }

    @Override
    public void addGroupMember(GroupMemberDTO dto, ImGroup info) {
        GroupMember groupMember = BeanMapper.map(dto, GroupMember.class);
        List<GroupMember> groupMembers = info.getGroupMembers();
        if (CollectionUtils.isEmpty(groupMembers)) {
            mongoTemplate.updateFirst(new Query().addCriteria(Criteria.where("groupId").is(dto.getGroupId()))
                    , new Update().push("groupMembers", groupMember), ImGroup.class);
        }else {
            List<GroupMember> members = groupMembers.stream().filter(i -> i.getUserId().equals(dto.getUserId())
                    && i.getIdentityType().equals(dto.getIdentityType())).collect(Collectors.toList());
            if (CollectionUtils.isEmpty(members)) {
                // 未匹配到该成员  直接list后面添加即可
                mongoTemplate.updateFirst(new Query().addCriteria(Criteria.where("groupId").is(dto.getGroupId()))
                        , new Update().push("groupMembers", groupMember), ImGroup.class);
            }else {
                if (members.get(0).getDeleteFlag()) {
                    // 被删除 则更新删除状态、加入时间、删除时间
                    mongoTemplate.updateFirst(new Query().addCriteria(Criteria.where("groupId").is(dto.getGroupId())
                                    .and("groupMembers").elemMatch(Criteria.where("identityType").is(dto.getIdentityType()).and("userId").is(dto.getUserId()))
                            )
                            , new Update().set("groupMembers.$.joinTime", new Date())
                                    .set("groupMembers.$.deleteTime", null)
                                    .set("groupMembers.$.deleteFlag", false), ImGroup.class);
                }
            }
        }

    }

    @Override
    public void removeGroupMember(String groupId, Long userId, Integer userType) {
        Query query = Query.query(new Criteria()
                .andOperator(Criteria.where("groupId").is(groupId)
                        , Criteria.where("groupMembers")
                                .elemMatch(Criteria.where("userId").is(userId).and("identityType").is(userType))));

        Update update = new Update().set("groupMembers.$.deleteFlag", true)
                .set("groupMembers.$.deleteTime", new Date())
                .set("groupMembers.$.groupRole",Constant.GROUP_ROLE.MEMBER);
        UpdateResult result = mongoTemplate.updateFirst(query, update, ImGroup.class);
        log.info("removeGroupMember result: matchedCount={}, modifiedCount={}"
                , result.getMatchedCount(), result.getModifiedCount());
    }


    @Override
    public void batchRemoveGroupMember(String groupId, List<Long> userIdList, Integer userType) {
        Query query = Query.query(new Criteria()
                .andOperator(Criteria.where("groupId").is(groupId)
                        , Criteria.where("groupMembers")
                                .elemMatch(Criteria.where("userId").in(userIdList).and("identityType").is(userType))));

        Update update = new Update().set("groupMembers.$.deleteFlag", true)
                .set("groupMembers.$.deleteTime", new Date());
        UpdateResult result = mongoTemplate.updateFirst(query, update, ImGroup.class);
        log.info("removeGroupMember result: matchedCount={}, modifiedCount={}"
                , result.getMatchedCount(), result.getModifiedCount());
    }

    @Override
    public void updateBlockSendFlag(String groupId, Long userId, boolean blockSendFlag) {
        UpdateResult result = mongoTemplate.updateFirst(Query.query(Criteria.where("groupId").is(groupId)
                        .and("groupMembers.userId").is(userId))
                , new Update().set("groupMembers.$.blockSendFlag", blockSendFlag), ImGroup.class);
        log.info("updateBlockSendFlag result: blockSendFlag={}, matchedCount={}, modifiedCount={}",
                blockSendFlag, result.getMatchedCount(), result.getModifiedCount());
    }

    @Override
    public void initUpdateBlockSendFlag(String groupId, Long userId, boolean blockSendFlag) {
        mongoTemplate.updateFirst(Query.query(Criteria.where("groupId").is(groupId).and("groupMembers.userId").is(userId))
                , new Update().set("groupMembers.$.blockSendFlag", blockSendFlag), ImGroup.class);
    }

    @Override
    public void updateBlockJoinFlag(String groupId, Long userId, boolean blockJoinFlag) {
        Query query = Query.query(Criteria.where("groupId").is(groupId));
        Update update = new Update();
        if (blockJoinFlag) {
            query.addCriteria(Criteria.where("groupMembers.userId").is(userId));
            update.set("groupMembers.$.deleteFlag", true).push("blockJoinList", userId);
        } else {
            update.pull("blockJoinList", userId);
        }
        UpdateResult result = mongoTemplate.updateFirst(query, update, ImGroup.class);
        log.info("updateBlockJoinFlag result: blockSendFlag={}, matchedCount={}, modifiedCount={}",
                blockJoinFlag, result.getMatchedCount(), result.getModifiedCount());
    }

    @Override
    public ImGroup getGroupByOwnerAndGroupType(Long owner, Integer groupType) {
        // 增加了 limit 的条件，提升查询速度
        Criteria criteria = Criteria.where("owner").is(owner)
                .and("groupType").is(groupType)
                .and("deleteFlag").is(Boolean.FALSE);
        return mongoTemplate.findOne(Query.query(criteria).limit(1), ImGroup.class);
    }

    @Override
    public ImGroup getGroupByGroupId(String groupId) {
        ImGroup info = mongoTemplate.findOne(Query.query(
                Criteria.where("groupId").is(groupId)
                        .and("deleteFlag").ne(Boolean.TRUE)), ImGroup.class);
        return info;
    }
    @Override
    public List<ImGroup> getGroupByGroupIdList(Collection<String> groupIdList) {
        List<ImGroup> info = mongoTemplate.find(Query.query(
                Criteria.where("groupId").in(groupIdList)
                        .and("deleteFlag").is(Boolean.FALSE)), ImGroup.class);
        return info;
    }

    @Override
    public List<ImGroup> getGroupByGroupIds(Collection<String> groupIds) {
        List<ImGroup> info = mongoTemplate.find(Query.query(
                Criteria.where("groupId").in(groupIds)), ImGroup.class);
        return info;
    }

    @Override
    public List<ImGroup> getSimpleGroupInfos(Collection<String> groupIds) {
        if (CollectionUtils.isEmpty(groupIds)) {
            return new ArrayList<>();
        }
        Query query = Query.query(Criteria.where("groupId").in(groupIds));
        query.fields().include("groupId");
        query.fields().include("owner");
        query.fields().include("groupBusinessId");
        query.fields().include("groupType");
        return mongoTemplate.find(query, ImGroup.class);
    }

    @Override
    public ImGroup getGroupByGroupIdIgnoreLogicDelete(String groupId) {
        ImGroup info = mongoTemplate.findOne(Query.query(
                Criteria.where("groupId").is(groupId)), ImGroup.class);
        return info;
    }

    @Override
    public boolean getMemberJoinFlag(String groupId, Long userId, Integer identityType) {
        ImGroup info = mongoTemplate.findOne(Query.query(Criteria.where("groupId").is(groupId)), ImGroup.class);
        if (info != null) {
            if (info.getOwner().equals(userId) && info.getOwnerInfo().getIdentityType().equals(identityType)) {
                return true;
            }
            // 匹配userId 类型，未删除
            return info.getGroupMembers().stream().anyMatch(i -> i.getUserId().equals(userId)
                    && i.getIdentityType().equals(identityType) && !i.getDeleteFlag());
        }
        return false;
    }

    @Override
    public void updateGroupMembers(String groupId, List<GroupMember> newMembers) {
        UpdateResult result = mongoTemplate.updateFirst(Query.query(Criteria.where("groupId").is(groupId))
                , new Update().set("groupMembers", newMembers), ImGroup.class);
        log.info("updateGroupMembers result: matchedCount={}, modifiedCount={}", result.getMatchedCount(), result.getModifiedCount());
    }

    @Override
    public boolean logicDeleteGroup(String groupId) {
        Query query = Query.query(Criteria.where("groupId").is(groupId));
        Update update = new Update();
        update.set("deleteFlag", Boolean.TRUE);
        UpdateResult updateResult = mongoTemplate.updateFirst(query, update, ImGroup.class, COLLECTION_IM_GROUP);
        log.info("logicDeleteGroup result: matchedCount={}, modifiedCount={}", updateResult.getMatchedCount(), updateResult.getModifiedCount());
        return updateResult.getModifiedCount() > 0;
    }


    @Override
    public void setAdminByGroupId(String groupId, Integer eventType, Long adminUcId) {
        Ensure.that(groupId).isNotNull().orThrowBusinessException("群组id不能为空");
        ImGroup group = this.getGroupByGroupId(groupId);
        if (group == null) {
            log.error("getOwnerAndAdminByGroupId:根据groupId:{}查询不到群信息", groupId);
            return;
        }
        List<GroupMember> groupMembers = group.getGroupMembers();
        if (!CollectionUtils.isEmpty(groupMembers)) {
            //设置或取消管理员
            if (Objects.equals(eventType, Constant.GROUP_EVENT_TYPE.ADD_ADMIN)){
                groupMembers.forEach(groupMember ->{
                    if (Objects.equals(groupMember.getUserId(), adminUcId)){
                        groupMember.setGroupRole(Constant.GROUP_ROLE.ADMIN);
                    }
                });
            }else {
                groupMembers.forEach(groupMember ->{
                    if (Objects.equals(groupMember.getUserId(), adminUcId)){
                        groupMember.setGroupRole(Constant.GROUP_ROLE.MEMBER);
                    }
                });
            }
        }
        updateGroupMembers(groupId, groupMembers);
    }


    @Override
    public List<GroupMember> getOwnerAndAdminByGroupId(String groupId) {
        Ensure.that(groupId).isNotNull().orThrowBusinessException("群组id不能为空");
        List<GroupMember> targets = new ArrayList<>();
        ImGroup group = this.getGroupByGroupId(groupId);
        if (group == null) {
            log.error("getOwnerAndAdminByGroupId:根据groupId:{}查询不到群信息", groupId);
            return targets;
        }
        GroupMember ownerInfo = group.getOwnerInfo();
        if (ownerInfo != null) {
            targets.add(ownerInfo);
        }
        List<GroupMember> groupMembers = group.getGroupMembers();
        if (!CollectionUtils.isEmpty(groupMembers)) {
            List<GroupMember> admins = groupMembers.stream()
                    .filter(groupMember -> Constant.GROUP_ROLE.ADMIN == groupMember.getGroupRole() && groupMember.getDeleteFlag() == false)
                    .collect(Collectors.toList());
            targets.addAll(admins);
        }
        return targets;
    }

    @Override
    public boolean isJoinSameDoctorPatientGroup(Long ucPatientId, Long otherId, Integer userType) {
        ImGroup group = null;
        if (UserTypeEnum.DOCTOR.getValue().equals(userType)) {
            group = mongoTemplate.findOne(Query.query(
                    Criteria.where("owner").is(otherId)
                            .and("groupType").is(Constant.GROUP_TYPE.DOCTOR_TO_PATIENT)
                            .and("groupBusinessId").is(String.valueOf(ucPatientId))
                    ), ImGroup.class);
        }else if (UserTypeEnum.ASSISTANT.getValue().equals(userType)){
            group = mongoTemplate.findOne(Query.query(
                    Criteria.where("groupMembers").elemMatch(Criteria.where("identityType").is(userType)
                                                                .and("deleteFlag").is(Boolean.FALSE)
                                                                .and("userId").is(otherId))
                            .and("groupType").is(Constant.GROUP_TYPE.DOCTOR_TO_PATIENT)
                            .and("groupBusinessId").is(String.valueOf(ucPatientId))
                    ), ImGroup.class);
        }
        return group != null;
    }

    @Override
    public ImGroup getPatientDaGroupInfo(Long patientId) {
        // 类型为患者和医助的群组
        return mongoTemplate.findOne(Query.query(Criteria.where("groupType").is(Constant.GROUP_TYPE.PATIENT_TO_DA).and("owner").is(patientId)), ImGroup.class);
    }

    @Override
    public ImGroup getPrivateGroupByGroupId(Long owner, String groupId) {
        return mongoTemplate.findOne(Query.query(Criteria.where("groupId").is(groupId)
                .and("owner").is(owner).and("groupType").is(Constant.GROUP_TYPE.PATIENT_TO_DA)), ImGroup.class);
    }

    @Override
    public ImGroup getPrivateGroupByGroupIdReal(String groupId) {
        return mongoTemplate.findOne(Query.query(Criteria.where("groupId").is(groupId)), ImGroup.class);
    }

    @Override
    public List<ImGroup> getGroupByTypeAndCreateTime(Integer groupType,Date createTime) {
        return mongoTemplate.find(Query.query(Criteria.where("groupType").is(groupType)
                .and("groupMembers").elemMatch(Criteria.where("identityType").in(Constant.IDENTITY_TYPE.BD, Constant.IDENTITY_TYPE.DH).and("deleteFlag").is(Boolean.FALSE))
                .and("createTime").lt(createTime)
                .and("deleteFlag").ne(Boolean.TRUE)
                ), ImGroup.class);
       // return mongoTemplate.find(Query.query(Criteria.where("groupType").is(groupType)),ImGroup.class);
    }

    @Override
    public List<ImGroup> getAllHistoryPrivateGroup() {
        return mongoTemplate.find(Query.query(Criteria.where("groupType").is(Constant.GROUP_TYPE.PATIENT_TO_DA).and("groupBusinessId").is("null")), ImGroup.class);
    }

    @Override
    public List<ImGroup> getAllPrivateGroup() {
        return mongoTemplate.find(Query.query(Criteria.where("groupType").is(Constant.GROUP_TYPE.PATIENT_TO_DA)), ImGroup.class);
    }

    @Override
    public List<MassGroupNewDTO> batchGetPrivateGroupByOwnerId(List<Long> ucUserIds) {
        Query query = Query.query(Criteria.where("owner").in(ucUserIds).and("groupType").is(CommonConstant.GROUP_PATIENT_DA));
        query.fields().include("groupId");
        query.fields().include("groupBusinessId");
        query.fields().include("ownerInfo");
        return convertToMassGroupNewInfoDTO(mongoTemplate.find(query, ImGroup.class));
    }

    @Override
    public List<MassGroupNewDTO> batchGetPatientGuideByOwnerId(List<Long> ucUserIds) {
        Query query = Query.query(Criteria.where("owner").in(ucUserIds).and("groupType").is(ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue()));
        query.fields().include("groupId");
        query.fields().include("groupBusinessId");
        query.fields().include("ownerInfo");
        return convertToMassGroupNewInfoDTO(mongoTemplate.find(query, ImGroup.class));
    }

    @Override
    public List<MassGroupNewDTO> batchGetPrivateGroupByBusinessId(Long ucDoctorId) {
        Query query = Query.query(Criteria.where("groupBusinessId").is(ucDoctorId.toString()).and("groupType").is(CommonConstant.GROUP_PATIENT_DA));
        query.fields().include("groupId");
        query.fields().include("groupBusinessId");
        query.fields().include("ownerInfo");
        return convertToMassGroupNewInfoDTO(mongoTemplate.find(query, ImGroup.class));
    }

    @Override
    public List<MassGroupNewDTO> getPrivateGroupByOwnerId(Long ucPatientId, Long ucDoctorId) {
        Query query = Query.query(Criteria.where("owner").is(ucPatientId)
                .and("groupBusinessId").is(ucDoctorId.toString())
                .and("groupType").is(CommonConstant.GROUP_PATIENT_DA));
        query.fields().include("groupId");
        query.fields().include("groupBusinessId");
        query.fields().include("ownerInfo");
        return convertToMassGroupNewInfoDTO(mongoTemplate.find(query, ImGroup.class));
    }

    @Override
    public boolean updatePrivateGroupBusinessId(String groupId, String groupBusinessId, String groupName, String description) {
        log.info("处理历史私聊群数据, groupId:{}, groupBusinessId:{}", groupId, groupBusinessId);
        UpdateResult updateResult = mongoTemplate.updateFirst(Query.query(Criteria.where("groupId").is(groupId)),
                new Update().set("groupBusinessId", groupBusinessId)
                            .set("updateTime", new Date())
                            .set("groupName", groupName)
                            .set("description", description), ImGroup.class);
        log.info("updatePrivateGroupBusinessId result: matchedCount={}, modifiedCount={}", updateResult.getMatchedCount(), updateResult.getModifiedCount());
        return updateResult.getModifiedCount() > 0;
    }

    @Override
    public List<ImGroup> getGroupInfoByUcUserIds(BatchQueryGroupDTO queryGroupDTO) {
        Criteria criteria = new Criteria();
        Integer groupType = queryGroupDTO.getGroupType();
        Long ucDoctorId = queryGroupDTO.getUcDoctorId();
        Criteria guideGroupCriteria = Criteria.where("owner").is(Objects.isNull(queryGroupDTO.getUcPatientId()) ? "" : queryGroupDTO.getUcPatientId()).and("groupBusinessId").is("-1")
                .and("groupType").is(ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue());
        Criteria privateGroupCriteria = Criteria.where("owner").is(Objects.isNull(queryGroupDTO.getUcPatientId()) ? "" : queryGroupDTO.getUcPatientId())
                .and("groupType").is(ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());
        Criteria groupCriteria = Criteria.where("groupBusinessId").is(Objects.isNull(queryGroupDTO.getUcPatientId()) ? "" : String.valueOf(queryGroupDTO.getUcPatientId()))
                .and("groupType").is(ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());
        Criteria doctorGroupCriteria = Criteria.where("owner").is(queryGroupDTO.getUcDoctorId());
        if (Objects.nonNull(ucDoctorId)) {
            privateGroupCriteria.and("groupBusinessId").is(String.valueOf(ucDoctorId));
            groupCriteria.and("owner").is(ucDoctorId);
            doctorGroupCriteria.and("groupBusinessId").is(String.valueOf(queryGroupDTO.getUcDoctorId()));
        }

        if(Objects.nonNull(groupType)){
            criteria.and("groupType").is(groupType);
            if(Objects.equals(ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue(), groupType)){
                criteria.orOperator(groupCriteria);
            }else if(Objects.equals(ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue(), groupType)){
                criteria.orOperator(privateGroupCriteria);
            }else if(Objects.equals(ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue(), groupType)){
                criteria.orOperator(guideGroupCriteria);
            }else if (Objects.equals(ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue(),groupType)){
                criteria.orOperator(doctorGroupCriteria);
            }
        } else {
            if(Objects.isNull(ucDoctorId)){
                criteria.orOperator(guideGroupCriteria);
            } else {
                //群类型为空查询患者所有类型群聊
                criteria.orOperator(guideGroupCriteria, privateGroupCriteria, groupCriteria);
            }
        }
        Query query = Query.query(criteria);
        query.fields().include("groupId");
        query.fields().include("groupMembers");
        query.fields().include("ownerInfo");
        query.fields().include("groupName");
        query.fields().include("owner");
        query.fields().include("groupBusinessId");
        query.fields().include("groupType");
        return mongoTemplate.find(query, ImGroup.class);
    }

    @Override
    public ImGroup getUcDoctorIdByPrivateGroupId(String groupId) {
        Query query = Query.query(Criteria.where("groupId").is(groupId).and("groupType").is(CommonConstant.GROUP_PATIENT_DA));
        query.fields().include("groupBusinessId");
        query.fields().include("ownerInfo");
        return mongoTemplate.findOne(query, ImGroup.class);
    }

    @Override
    public List<ImGroup> getPrivateGroupDirtyData() {
        Query query = new Query(Criteria.where("groupType").is(CommonConstant.GROUP_PATIENT_DA).and("groupBusinessId").regex("^.{0,5}$")).limit(400);
        return mongoTemplate.find(query, ImGroup.class);
    }

    @Override
    public boolean updateGroupBusinessIdByGroupId(String groupId, String groupBusinessId) {
        log.info("处理私聊群数据, groupId:{}, groupBusinessId:{}", groupId, groupBusinessId);
        UpdateResult updateResult = mongoTemplate.updateFirst(Query.query(Criteria.where("groupId").is(groupId)),
                new Update().set("groupBusinessId", groupBusinessId)
                        .set("updateTime", new Date()), ImGroup.class);
        log.info("updateGroupBusinessIdByGroupId result: matchedCount={}, modifiedCount={}", updateResult.getMatchedCount(), updateResult.getModifiedCount());
        return updateResult.getModifiedCount() > 0;
    }

    @Override
    public boolean logicDeletePrivateGroup(String groupId, Long owner, String groupBusinessId) {
        Query query = Query.query(Criteria.where("groupId").is(groupId));
        Update update = new Update();
        update.set("groupId", String.format("-%s",groupId));
        update.set("owner", owner);
        update.set("deleteFlag", Boolean.TRUE);
        update.set("groupBusinessId", String.format("-%s",groupBusinessId));
        UpdateResult updateResult = mongoTemplate.updateFirst(query, update, ImGroup.class, COLLECTION_IM_GROUP);
        log.info("logicDeleteGroup result: matchedCount={}, modifiedCount={}", updateResult.getMatchedCount(), updateResult.getModifiedCount());
        return updateResult.getModifiedCount() > 0;
    }

    @Override
    public void updateOwner(String groupId, Long newOwner) {
        mongoTemplate.updateFirst(new Query().addCriteria(Criteria.where("groupId").is(groupId))
                , new Update().set("owner", newOwner), ImGroup.class);
    }

    @Override
    public void updateGroupId(String groupId, String newGroupId) {
        mongoTemplate.updateFirst(new Query().addCriteria(Criteria.where("groupId").is(groupId))
                , new Update().set("groupId", newGroupId), ImGroup.class);
    }

    @Override
    public List<ImGroup> getPatientGroupByUcPatientIds(Set<Long> ucPatientIds) {
        Query query = new Query();
        Criteria privateGroupCriteria = Criteria.where("owner").in(ucPatientIds)
                .and("groupType").is(ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue());

        Set<String> businessIds = ucPatientIds.stream().map(String::valueOf).collect(Collectors.toSet());
        Criteria groupCriteria = Criteria.where("groupBusinessId").in(businessIds)
                .and("groupType").is(ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue());

        Criteria guideGroupCriteria = Criteria.where("owner").in(ucPatientIds)
                .and("groupBusinessId").is("-1")
                .and("groupType").is(ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue());
        Criteria criteria = new Criteria().orOperator(privateGroupCriteria, groupCriteria, guideGroupCriteria);
        query.addCriteria(criteria);
        query.fields().include("groupId");
        query.fields().include("owner");
        query.fields().include("groupBusinessId");
        query.fields().include("groupType");
        return mongoTemplate.find(query, ImGroup.class);
    }

    @Override
    public void updateGroupMemberName(String groupId, Long ucUserId, String userName, Integer identityType) {
        if(ObjectUtil.hasEmpty(groupId, ucUserId, userName, identityType)){
            log.warn("updateGroupMemberName参数异常");
            return;
        }
        Update update = new Update();
        update.set("updateTime", new Date());
        update.set("groupMembers.$.username", userName);
        UpdateResult result = mongoTemplate.updateFirst(Query.query(Criteria.where("groupId").is(groupId)
                .and("groupMembers.identityType").is(identityType).and("groupMembers.userId").is(ucUserId)), update, ImGroup.class);
        log.info("updateEmUser result: matchedCount={}, modifiedCount={}", result.getMatchedCount(), result.getModifiedCount());
    }

    @Override
    public List<ImGroup> batchGetDoctorDaGroup(List<Long> ownerIds) {
        Query query = Query.query(Criteria.where("owner").in(ownerIds).and("groupType").is(Constant.GROUP_TYPE.DOCTOR_TO_DA).and("deleteFlag").is(Boolean.FALSE));
        query.fields().include("groupId");
        query.fields().include("ownerInfo");
        query.fields().include("groupMembers");
        query.fields().include("owner");
        return mongoTemplate.find(query, ImGroup.class);
    }

    @Override
    public List<ImGroup> batchQueryGroup(List<BatchQueryGroupDTO> queryGroups) {
        // 创建一个空的 Criteria 列表
        List<Criteria> criteriaList = new ArrayList<>();
        for (BatchQueryGroupDTO queryGroup : queryGroups) {
            Criteria criteria = Criteria.where("groupType").is(queryGroup.getGroupType());
            if(ObjectUtil.equals(queryGroup.getGroupType(), ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue())){
                criteria.and("owner").is(queryGroup.getUcDoctorId()).and("groupBusinessId").is(String.valueOf(queryGroup.getUcPatientId()));
            } else if(ObjectUtil.equals(queryGroup.getGroupType(), ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue())){
                criteria.and("owner").is(queryGroup.getUcPatientId()).and("groupBusinessId").is(String.valueOf(queryGroup.getUcDoctorId()));
            }
            criteriaList.add(criteria);
        }
        // 创建一个包含所有 Criteria 的 OR 查询条件
        Criteria orCriteria = new Criteria().orOperator(criteriaList.toArray(new Criteria[0]));
        Query query = Query.query(orCriteria);
        query.fields().include("groupId");
        query.fields().include("ownerInfo");
        query.fields().include("groupMembers");
        query.fields().include("groupType");
        query.fields().include("owner");
        query.fields().include("groupBusinessId");
        return mongoTemplate.find(query, ImGroup.class);
    }

    @Override
    public String getGroupId(String groupId) {
        Query query = Query.query(Criteria.where("groupId").is(groupId));
        query.fields().include("groupId");
        ImGroup group =  mongoTemplate.findOne(query, ImGroup.class);
        if(ObjectUtil.isNotNull(group)){
            return group.getGroupId();
        }
        return StrUtil.EMPTY;
    }

    @Override
    public List<ImGroup> getGroupByBatchQueryGroupDTOs(List<BatchQueryGroupDTO> queryGroupDTOS) {
        // 合并所有的查询条件
        List<Criteria> criteriaList = new ArrayList<>();
        for (BatchQueryGroupDTO queryGroupDTO : queryGroupDTOS) {
            Integer groupType = queryGroupDTO.getGroupType();
            Long ucDoctorId = queryGroupDTO.getUcDoctorId();
            Long ucPatientId = queryGroupDTO.getUcPatientId();

            //导诊群查询条件
            Criteria guideGroupCriteria = Criteria.where("owner")
                    .is(Objects.isNull(ucPatientId) ? "" : ucPatientId)
                    .and("groupBusinessId").is("-1");

            //患者私聊群查询条件
            Criteria privateGroupCriteria = Criteria.where("owner")
                    .is(Objects.isNull(ucPatientId) ? "" : ucPatientId);

            //三方群查询条件
            Criteria groupCriteria = Criteria.where("groupBusinessId")
                    .is(Objects.isNull(ucPatientId) ? "" : String.valueOf(ucPatientId));

            //医生私聊群查询条件
            Criteria doctorGroupCriteria = Criteria.where("owner")
                    .is(ucDoctorId);

            if (Objects.nonNull(ucDoctorId)) {
                privateGroupCriteria.and("groupBusinessId").is(String.valueOf(ucDoctorId));
                groupCriteria.and("owner").is(ucDoctorId);
                doctorGroupCriteria.and("groupBusinessId").is(String.valueOf(ucDoctorId));
            }

            Criteria criteria = new Criteria();
            if (ObjectUtil.isNotNull(groupType)) {
                criteria.and("groupType").is(groupType);
                if (Objects.equals(ImGroupTypeEnum.DOCTOR_PATIENT_GROUP.getValue(), groupType)) {
                    criteria.orOperator(groupCriteria);
                } else if (Objects.equals(ImGroupTypeEnum.PATIENT_PRIVATE_GROUP.getValue(), groupType)) {
                    criteria.orOperator(privateGroupCriteria);
                } else if (Objects.equals(ImGroupTypeEnum.PATIENT_MEDICAL_GUIDE_GROUP.getValue(), groupType)) {
                    criteria.orOperator(guideGroupCriteria);
                } else if (Objects.equals(ImGroupTypeEnum.DOCTOR_PRIVATE_GROUP.getValue(), groupType)) {
                    criteria.orOperator(doctorGroupCriteria);
                }
            } else {
                if (Objects.isNull(ucDoctorId)) {
                    criteria.orOperator(guideGroupCriteria);
                } else {
                    criteria.orOperator(guideGroupCriteria, privateGroupCriteria, groupCriteria);
                }
            }
            criteriaList.add(criteria);
        }
        // 合并多个 Criteria
        Criteria finalCriteria = new Criteria().orOperator(criteriaList.toArray(new Criteria[0]));

        // 构建查询
        Query query = Query.query(finalCriteria);
        query.fields().include("groupId");
        query.fields().include("groupMembers");
        query.fields().include("ownerInfo");
        query.fields().include("groupName");
        query.fields().include("owner");
        query.fields().include("groupBusinessId");
        query.fields().include("groupType");
        return mongoTemplate.find(query, ImGroup.class);
    }
}
