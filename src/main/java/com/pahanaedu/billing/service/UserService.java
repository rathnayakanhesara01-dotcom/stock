package com.pahanaedu.billing.service;

import com.pahanaedu.billing.entity.User;
import com.pahanaedu.billing.dto.UserDto;

public interface UserService {
    User registerNewUserAccount(UserDto userDto);
}