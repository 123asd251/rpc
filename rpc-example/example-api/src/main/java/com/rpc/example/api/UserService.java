package com.rpc.example.api;

/**
 * 示例服务接口
 * Consumer 通过 RPC 调用此接口的方法
 */
public interface UserService {

    /**
     * 根据 ID 获取用户名
     */
    String getUserNameById(int id);

    /**
     * 保存用户
     */
    boolean saveUser(String name, int age);
}
