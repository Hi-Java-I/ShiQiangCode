package cn.strong.letao.work.task.facade;

import cn.strong.common.base.Result;
import cn.strong.common.exception.ParamValiateException;
import cn.strong.leke.common.utils.StringUtils;
import cn.strong.letao.work.task.entity.TaskInfo;
import cn.strong.letao.work.order.model.request.task.TaskAuthInfo;
import cn.strong.letao.work.order.model.request.update.UpdateWorkInfoReq;
import cn.strong.letao.work.order.model.response.healthResponse.WorkOrderInfoRespDto;
import cn.strong.letao.work.task.dao.TaskInfoDao;
import cn.strong.letao.work.task.utils.ConvertUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * @ClassName: WorkOrderUpdateFacade
 * @Description:
 * @Author: yaofeng
 * @create: 2023-03-27 14:09
 **/
@Component
public class WorkTaskUpdateFacade {

    @Autowired
    private TaskInfoDao taskInfoDao;

    private WorkOrderInfoRespDto checkNecessaryData(UpdateWorkInfoReq data, TaskAuthInfo info) {
        if (Objects.isNull(data) || Objects.isNull(data.getTaskId()) || Objects.isNull(info)) {
            throw new ParamValiateException("参数异常");
        }
        WorkOrderInfoRespDto dto = taskInfoDao.queryById(data.getTaskId());
        if (Objects.isNull(dto)) {
            throw new ParamValiateException("未查询到数据");
        }
        return dto;
    }

    private void updateById(WorkOrderInfoRespDto dto) {
        TaskInfo info = ConvertUtils.sourceToTarget(dto, TaskInfo.class);
        taskInfoDao.updateById(info);
    }

    @Transactional
    public Result updateTitle(UpdateWorkInfoReq data, TaskAuthInfo info) {
        WorkOrderInfoRespDto infoRespDto = this.checkNecessaryData(data, info);
        if (StringUtils.isNotEmpty(data.getTitle())) {
            infoRespDto.setTitle(data.getTitle());
            this.updateById(infoRespDto);
            return Result.ok();
        }
        return Result.error("更新标题失败");
    }

    public Result updatePriority(UpdateWorkInfoReq data, TaskAuthInfo info) {
        WorkOrderInfoRespDto respDto = this.checkNecessaryData(data, info);
        if (Objects.nonNull(data.getPriority())) {
            respDto.setPriority(data.getPriority());
            this.updateById(respDto);
            return Result.ok();
        }
        return Result.error("更新优先级失败");
    }

    public Result updateDateTime(UpdateWorkInfoReq data, TaskAuthInfo info) {
        WorkOrderInfoRespDto respDto = this.checkNecessaryData(data, info);
        this.checkDate(data, respDto);
        if (Objects.nonNull(data.getCompleteTime())) {
            respDto.setCompleteTime(data.getCompleteTime());
        }
        if (Objects.nonNull(data.getStartTime())) {
            respDto.setStartTime(data.getStartTime());
        }
        this.updateById(respDto);
        return Result.ok();
    }

    private void checkDate(UpdateWorkInfoReq data, WorkOrderInfoRespDto respDto) {
        LocalDateTime startTimeBase = respDto.getStartTime();
        LocalDateTime completeTimeBase = respDto.getCompleteTime();
        if (Objects.isNull(data.getStartTime()) && Objects.isNull(data.getCompleteTime())) {
            throw new ParamValiateException("参数异常");
        }
        if (Objects.nonNull(data.getStartTime()) && Objects.nonNull(data.getCompleteTime())) {
            if (data.getStartTime().isAfter(data.getCompleteTime())) {
                throw new ParamValiateException("开始时间不能晚于完成时间");
            }
        }
        if (Objects.nonNull(data.getStartTime()) && Objects.isNull(data.getCompleteTime())) {//更新开始时间
            if (data.getStartTime().isAfter(completeTimeBase)) {
                throw new ParamValiateException("开始时间不能晚于系统已有完成时间");
            }
        }
        if (Objects.nonNull(data.getCompleteTime()) && Objects.isNull(data.getStartTime())) {//更新完成时间
            if (data.getCompleteTime().isBefore(startTimeBase)) {
                throw new ParamValiateException("完成时间不能早于系统已有开始时间");
            }
        }
    }

    public Result updateRemark(UpdateWorkInfoReq data, TaskAuthInfo info) {
        WorkOrderInfoRespDto respDto = this.checkNecessaryData(data, info);
        respDto.setRemark(data.getRemark());
        respDto.setExtraInfo(detailJsonData(respDto,data.getExtraInfo()));
        this.updateById(respDto);
        return Result.ok();
    }


    public Result updateParent(UpdateWorkInfoReq data, TaskAuthInfo info) {
        WorkOrderInfoRespDto respDto = this.checkNecessaryData(data, info);
        if (Objects.isNull(data.getParentId())) {
            throw new ParamValiateException("父任务id不能为空");
        }
        WorkOrderInfoRespDto parentData = taskInfoDao.queryById(data.getParentId());
        if (Objects.isNull(parentData)) {
            return Result.error("父任务不存在");
        }
        respDto.setParentId(data.getParentId());
        this.updateById(respDto);
        return Result.ok();
    }

    public Result updateWhole(UpdateWorkInfoReq data, TaskAuthInfo info) {
        WorkOrderInfoRespDto respDto = this.checkNecessaryData(data, info);
        this.checkDate(data, respDto);
        //校验标题
        if (StringUtils.isNotEmpty(data.getTitle())) {
            respDto.setTitle(data.getTitle());
        }
        //校验优先级
        if (Objects.nonNull(data.getPriority())) {
            respDto.setPriority(data.getPriority());
        }
        //校验时间
        if (Objects.nonNull(data.getCompleteTime())) {
            respDto.setCompleteTime(data.getCompleteTime());
        }
        if (Objects.nonNull(data.getStartTime())) {
            respDto.setStartTime(data.getStartTime());
        }
        //校验父任务
        if (Objects.nonNull(data.getParentId())) {
            WorkOrderInfoRespDto parentData = taskInfoDao.queryById(data.getParentId());
            if (Objects.isNull(parentData)) {
                return Result.error("父任务不存在");
            } else {
                respDto.setParentId(data.getParentId());
            }
        }
        //校验备注和附件 可以为空
        respDto.setRemark(data.getRemark());
        respDto.setExtraInfo(detailJsonData(respDto,data.getExtraInfo()));
        this.updateById(respDto);
        return Result.ok();
    }

    public String detailJsonData(WorkOrderInfoRespDto respDto, List<UpdateWorkInfoReq.MessageContent> messages){
        if (StringUtils.isEmpty(respDto.getExtraInfo())){
            return JSON.toJSONString(messages);
        }
        JSONObject jsonObject = JSON.parseObject(respDto.getExtraInfo());
        jsonObject.put("messages",messages);
        return JSON.toJSONString(jsonObject);
    }
}
