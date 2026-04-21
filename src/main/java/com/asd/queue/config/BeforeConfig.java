package com.asd.queue.config;

import com.asd.queue.utils.MD5AuthUtils;
import com.typesafe.config.Config;
import com.typesafe.config.ConfigFactory;
import io.jooby.Context;
import io.jooby.Route;
import io.jooby.StatusCode;
import io.jooby.Value;

import javax.annotation.Nonnull;

/**
 * @author zhanqi
 * @since 2023/12/18 9:10
 */
public class BeforeConfig implements Route.Before{
    private Config config = ConfigFactory.load();

    @Override
    public void apply(@Nonnull Context ctx) {
        String requestPath = ctx.getRequestPath();
        if (isPublicPath(requestPath)) {
            return;
        }

        String auth;
        try {
            Value val = ctx.header("auth");
            auth= val.value();
        }catch (Exception e){
            auth="";
        }
        if(!MD5AuthUtils.getMd5Hash().contains(auth)){
            ctx.sendError(new RuntimeException("鉴权失败"), StatusCode.UNAUTHORIZED);
            return;
        }

    }

    private boolean isPublicPath(String requestPath) {
        if (requestPath == null || requestPath.trim().isEmpty()) {
            return false;
        }
        if ("/".equals(requestPath) || "/index".equals(requestPath) || requestPath.startsWith("/assets/")) {
            return true;
        }

        String[] excludes = config.getString("exclude.path").split(",");
        for (String raw : excludes) {
            String exclude = raw.trim();
            if (exclude.isEmpty()) {
                continue;
            }
            if (exclude.equals(requestPath)) {
                return true;
            }
            if (exclude.endsWith("/*")) {
                String prefix = exclude.substring(0, exclude.length() - 1);
                if (requestPath.startsWith(prefix)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Nonnull
    @Override
    public Route.Before then(@Nonnull Route.Before next) {
        return Route.Before.super.then(next);
    }

    @Nonnull
    @Override
    public Route.Handler then(@Nonnull Route.Handler next) {
        return Route.Before.super.then(next);
    }
}
