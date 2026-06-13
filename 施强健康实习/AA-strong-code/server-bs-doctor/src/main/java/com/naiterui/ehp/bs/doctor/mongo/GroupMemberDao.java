package com.naiterui.ehp.bs.doctor.mongo;

import com.naiterui.ehp.bp.bo.im.group.GroupMembers;
import com.naiterui.ehp.bp.constants.GroupMemberContant;
import com.naiterui.ehp.bs.doctor.dao.mongo.MongoBaseDao;
import com.naiterui.ehp.bs.doctor.domain.GroupMember;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @Auther: lw
 * @Date: 2020/8/25
 * @Description:
 */
@Repository
public class GroupMemberDao extends MongoBaseDao {

    /**
     * 消息记录的collectionName
     */
    private static final String COLLECTION_NAME_GROUP = "m_group_member";


    /**
     * mongodb template
     */
    @Autowired
    @Qualifier("imMongoTemplate")
    protected MongoTemplate mongoTemplate;



    /**
     * 群组添加或移除代表
     * @param doctorId
     */
    public void updateGroupMember(Long doctorId,  com.naiterui.ehp.bs.doctor.domain.GroupMembers authorizeAssistantInfo, Boolean isAuthorize, Boolean modify){
        //不是修改（修改是针对于cms医生管理上传医代绑定关系时先删除再添加）
        if(!modify){
            if(isAuthorize){
                Update update = new Update();
                Query find = new Query(Criteria.where("members.mType").is(GroupMemberContant.MEMBER_DOCTOR_TYPE).and("members.mId").is(doctorId));
                List<GroupMember> groupMembers = mongoTemplate.find(find, GroupMember.class, COLLECTION_NAME_GROUP);
                groupMembers.forEach(g-> {
                    List<GroupMembers> asList = g.getMembers().stream().filter(m -> GroupMemberContant.MEMBER_ASSISTANT_TYPE.equals(m.getMType())).collect(Collectors.toList());
                    if (CollectionUtils.isNotEmpty(asList)) {
                        asList.forEach(as -> {
                            update.pull("members",as);
                            mongoTemplate.updateFirst(new Query(Criteria.where("groupId").is(g.getGroupId())), update, GroupMember.class, COLLECTION_NAME_GROUP);
                        });
                    }
                });
                update.push("members", authorizeAssistantInfo);
                mongoTemplate.updateMulti(find, update, GroupMember.class,COLLECTION_NAME_GROUP);
            }else {
                Update update = new Update();
                Query find = new Query(Criteria.where("members.mType").is(GroupMemberContant.MEMBER_DOCTOR_TYPE).and("members.mId").is(doctorId));
                List<GroupMember> groupMembers = mongoTemplate.find(find, GroupMember.class, COLLECTION_NAME_GROUP);
                groupMembers.forEach(g-> {
                    List<GroupMembers> asList = g.getMembers().stream().filter(m -> GroupMemberContant.MEMBER_ASSISTANT_TYPE.equals(m.getMType())).collect(Collectors.toList());
                    if (CollectionUtils.isNotEmpty(asList)) {
                        asList.forEach(as -> {
                            update.pull("members",as);
                            mongoTemplate.updateFirst(new Query(Criteria.where("groupId").is(g.getGroupId())), update, GroupMember.class, COLLECTION_NAME_GROUP);
                        });
                    }
                });
            }  
        }else if(modify){
            Update updatePull = new Update();
            Query find = new Query(Criteria.where("members.mType").is(GroupMemberContant.MEMBER_DOCTOR_TYPE).and("members.mId").is(doctorId));
            List<GroupMember> groupMembers = mongoTemplate.find(find, GroupMember.class, COLLECTION_NAME_GROUP);
            groupMembers.forEach(g->{
                List<GroupMembers> asList = g.getMembers().stream().filter(m -> GroupMemberContant.MEMBER_ASSISTANT_TYPE.equals(m.getMType())).collect(Collectors.toList());
                if(CollectionUtils.isNotEmpty(asList)){
                    asList.forEach(as->{
                        updatePull.pull("members",as);
                        mongoTemplate.updateFirst(new Query(Criteria.where("groupId").is(g.getGroupId())),updatePull,GroupMember.class,COLLECTION_NAME_GROUP);
                    });
                }
            });
            Update updatePush = new Update();
            updatePush.push("members", authorizeAssistantInfo);
            Query query = new Query(Criteria.where("members.mType").is(GroupMemberContant.MEMBER_DOCTOR_TYPE).and("members.mId").is(doctorId));
            mongoTemplate.updateMulti(query, updatePush, GroupMember.class,COLLECTION_NAME_GROUP);
        }
       
    }

    @Override
    protected MongoTemplate getMongoTemplate() {
        return null;
    }
}