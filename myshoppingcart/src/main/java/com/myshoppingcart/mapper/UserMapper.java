package com.myshoppingcart.mapper;


import com.myshoppingcart.dto.UserResponse;
import com.myshoppingcart.entity.User;
import org.springframework.stereotype.Component;



@Component
public class UserMapper {
    public UserResponse toUserResponse(User user) {


            return new UserResponse(
                    user.getId(),
                    user.getFullName(),
                    user.getEmail(),
                    user.getMobileNumber(),
                    user.getRole(),
                    Boolean.TRUE.equals(user.getActive())
            );
    }
}
