package com.selflearning.store.services;

import com.selflearning.store.dtos.ChangeUserPassword;
import com.selflearning.store.dtos.RegisterNewUser;
import com.selflearning.store.dtos.UpdateUserDetails;
import com.selflearning.store.dtos.UserDto;
import com.selflearning.store.entities.User;
import com.selflearning.store.exceptions.UnauthorizedUser;
import com.selflearning.store.exceptions.UserExistWithSameEmail;
import com.selflearning.store.exceptions.UserNotFound;
import com.selflearning.store.mapping.UserMapper;
import com.selflearning.store.repositories.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@AllArgsConstructor
public class UserServices {

    private UserMapper userMapper;
    private UserRepository userRepository;

    // ===================== GET ALL USER =====================
    public Iterable<UserDto> getAllUser(String sort){
        if(!Set.of("name", "email").contains(sort)){
            sort = sort.toLowerCase();
        }
        return userRepository.findAll(Sort.by(sort)).stream().map(userMapper::toDto).toList();
    }

    // ===================== GET USER BY ID =====================
    public UserDto getUserById(Long id){
        var user = checkUserExists(id);
    return  userMapper.toDto(user);}

    // ===================== Register New User =====================
    public UserDto registerUsers(
            RegisterNewUser request
    ){
        checkUserExists(request.getEmail());
        var user = userMapper.toEntity(request);
        userRepository.save(user);
        var newUser = userMapper.toDto(user);
        return newUser;
    }

    // ===================== UPDATE USER Details =====================
    public UserDto updateUserDetails(UpdateUserDetails request, Long id){
        var user = checkUserExists(id);
        userMapper.UpdateUser(request, user);
        userRepository.save(user);
        var updatedUser = userMapper.toDto(user);
        return updatedUser;
    }

    // ===================== UPDATE USER Password =====================
    public void changePassword(ChangeUserPassword request, Long id){
        var user = checkUserExists(id);
        if(!user.getPassword().equals(request.getOldPassword())){
            throw new UnauthorizedUser();
        } else{
            user.setPassword(request.getNewPassword());
            userRepository.save(user);
        }
    }

    // ===================== Delete USER From Database =====================
    public void deleteUser(Long id){
        var user = checkUserExists(id);
        userRepository.delete(user);
    }

    // ===================== Checking User Existence by Email=====================
    public void checkUserExists(String email){
        if(userRepository.existsByEmail(email)){
            throw new  UserExistWithSameEmail();
        }
    }

    // ===================== Checking User Existence by ID=====================
    public User checkUserExists(Long id){
        var user = userRepository.findById(id).orElse(null);
        if(user == null){
            throw new UserNotFound();
        }
        return user;
    }
}
