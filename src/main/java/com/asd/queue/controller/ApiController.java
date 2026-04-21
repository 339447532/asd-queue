package com.asd.queue.controller;

import com.asd.queue.bean.Message;
import com.asd.queue.bean.QueueAddBean;
import com.asd.queue.service.DelayQueueService;
import com.asd.queue.utils.HttpResult;
import com.asd.queue.utils.ServerSignatureValidator;
import com.hazelcast.map.IMap;
import com.typesafe.config.Config;
import com.typesafe.config.ConfigFactory;
import io.jooby.Context;
import io.jooby.Cookie;
import io.jooby.ModelAndView;
import io.jooby.StatusCode;
import io.jooby.annotations.GET;
import io.jooby.annotations.POST;
import io.jooby.annotations.Path;
import io.jooby.annotations.QueryParam;

import java.util.*;

/**
 * @author zhanqi
 * @since 2023/12/16 15:05
 */
@Path("/api")
public class ApiController {

   private Config config = ConfigFactory.load();

    @POST("/login")
    public HttpResult login(@QueryParam String username, @QueryParam String password) {
        String usernameConfig = config.getString("username");
        String passwordConfig = config.getString("password");
        if((username+password).equals(usernameConfig+passwordConfig)){
            String token = UUID.randomUUID().toString();
            DelayQueueService.configMap.put("token", token);
            return HttpResult.ok(token);
        }
        return HttpResult.error("用户名或者密码错误");
    }

    @GET("/list")
    public Map<String, Object> list(@QueryParam Integer currentPage, @QueryParam String search) {
        Map<String, Object> map = new HashMap<>();
        List<Message> list = new ArrayList<>();
        IMap<String, Message> messageMap = DelayQueueService.messageMap;
        if(!"undefined".equals(search)&&!"".equals(search)){
            list.add(messageMap.get(search));
            map.put("totalPages",list.size());
            map.put("data",list);
            return map;
        }
        list = getPageData(messageMap, currentPage, 10);
        map.put("totalPages",messageMap.size());
        map.put("data",list);
        return map;
    }

    @POST("/add")
    public HttpResult add(QueueAddBean queueAddBean) {
        Message message=DelayQueueService.add(queueAddBean);
        return HttpResult.ok("添加成功",message);
    }

    @GET("/remove")
    public HttpResult remove(@QueryParam String uuid) {
        DelayQueueService.remove(uuid);
        return HttpResult.ok("移除成功");
    }

    @POST("/test")
    public HttpResult remove() {
        return HttpResult.ok("");
    }

    @GET("/toLogin")
    public void toLogin(Context ctx, @QueryParam String receivedData, @QueryParam String receivedSignature) {
        String jobNum = ServerSignatureValidator.validateSignature(receivedData, receivedSignature);
        if (jobNum == null) {
            ctx.sendRedirect("/");
        } else {
            String token = UUID.randomUUID().toString();
            DelayQueueService.configMap.put("token", token);
            Cookie cookie= new Cookie("auth",token);
            ctx.setResponseCookie(cookie);
            ctx.sendRedirect(StatusCode.FOUND,"/index");
        }
        ctx.send(); // 发送响应
    }




    /**
     * 分页
     * @param data
     * @param currentPage
     * @param pageSize
     * @return
     */
    private static List<Message> getPageData(IMap<String, Message> data, int currentPage, int pageSize) {
        int startIndex = (currentPage - 1) * pageSize;
        int endIndex = startIndex + pageSize;

        List<Message> list = new ArrayList<>();
        int i = 0;
        for (Map.Entry<String, Message> entry : data.entrySet()) {
            if (i >= startIndex && i < endIndex) {
                list.add(entry.getValue());
            }
            i++;
        }
        return list;
    }
}
