package com.revature.serviceTests;

import com.revature.planetarium.entities.User;
import com.revature.planetarium.exceptions.UserFail;
import com.revature.planetarium.repository.user.UserDaoImp;
import com.revature.planetarium.service.user.UserServiceImp;
import io.restassured.internal.common.assertion.Assertion;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.SQLException;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class UserServiceTests {
    @Mock
    private UserDaoImp userDao;
    @InjectMocks
    private UserServiceImp userService;


    @ParameterizedTest
    @CsvSource({
            "Ab3_-,DefaultPassword1",
            "Ab3_-0000000000000000000000000,DefaultPassword1",
            "DefaultUsername,Pass0",
            "DefaultUsername,Password-_00000000000000000000",

    })
    public void happyUserCreation(String username, String password){
        try {
            User user = new User(0, username,password);

            Mockito.when(userDao.findUserByUsername(username)).thenReturn(Optional.empty());
            Mockito.when(userDao.createUser(user)).thenReturn(Optional.of(user));

            var response = userService.createUser(user);

            Assertions.assertEquals("User created successfully",response);
            Mockito.verify(userDao).createUser(user);

        }catch (SQLException e){
            Assertions.fail("Test Error"+e.getMessage());
        }

    }
    @ParameterizedTest
    @CsvSource({
            "%Batman123, Password123,Invalid username",
            "Ab3_,DefaultPassw0rd,Invalid username",
            "Ab3_-000000000000000000000000000,DefaultPassw0rd,Invalid username",
            "_InvalidUsername,DefaultPassw0rd,Invalid username",
            "Batman123,%Password123,Invalid password",
            "DefaultUsername,Pas0,Invalid password",
            "DefaultUsername,Password00000000000000000000000,Invalid password",
            "DefaultUsername,PASSW0RD,Invalid password",
            "DefaultUsername,_Passw0rd,Invalid password"
    })
    public void sadUserCreation( String username, String password,String expected){
        try{
            User user =new User(0,username,password);
            Mockito.when(userDao.findUserByUsername(username)).thenReturn(Optional.empty());
            UserFail e =Assertions.assertThrows(UserFail.class,
                    () -> userService.createUser(user));
            Assertions.assertEquals(expected,e.getMessage());
            Mockito.verify(userDao,Mockito.never()).createUser(user);

        }catch(SQLException e){
            Assertions.fail("Test error: "+e.getMessage());
        }
    }

    @Test
    public void sadUserCreation2() {
        try {
            User user = new User(0, "Batman", "DefaultPassword1");
            Mockito.when(userDao.findUserByUsername("Batman")).thenReturn(Optional.of(user));
            UserFail e = Assertions.assertThrows(UserFail.class,
                    () -> userService.createUser(user));
            Assertions.assertEquals("Invalid username",e.getMessage());
            Mockito.verify(userDao,Mockito.never()).createUser(user);
        } catch (Exception e) {
            Assertions.fail(e.getMessage());
        }
    }

    @Test
    public void happyAuthenticate(){
        try{
            User user = new User(0,"Batman","Iamthenight1939");
            User savedUser = new User(3,"Batman","Iamthenight1939");

            Mockito.when(userDao.findUserByUsername("Batman")).thenReturn(Optional.of(savedUser));

            User result =userService.authenticate(user);
            Assertions.assertEquals(3,result.getId());
            Assertions.assertEquals("Batman",result.getUsername());
            Assertions.assertNull(result.getPassword());


        }catch(SQLException e){
            Assertions.fail("Test error: "+ e.getMessage());
        }
    }
    @Test
    public void sadAuthenticationUsername(){
        try{
            User user =new User(0,"Joker","Password123");
            Mockito.when(userDao.findUserByUsername("Joker")).thenReturn(Optional.empty());
            UserFail e =Assertions.assertThrows(UserFail.class,
                    () -> userService.authenticate(user));
            Assertions.assertEquals("Invalid credentials",e.getMessage());
        }catch(SQLException e){
            Assertions.fail("Bad test: "+ e.getMessage());
        }
    }

    @Test
    public void sadAuthenticationPassword(){
        try {
            User user =new User(0,"Batman","Incorrect");
            User savedUser =new User(0,"Batman","Iamthenight1939");
            Mockito.when(userDao.findUserByUsername("Batman")).thenReturn(Optional.of(savedUser));
            UserFail e =Assertions.assertThrows(UserFail.class,
            () -> userService.authenticate(user));
            Assertions.assertEquals("Invalid credentials",e.getMessage());
        } catch (SQLException e){
            Assertions.fail("Bad test: "+ e.getMessage());
        }
    }
}
