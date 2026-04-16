package com.example.shardedsagawallet.service;

import com.example.shardedsagawallet.entity.User;
import com.example.shardedsagawallet.repository.UserRepository;
import groovy.util.logging.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@lombok.extern.slf4j.Slf4j
@Service
@Slf4j
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    public User createUser(User user){
        log.info("Creating User:{}",user.getEmail());
        User newUser=userRepository.save(user);
        log.info("user Created with id {} in database shardwallet {}",newUser.getId(),(newUser.getId()%2+1));
        return  newUser;
    }
    public List<User> getAllUsers(){
        return userRepository.findAll();
    }

    public List<User> getUsersByName(String name){
        return userRepository.findByNameContainingIgnoreCase(name);
    }
    public User getUserById(Long id){

        return userRepository.findById(id).orElseThrow();
    }



}
