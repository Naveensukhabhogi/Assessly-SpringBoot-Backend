package com.naveen.assessly.service;

import com.naveen.assessly.entity.User;

public interface UserService {

    User register(User user);

    User login(String email, String password);
}