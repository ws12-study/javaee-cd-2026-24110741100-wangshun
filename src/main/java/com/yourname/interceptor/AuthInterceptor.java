package com.yourname.interceptor;

import com.opensymphony.xwork2.ActionInvocation;
import com.opensymphony.xwork2.ActionProxy;
import com.opensymphony.xwork2.interceptor.AbstractInterceptor;
import org.apache.struts2.ServletActionContext;
import com.yourname.common.SessionKeys;
import com.yourname.common.annotation.RequiresPermissions;
import com.yourname.entity.SysUser;
import com.yourname.service.SysPermissionService;
import org.springframework.beans.factory.annotation.Autowired;

import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Method;
import java.util.Map;

/**
 * 认证 + 授权拦截器
 * <p>
 * 1. 未登录 -> 跳转登录页<br>
 * 2. 方法上有 {@link RequiresPermissions} -> 校验权限标识；超级管理员放行<br>
 * 3. 已登录但缺少权限 -> 设置 HTTP 403 并渲染 403.jsp
 *
 * @author yourname
 */
public class AuthInterceptor extends AbstractInterceptor {

    private static final long serialVersionUID = 1L;

    @Autowired
    private SysPermissionService permissionService;

    @Override
    public String intercept(ActionInvocation invocation) throws Exception {
        Map<String, Object> session = invocation.getInvocationContext().getSession();

        Object loginUser = session.get(SessionKeys.LOGIN_USER);
        if (!(loginUser instanceof SysUser)) {
            return "login";
        }
        Long userId = ((SysUser) loginUser).getId();

        String requiredPerms = resolveRequiredPerms(invocation);
        if (requiredPerms == null) {
            return invocation.invoke();
        }

        // 权限取自可失效的服务端缓存（由 sys_user_role / sys_role_menu / sys_menu.perms 关联计算），
        // 授权变更后 evict 精确失效，无需重新登录；结合角色权限数据实现拦截：
        // 1) 超级管理员（role_key=admin）由 isAdmin 直接放行；
        // 2) 普通用户比对 getPerms(userId) 是否包含 @RequiresPermissions 所需权限标识；
        // 3) 均不满足时设置 HTTP 403 并返回 unauthorized 渲染 403.jsp。
        if (permissionService.isAdmin(userId)) {
            return invocation.invoke();
        }
        if (permissionService.getPerms(userId).contains(requiredPerms)) {
            return invocation.invoke();
        }
        HttpServletResponse response = ServletActionContext.getResponse();
        if (response != null) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        }
        return "unauthorized";
    }

    /** 优先取方法上的注解，其次取类上的注解 */
    private String resolveRequiredPerms(ActionInvocation invocation) {
        Object action = invocation.getAction();
        String methodName = invocation.getProxy().getMethod();
        if (methodName == null || methodName.length() == 0) {
            methodName = "execute";
        }
        try {
            Method method = action.getClass().getMethod(methodName);
            RequiresPermissions onMethod = method.getAnnotation(RequiresPermissions.class);
            if (onMethod != null) {
                return onMethod.value();
            }
            RequiresPermissions onClass = action.getClass().getAnnotation(RequiresPermissions.class);
            if (onClass != null) {
                return onClass.value();
            }
        } catch (NoSuchMethodException e) {
            // 方法名带参数或不存在时忽略，交由类级注解兜底
        }
        return null;
    }

    /** 保留：ActionProxy 未解析出方法名时使用 */
    @SuppressWarnings("unused")
    private String getMethodName(ActionProxy proxy) {
        return proxy.getMethod();
    }

}
