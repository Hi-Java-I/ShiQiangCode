package com.naiterui.ehp.bs.cms.modules.sys.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.drstrong.health.common.enums.YesNoEnum;
import com.drstrong.health.common.utils.MobileUtil;
import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.naiterui.common.redis.RedisUtil;
import com.naiterui.ehp.bs.cms.common.constants.CacheConstants;
import com.naiterui.ehp.bs.cms.common.exception.BusinessException;
import com.naiterui.ehp.bs.cms.common.utils.Constant;
import com.naiterui.ehp.bs.cms.common.utils.PageVO;
import com.naiterui.ehp.bs.cms.common.utils.RedisKeysUtils;
import com.naiterui.ehp.bs.cms.common.vo.PageParamsVO;
import com.naiterui.ehp.bs.cms.modules.security.exception.AuthenticationException;
import com.naiterui.ehp.bs.cms.modules.security.feign.UaaFeignPlusClient;
import com.naiterui.ehp.bs.cms.modules.security.utils.UserUtils;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Dept;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Menu;
import com.naiterui.ehp.bs.cms.modules.sys.entity.Role;
import com.naiterui.ehp.bs.cms.modules.sys.entity.User;
import com.naiterui.ehp.bs.cms.modules.sys.mapper.MenuMapper;
import com.naiterui.ehp.bs.cms.modules.sys.mapper.UserMapper;
import com.naiterui.ehp.bs.cms.modules.sys.service.IDeptService;
import com.naiterui.ehp.bs.cms.modules.sys.service.IRoleService;
import com.naiterui.ehp.bs.cms.modules.sys.service.IUserRoleService;
import com.naiterui.ehp.bs.cms.modules.sys.service.IUserService;
import com.naiterui.ehp.bs.cms.modules.sys.service.code.MailCodeCacheManager;
import com.naiterui.ehp.bs.cms.modules.sys.service.code.MobileCodeCacheManager;
import com.naiterui.ehp.bs.cms.modules.sys.utils.EmailUtil;
import com.naiterui.ehp.bs.cms.modules.sys.vo.UpdatePasswordResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 系统用户
 */
