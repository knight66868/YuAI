package com.yupi.yuaicodemother.service;

import com.mybatisflex.core.query.QueryWrapper;
import com.mybatisflex.core.service.IService;
import com.yupi.yuaicodemother.model.dto.app.AppQueryRequest;
import com.yupi.yuaicodemother.model.entity.App;
import com.yupi.yuaicodemother.model.vo.AppVO;

import java.util.List;

/**
 * 应用 服务层。
 *
 * @author <a href="https://github.com/knight66868">程序员大禹</a>
 */
public interface AppService extends IService<App> {
    /**
     * 获取应用封装类
     *
     * @param app 应用
     * @return
     */
     AppVO getAppVO(App app);



     /**
     * 获取查询包装类
     *
     * @param appQueryRequest
     * @return
     */
     QueryWrapper getQueryWrapper(AppQueryRequest appQueryRequest);


     /**
     * 获取应用列表封装类
     *
     * @param appList 应用列表
     * @return
     */
    List<AppVO> getAppVOList(List<App> appList);
}
