package com.gamifiedsavings.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class DatabaseServiceLocator {
    private static UserService userService;
    
    @Autowired
    public void setUserService(UserService userService) {
        DatabaseServiceLocator.userService = userService;
    }
    
    public static UserService getUserService() {
        return userService;
    }
}