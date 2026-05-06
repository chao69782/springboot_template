package com.chao.ability.aspect;

import cn.hutool.core.util.StrUtil;
import com.chao.ability.anno.RequestLimit;
import com.chao.ability.redis.service.RedisService;
import com.chao.api.api.ApiError;
import com.chao.api.exception.ServiceException;
import com.chao.utils.StringUtils;
import com.chao.utils.user.UserUtils;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * @Author 超chao
 * @Description RequestLimitAspect
 * @Date 2025/11/11 周二 12:51
 * @Version 1.0
 */
@Aspect
@Component
public class RequestLimitAspect {
    @Autowired
    private RedisService redisService;
    private static final String REQUEST_URL = "reqLimit:";

    /**
     * 切入点
     */
    @Pointcut("@annotation(requestLimit)")
    public void pt(RequestLimit requestLimit) {
    }

    @Before(value = "pt(requestLimit)", argNames = "joinPoint,requestLimit")
    public void before(JoinPoint joinPoint, RequestLimit requestLimit){
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        assert attributes != null;
        HttpServletRequest request = attributes.getRequest();
        // 用户
        String userId = String.valueOf(UserUtils.getUserId());
        String url =  StringUtils.appendKey(request.getServletPath(),userId);
        String key = StringUtils.appendKey(REQUEST_URL,url);
        boolean exists = redisService.exists(key);
        if (exists) {
            if (StrUtil.isBlank(requestLimit.message())){
                throw new ServiceException(ApiError.ERROR_10010013);
            }else {
                String message = requestLimit.message();
                Integer code = ApiError.ERROR_10010013.getCode();
                throw new ServiceException(code,message);
            }
        }
        redisService.set(key,"1",requestLimit.time());
    }
}