@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    @Autowired
    private IRoleService roleService;
    @Autowired
    private IDeptService deptService;
    @Autowired
    private IUserRoleService userRoleService;
    @Autowired
    private MenuMapper menuMapper;
    @Autowired
    private MailCodeCacheManager mailCodeCacheManager;
    @Autowired
    private MobileCodeCacheManager mobileCodeCacheManager;
    @Autowired
    private EmailUtil emailUtil;
    @Autowired
    private UaaFeignPlusClient uaaFeignPlusClient;

    @Resource
    RedisKeysUtils redisKeysUtils;

    @Override
    public List<Long> queryAllMenuId(Long userId) {
        return this.baseMapper.queryAllMenuId(userId);
    }

    @Override
    public User getById(Serializable id) {
        User user = super.getById(id);
        // 获取用户所属的角色列表
        List<Long> roleIdList = this.userRoleService.queryRoleIdList(user.getId());
        user.setRoleIdList(roleIdList);
        user.setPassword(null);
        return user;
    }

    @Override
    public PageVO<User> queryPage(PageParamsVO pageParamsVO, User user) {
        QueryWrapper<User> entityWrapper = pageParamsVO.getEntityWrapper(user);
        IPage<User> page = this.page(pageParamsVO.getPage(), entityWrapper);
        page.getRecords().forEach(sysUserEntity -> {
            Dept dept = this.deptService.getById(sysUserEntity.getDeptId());
            if (dept != null) {
                sysUserEntity.setDeptName(dept.getName());
                sysUserEntity.setPassword(null);
            }
        });
        return PageVO.toPageVo(page);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean save(User user) {
        if (!MobileUtil.isMobileNum(user.getMobile().trim())) {
            throw new AuthenticationException("非法的手机号电话号码");
        }

        user.setPassword(UserUtils.encodePassword(user.getPassword()));
        user.setLastPasswordResetDate(new Date());
        boolean save = super.save(user);
        // 保存用户与角色关系
        this.userRoleService.saveOrUpdate(user.getId(), user.getRoleIdList());
        return save;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
//    @CacheEvict(value = { CacheConstants.USER }, key = "#user.username", allEntries = true)
    public void update(User user) throws BusinessException {
        Preconditions.checkNotNull(user.getId(), "用户ID不能为null");
        if (UserUtils.getUser().getId() != Constant.SUPER_ADMIN) {
            if (user.getId() == Constant.SUPER_ADMIN) {
                throw new AuthenticationException("您当前权限不够！");
            }
        }
        if (!MobileUtil.isMobileNum(user.getMobile().trim())) {
            throw new AuthenticationException("非法的手机号电话号码");
        }

        String password = user.getPassword();
        if (StringUtils.isNotBlank(password)) {
            user.setPassword(UserUtils.encodePassword(password));
            user.setLastPasswordResetDate(new Date());
        }
        super.updateById(user);
        Long deptId = user.getDeptId();
        roleService.checkRole(deptId, user.getRoleIdList());
        // 保存用户与角色关系
        this.userRoleService.saveOrUpdate(user.getId(), user.getRoleIdList());

        if(!YesNoEnum.isYes(user.getStatus()) || StrUtil.isNotEmpty(user.getPassword())){
            uaaFeignPlusClient.internalLogoutById(user.getId());
        }
        // 通过自定义的操作类删除 key,因为CacheEvict注解会执行 keys 命令导致 redis cpu 飙升
        redisKeysUtils.deleteKeysAsync(Sets.newHashSet(CacheConstants.USER));
    }

    @Override
    public void infoUpdate(User user) throws BusinessException {
        Preconditions.checkNotNull(user.getId(), "用户ID不能为null");
        if (UserUtils.getUser().getId() != Constant.SUPER_ADMIN) {
            if (user.getId() == Constant.SUPER_ADMIN) {
                throw new AuthenticationException("您当前权限不够！");
            }
        }

        saveOrUpdate(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
//    @CacheEvict(value = CacheConstants.USER, key = "#user.username", allEntries = true)
    public UpdatePasswordResponse updatePassword(User user, String password, String newPassword, String code) throws BusinessException {
        UpdatePasswordResponse updatePasswordResponse = new UpdatePasswordResponse();
        if (Boolean.FALSE.equals(mobileCodeCacheManager.getVerify(user.getId()))) {
            throw new BusinessException("身份验证已过期，请重新登陆");
        }

        if (!UserUtils.equalsPassword(user.getPassword(), password)) {
            throw new BusinessException("原密码不正确，请检查后重新输入");
        }

        String redisKey = CacheConstants.USER_UPDATE_PAWD + user.getId();
        String encodePassword = UserUtils.encodePassword(newPassword);
        Long length = RedisUtil.listOps().llen(redisKey);
        if (length == null || length <= 0) {
            RedisUtil.listOps().lpush(redisKey, user.getPassword());
        }
        long endIndex = length == null || length <= 1 ? 0 : length - 1;
        List<String> historyPwd = RedisUtil.listOps().lrange(redisKey, 0, endIndex);
        if (CollectionUtils.isNotEmpty(historyPwd)) {
            for (String pwd : historyPwd) {
                if (UserUtils.equalsPassword(pwd, newPassword)) {
                    throw new BusinessException("系统检测到您近期使用过该密码，为了您的账户安全，请重新设置!");
                }
            }
        }

        user.setPassword(encodePassword);
        user.setLastPasswordResetDate(new Date());
        super.updateById(user);

        //大于五次，只保留最近五次密码校验
        RedisUtil.listOps().lpush(redisKey, encodePassword);
        if (endIndex >= 4) {
            RedisUtil.listOps().rpop(redisKey);
        }

        // 通过自定义的操作类删除 key,因为CacheEvict注解会执行 keys 命令导致 redis cpu 飙升
        redisKeysUtils.deleteKeysAsync(Sets.newHashSet(CacheConstants.USER));
        return updatePasswordResponse;
    }

    @Override
    @Cacheable(value = CacheConstants.PERMISSION_CACHE_PREFIX, key = "#userId")
    public Set<String> getPermission(Long userId) {
        User user = this.getById(userId);

        List<String> permissionList = this.baseMapper.queryAllPerms(user.getRoleIdList().contains(Constant.SUPER_ADMIN) ? null : userId);

        List<Menu> menus = this.menuMapper.queryHiddenList(1);
        List<String> collect = menus.stream().map(Menu::getPerms).collect(Collectors.toList());
        permissionList.addAll(collect);

        // 用户权限列表
        Set<String> permissionSet = new HashSet<>();

        permissionList.stream()
                      .filter(perms -> !StringUtils.isBlank(perms))
                      .map(perms -> Arrays.asList(perms.trim().split(",")))
                      .forEach(permissionSet::addAll);
        return permissionSet;
    }

    @Override
    public User loadUserByUsername(String username) throws BusinessException {
        log.info("用户登陆，查询用户信息 username:{}", username);
        if (StringUtils.isBlank(username)) {
            throw new UsernameNotFoundException("用户名为空");
        }
        // 查询用户信息
        User user = this.baseMapper.findByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在");
        }
        // 获取用户所属的角色列表
        List<Long> roleIdList = this.userRoleService.queryRoleIdList(user.getId());
        user.setRoleIdList(roleIdList);

        if (roleIdList.isEmpty()) {
            throw new BusinessException("您没有权限登陆系统,请联系管理员！");
        }

        Dept dept = this.deptService.getById(user.getDeptId());
        user.setDeptName(dept.getName());

        List<Role> roles = this.roleService.selectBatchIds(roleIdList);
        user.setRoles(roles);

        Set<String> permission = this.getPermission(user.getId());
        user.setPermissions(permission);
        return user;
    }

    @Override
    public List<User> userList(List<Long> list) {
        if (org.springframework.util.CollectionUtils.isEmpty(list)) {
            return Lists.newArrayList();
        }
        List<User> userList = this.listByIds(list);
        userList.forEach(user -> user.setPassword(null));
        return userList;
    }

    @Value("${strong.email.cms.updatePwd.subject:更换密码通知}")
    private String mailCodeSubject;

    @Value("${strong.email.cms.updatePwd.content:您的验证码为 %s}")
    private String mailCodeContent;

    @Override
    public void sendValidateMail(User user) throws BusinessException {
        if (CharSequenceUtil.isEmpty(user.getEmail())) {
            throw new BusinessException(8000010, "未绑定邮箱，请优先绑定邮箱");
        }
        String code = mailCodeCacheManager.getRandomCode();
        emailUtil.sendEnclosureEmail(Collections.singletonList(user.getEmail()), mailCodeSubject, String.format(mailCodeContent, code));
        mailCodeCacheManager.setCaptcha(user.getId(),  code);
    }

    @Override
    public void passwordPre(User user, String code) throws BusinessException {

        if (Boolean.FALSE.equals(mobileCodeCacheManager.verify(user.getId(), code))) {

            throw new BusinessException(8000012, "验证码校验错误");

        }
//        if (Boolean.FALSE.equals(mailCodeCacheManager.verify(user.getId(), code))) {
//            throw new BusinessException(8000012, "验证码校验错误");
//        } else {
//            mailCodeCacheManager.setVerify(user.getId());
//        }
    }


    @Override
//    @CacheEvict(value = { CacheConstants.USER, CacheConstants.USER_MENU_LIST, CacheConstants.PERMISSION_CACHE_PREFIX }, allEntries = true)
    public boolean removeByIds(Collection<? extends Serializable> idList) {
        boolean flag = super.removeByIds(idList);
        // 通过自定义的操作类删除 key,因为CacheEvict注解会执行 keys 命令导致 redis cpu 飙升
        redisKeysUtils.deleteKeysAsync(Sets.newHashSet(CacheConstants.USER, CacheConstants.USER_MENU_LIST, CacheConstants.PERMISSION_CACHE_PREFIX));
        return flag;
    }

    @Override
    public void internalLogoutById(List<Long> idList){
        for (Long id : idList) {
            uaaFeignPlusClient.internalLogoutById(id);
        }
    }
}
