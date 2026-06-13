package com.drstrong.health.user.service.activity;

import com.drstrong.health.common.model.PageResult;
import com.drstrong.health.common.vo.user.ActivityItemBusinessVO;
import com.drstrong.health.user.dto.request.activity.ActivityProjectPatientBatchQueryRequest;
import com.drstrong.health.user.dto.request.activity.ActivityProjectPatientGroupQueryRequest;
import com.drstrong.health.user.vo.DiagnosisGroupVO;
import com.drstrong.health.user.vo.activity.ActivityProjectDoctorPatientInfoVO;
import com.drstrong.health.user.vo.activity.ActivityProjectGroupInfoVO;
import com.drstrong.health.user.vo.activity.ActivityProjectPatientGroupDetailVO;
import com.drstrong.health.user.vo.activity.ActivityProjectPatientGroupSimpleVO;

import java.util.List;
import java.util.Map;

/**
 * @ClassName ObservationActivityGroupService
 * @Description
 * @Author xuchenkang
 * @Date 2025/3/13 9:50
 */
public interface IActivityProjectPatientGroupService {

    List<ActivityProjectPatientGroupSimpleVO> getPatientGroupPost(ActivityProjectPatientGroupQueryRequest queryDTO);

    Long savePatientGroup(ActivityProjectPatientGroupSimpleVO saveSimple);

    PageResult<ActivityProjectGroupInfoVO> searchGroup(String name, String projectCode, Integer pageNum, Integer pageSize);

    PageResult<ActivityProjectDoctorPatientInfoVO> searchPatientGroup(Long activityGroupId, String name, Integer getBadFlag, Integer status, Integer pageNum, Integer pageSize, String diagnosisGroupCode, Long doctorId);

    /**
     * 根据id查询入组信息
     * @param id
     * @return
     */
    ActivityProjectPatientGroupSimpleVO getPatienGroupById(Long id);

    /**
     * 根据医患批量查询入组信息
     * @param queryDTO
     * @return
     */
    List<ActivityProjectPatientGroupSimpleVO> getPatientGroupBatchPost(ActivityProjectPatientBatchQueryRequest queryDTO);

    ActivityItemBusinessVO getBusinessByPatientGroupId(Long id);

    Map<Long, Integer> getPatientCountsByGroupIdsAndDoctorIds(List<Long> groupIds, List<Long> ucDoctorIds);

    ActivityProjectPatientGroupDetailVO getJoinPatientGroupValue(Long id, Long ucDoctorId, Long ucPatientId);

    List<DiagnosisGroupVO> getDiagnosisGroup(String projectCode);

    String initBusinessJoinTime(Integer updateFlag);

}
