package com.example.shardedsagawallet.controller;


import com.example.shardedsagawallet.entity.User;
import com.example.shardedsagawallet.service.UserService;
import groovy.util.logging.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/users")
public class UserController {
    private final UserService userService;

    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody User user){

        User newUser=userService.createUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(newUser);
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id){
        User newUser=userService.getUserById(id);
        return ResponseEntity.ok(newUser);
    }

    @GetMapping()
    public ResponseEntity<List<User>> getUsers(){
       List<User>  newUsers=userService.getAllUsers();
        return ResponseEntity.ok(newUsers);
    }

    @GetMapping("/name")

    public ResponseEntity<List<User>> getUsersByName(@RequestParam String name){
        List<User> users=userService.getUsersByName(name);
        return ResponseEntity.ok(users);
    }


}
