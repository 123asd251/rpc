package com.rpc.example.provider;

import com.rpc.example.api.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 用户服务实现
 * Provider 端实际的服务提供方
 */
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    @Override
    public String getUserNameById(int id) {
        String name = "User_" + id;
        log.info("getUserNameById 被调用: id={}, result={}", id, name);
        return name;
    }

    @Override
    public boolean saveUser(String name, int age) {
        log.info("saveUser 被调用: name={}, age={}", name, age);
        return true;
    }
}
