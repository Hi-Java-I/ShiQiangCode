package com.naiterui.ehp.bs.cms.modules.sys.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ReUtil;
import com.drstrong.health.mybatis.utils.DataDesensitizationUtils;
import com.naiterui.ehp.bs.cms.common.annotation.SysLog;
import com.naiterui.ehp.bs.cms.common.controller.AbstractController;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.ResponseEntity;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.security.security.JwtUser;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import com.naiterui.ehp.bs.cms.modules.sys.entity.User;
import com.naiterui.ehp.bs.cms.modules.sys.service.IUserService;
import com.naiterui.ehp.bs.cms.modules.sys.vo.UpdatePasswordResponse;
import com.naiterui.ehp.bs.cms.modules.sys.vo.UserVO;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 系统用户
 */
@Validated
@Api(tags = "用户管理")
@RestController
@RequestMapping("/sys/user")
@Slf4j
public class UserController extends AbstractController {

    @Autowired
    private IUserService userService;
    @Value("${mybatis-plugin.encrypt.encryptKey}")
    private String encryptKey;
    /**
     * 所有用户列表
     */
    @SysLog("获取用户列表")
    @GetMapping("/list")
    @PreAuthorize("hasPermission(authenticated,'sys:user:list')")
    public ResponseEntity<PageVO<UserVO>> list(PageParamsVO pageParamsVO, User user) {
        PageVO<User> page = this.userService.queryPage(pageParamsVO, user);
        List<UserVO> collect = page.getList().stream().map(x -> BeanUtil.toBean(x, UserVO.class)).collect(Collectors.toList());
        PageVO<UserVO> pageVO = new PageVO<UserVO>(collect,page.getTotalCount(),(int) page.getPageSize(),(int) page.getCurrPage());
        return ResponseEntity.ok(pageVO);
    }

    /**
     * 获取登录的用户信息
     */
    @SysLog("获取登录的用户信息")
    @GetMapping("/info")
    public ResponseEntity<JwtUser> info() {
        return ResponseEntity.ok(UserUtils.getUser());
    }

    /**
     * 用户信息
     */
    @SysLog("通过ID获取用户信息")
    @GetMapping("/info/{userId}")
    @PreAuthorize("hasPermission(authenticated,'sys:user:info')")
    public ResponseEntity<User> info(@PathVariable("userId") Long userId) {
        User user = this.userService.getById(userId);
        return ResponseEntity.ok(user);
    }

    /**
     * 修改登录用户密码
     */
    @SysLog("修改密码")
    @RequestMapping("/password")
    public ResponseEntity<UpdatePasswordResponse> password(@NotEmpty(message = "原密码不能为null") String password,
//                                   @Pattern(regexp = "^(?:(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9])(?=.*[^A-Za-z0-9]))(?=^[^\\u4e00-\\u9fa5]{0,}$).{8,20}$", message = "密码过于简单有被盗风险，请保证密码大于8位，并且由大小写字母、数字，特殊符号组成")
                                   @NotEmpty(message = "新密码不能为null") String newPassword,
                                    @RequestParam(value = "code", required = false, defaultValue = "") String code) throws BusinessException {
        // 更新密码
        User user = userService.loadUserByUsername(UserUtils.getUser().getUsername());
        password = DataDesensitizationUtils.decrypt(password, encryptKey);
        newPassword = DataDesensitizationUtils.decrypt(newPassword, encryptKey);

        if (!ReUtil.isMatch("^(?:(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9])(?=.*[^A-Za-z0-9]))(?=^[^\\u4e00-\\u9fa5]{0,}$).{8,20}$", newPassword)) {
            throw new BusinessException("密码过于简单有被盗风险，请保证密码大于8位，并且由大小写字母、数字，特殊符号组成");
        }
        UpdatePasswordResponse updatePasswordResponse = this.userService.updatePassword(user, password, newPassword, code);
        this.userService.internalLogoutById(Collections.singletonList(user.getId()));
        return ResponseEntity.ok(updatePasswordResponse);
    }

    @SysLog("修改密码")
    @RequestMapping("/passwordPre")
    public ResponseEntity<Void> passwordPre(@RequestParam(value = "code", required = false, defaultValue = "") String code) throws BusinessException {
        // 更新密码
        User user = userService.loadUserByUsername(UserUtils.getUser().getUsername());
        this.userService.passwordPre(user, code);
        return ResponseEntity.ok();
    }

    @RequestMapping("/sendValidateMail")
    public ResponseEntity sendValidateMail() throws BusinessException {
        // 更新密码
        User user = userService.loadUserByUsername(UserUtils.getUser().getUsername());

        this.userService.sendValidateMail(user);
        return ResponseEntity.ok();
    }


    /**
     * 保存用户
     */
    @SysLog("保存用户")
    @PostMapping("/save")
    @PreAuthorize("hasPermission(authenticated,'sys:user:save')")
    public ResponseEntity save(@Valid @RequestBody User user) {
        this.userService.save(user);
        return ResponseEntity.ok();
    }

    /**
     * 修改用户
     */
    @SysLog("修改用户")
    @PostMapping("/update")
    @PreAuthorize("hasPermission(authenticated,'sys:user:update')")
    public ResponseEntity update(@Valid @RequestBody User user) throws BusinessException {
        this.userService.update(user);
        return ResponseEntity.ok();
    }

    /**
     * 修改用户
     */
    @SysLog("修改用户-非校验")
    @PostMapping("/info/update")
    @PreAuthorize("hasPermission(authenticated,'sys:user:update')")
    public ResponseEntity infoUpdate(@RequestBody User user) throws BusinessException {

        User userLogin = userService.loadUserByUsername(UserUtils.getUser().getUsername());
        user.setId(userLogin.getId());
        this.userService.infoUpdate(user);
        return ResponseEntity.ok();
    }

    /**
     * 删除用户
     */
    @SysLog("删除用户")
    @PostMapping("/delete")
    @PreAuthorize("hasPermission(authenticated,'sys:user:delete')")
    public ResponseEntity delete(@RequestBody Long[] userIds) {
        if (ArrayUtils.contains(userIds, UserUtils.getUser().getId())) {
            return ResponseEntity.error("当前用户不能删除");
        }
        this.userService.removeByIds(Arrays.asList(userIds));
        this.userService.internalLogoutById(Arrays.asList(userIds));
        return ResponseEntity.ok();
    }
}
