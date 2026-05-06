package com.chao.modules.sys.user.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chao.ability.encrypt.EncryptService;
import com.chao.ability.redis.constant.RedisConstant;
import com.chao.ability.redis.service.RedisService;
import com.chao.ability.jwt.JwtUtils;
import com.chao.api.api.ApiError;
import com.chao.api.api.enums.Digit;
import com.chao.api.exception.ServiceException;
import com.chao.modules.captcha.service.CaptchaService;
import com.chao.modules.sys.role.dto.SaveRolesDTO;
import com.chao.modules.sys.role.entity.SysRole;
import com.chao.modules.sys.role.enums.RoleState;
import com.chao.modules.sys.role.enums.RoleType;
import com.chao.modules.sys.role.service.SysUserRoleService;
import com.chao.modules.sys.user.dto.SysUserLoginDTO;
import com.chao.modules.sys.user.dto.SysUserLoginResDTO;
import com.chao.modules.sys.user.entity.SysUser;
import com.chao.modules.sys.user.entity.SysUserBind;
import com.chao.modules.sys.user.enums.UserState;
import com.chao.modules.sys.user.mapper.SysUserMapper;
import com.chao.modules.sys.user.service.SysUserBindService;
import com.chao.modules.sys.user.service.SysUserService;
import com.chao.utils.BeanMapper;
import com.chao.utils.StringUtils;
import com.chao.utils.passwd.PassHandler;
import com.chao.utils.passwd.PassInfo;
import com.chao.utils.user.UserUtils;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * @Author 超chao
 * @Description 用户业务实现类
 * @Date 2025/2/5/周三 9:19
 * @Version 1.0
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {
    @Autowired
    private SysUserMapper baseMapper;
    @Autowired
    private SysUserRoleService userRoleService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private EncryptService encryptService;
    @Autowired
    private CaptchaService captchaService;
    @Autowired
    private SysUserBindService sysUserBindService;
    @Override
    public SysUserLoginResDTO login(String encryptData, Integer accountType) {
        JSONObject jsonObject = encryptService.decryptToObject(encryptData);
        String userName = jsonObject.getString("username");
        String password = jsonObject.getString("password");
        String captchaKey = jsonObject.getString("captchaKey");
        String captchaValue = jsonObject.getString("captchaValue");
        if (StrUtil.isBlank(captchaKey) || StrUtil.isBlank(captchaValue)){
            throw new ServiceException(ApiError.ERROR_10020025);
        }

        if (StrUtil.isBlank(userName) || StrUtil.isBlank(password)){
            throw new ServiceException(ApiError.ERROR_10020020);
        }

        // 校验图形验证码
        captchaService.checkCaptcha(captchaKey, captchaValue);

        SysUser user = this.getUserByUserName(userName, accountType);
        return this.checkAndLogin(user, password, true);
    }

    @Override
    public SysUserLoginResDTO login(SysUserLoginDTO reqDTO, Integer accountType) {
        // 校验图形验证码
        captchaService.checkCaptcha(reqDTO.getCaptchaKey(), reqDTO.getCaptcha());

        SysUser user = this.getUserByUserName(reqDTO.getUserName(), accountType);
        return this.checkAndLogin(user, reqDTO.getPassword(), true);
    }

    @Override
    public SysUser getUserByUserName(String userName,Integer accountType) {
        return baseMapper.getAccountUser(userName,accountType);
    }

    @Override
    public SysUserLoginResDTO loginByThird(String loginType, String openId, String nickName, String avatar) {
        Long userId = sysUserBindService.findBind(loginType, openId);
        // 不存在，创建新的用户
        if (userId == null) {
            // 随机产生数据
            SysUserLoginResDTO dto = this.saveAndLogin(
                    null,
                    nickName,
                    null,
                    null,
                    avatar,
                    null);
            // 绑定
            SysUserBind bind = new SysUserBind();
            bind.setLoginType(loginType);
            bind.setUserId(dto.getId());
            bind.setOpenId(openId);
            sysUserBindService.save(bind);
            return dto;
        }
        // 校验用户状态&密码并获取会话
        SysUser user = this.getById(userId);
        return this.checkAndLogin(user, null, false);
    }

    @Override
    public SysUserLoginResDTO checkAndLogin(SysUser user, String password, Boolean requirePassword) {
        if (user == null) {
            // 用户不存在
            throw new ServiceException(ApiError.ERROR_10020004);
        }

        //查看是否被禁用
        if (!user.getState().equals(UserState.NORMAL.getState())) {
            // 账号被禁用
            throw new ServiceException(ApiError.ERROR_10020010);
        }

        // 是否需要密码（PC 或者 mobile）
        if (requirePassword) {
            if (StrUtil.isBlank(user.getPassword()) || StrUtil.isBlank(password) || !PassHandler.checkPass(password, user.getPassword())) {
                throw new ServiceException(ApiError.ERROR_10020003);
            }

        }

        return this.setToken(user,true);
    }

    @Override
    public SysUserLoginResDTO setToken(SysUser sysUser, Boolean isResetToken) {
        long expire = JwtUtils.EXPIRE_TIME;

        String key = RedisConstant.USER_NAME_KEY + sysUser.getId().toString();

        SysUserLoginResDTO respDTO = new SysUserLoginResDTO();
        BeanMapper.copy(sysUser,respDTO);
        respDTO.setIsHavePassword(!StrUtil.isBlank(sysUser.getPassword()));
        // 角色
        SysRole sysRole = userRoleService.userRole(respDTO.getId());
        respDTO.setRole(sysRole.getId());
        respDTO.setRoleType(sysRole.getRoleType());

        // 检查角色状态
        if (!sysRole.getRoleState().equals(RoleState.NORMAL.getValue())){
            throw new ServiceException(ApiError.ERROR_10040003);
        }
        // 超级管理员
        if (sysRole.getId().equals(RoleType.ROLE_SUPER_ADMIN.getType())){
            respDTO.setPermissions(List.of("*"));

        } else {
            //权限表，用于前端控制按钮
            List<String> permissions = userRoleService.findUserPermission(sysUser.getId());
            respDTO.setPermissions(permissions);
        }

        if (isResetToken){
            // 根据用户生成Token
            String token = JwtUtils.sign(sysUser.getId());
            respDTO.setToken(token);
        } else {
            // 从缓存获取token
            respDTO.setToken(UserUtils.getToken());
            expire = redisService.getExpire(key);
        }

        // 保存到 redis
        redisService.set(key, JSONUtil.toJsonStr(respDTO), expire);
        return respDTO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SysUserLoginResDTO saveAndLogin(String userName, String nickName, String role, String mobile, String avatar, String password) {
        // 保存用户
        SysUser user = new SysUser();
        long userId = IdWorker.getId();
        // 指定用户ID的
        user.setId(userId);
        user.setNickName(StrUtil.isBlank(nickName) ? "用户" + RandomStringUtils.randomAlphabetic(Digit.SIX.getDigit()) : nickName);
        user.setUserName(StrUtil.isBlank(userName) ? RandomStringUtils.randomAlphabetic(Digit.ELEVEN.getDigit()) : userName);
        user.setMobile(mobile);
        user.setAvatar(avatar);
        user.setState(UserState.NORMAL.getState());

        if (!StrUtil.isBlank(password)){
            PassInfo passInfo = PassHandler.buildPassword(password);
            user.setPassword(passInfo.getPassword());
        }
        // 保存用户
        this.save(user);

        // 保存角色
        SaveRolesDTO saveRoles = new SaveRolesDTO();

        if (!StrUtil.isBlank(role)) {
            saveRoles.setRoleId(role);
        } else {
            // 默认普通用户
            saveRoles.setRoleId(RoleType.ROLE_USER.getType());
        }

        saveRoles.setUserId(userId);
        // 保存角色
        userRoleService.saveUserRole(saveRoles);

        return this.setToken(user,true);
    }

    @Override
    public void logout(Long userId) {
        String key = StringUtils.appendKey(RedisConstant.USER_NAME_KEY,userId.toString());
        redisService.del(key);
    }

}
