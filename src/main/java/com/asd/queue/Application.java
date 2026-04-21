package com.asd.queue;

import com.asd.queue.config.BeforeConfig;
import com.asd.queue.config.StartRunnable;
import com.asd.queue.controller.ApiController;
import io.jooby.MediaType;
import io.jooby.StatusCode;
import io.jooby.json.GsonModule;

import java.io.InputStream;

import static io.jooby.Jooby.runApp;

/**
 * @author zhanqi
 * @since 2023/12/16 15:04
 */
public class Application {
    public static void main(String[] args) {
        runApp(args, app -> {
            app.assets("/", "public/login.html");
            app.assets("/index", "public/index.html");
            app.get("/assets/**", ctx -> {
                String requestPath = ctx.getRequestPath();
                String prefix = "/assets/";
                if (requestPath == null || !requestPath.startsWith(prefix)) {
                    ctx.send(StatusCode.NOT_FOUND);
                    return ctx;
                }

                String relativePath = requestPath.substring(prefix.length());
                if (relativePath.isEmpty()) {
                    ctx.send(StatusCode.NOT_FOUND);
                    return ctx;
                }

                String resourcePath = "public/assets/" + relativePath;
                InputStream stream = Application.class.getClassLoader().getResourceAsStream(resourcePath);
                if (stream == null) {
                    ctx.send(StatusCode.NOT_FOUND);
                    return ctx;
                }

                ctx.setResponseType(MediaType.byFile(relativePath));
                ctx.send(stream);
                return ctx;
            });
            app.install(new GsonModule());
            app.before(new BeforeConfig());
            app.onStarting(new StartRunnable());
            app.mvc(new ApiController());
        });
    }
}
