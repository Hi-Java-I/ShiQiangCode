package com.drstrong.health.user.controller;

import com.drstrong.health.common.model.Result;
import com.drstrong.health.user.api.DrDepartmentFacade;
import com.drstrong.health.user.service.doctor.IDrDepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * @author liping
 * @since 2022/4/29
 */
@RestController
@RequestMapping("/department")
public class DrDepartmentController implements DrDepartmentFacade {

    @Autowired
    private IDrDepartmentService drDepartmentService;

    @Override
    public Result<String> selectNameById(Integer id) {
        return Result.success(drDepartmentService.getNameById(id));
    }

    @Override
    public Result<Map<Long, String>> selectNameMapByIdList(List<Long> idList) {
        return Result.success(drDepartmentService.selectNameMapByIdList(idList));
    }
}
