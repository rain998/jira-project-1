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


    @Test
    public void happyUserCreation(){
        try {
            User user = new User(0, "Batman123", "Password123");
            User savedUser = new User(3, "Batman", "Password123");

            Mockito.when(userDao.findUserByUsername("Batman123")).thenReturn(Optional.empty());
            Mockito.when(userDao.createUser(user)).thenReturn(Optional.of(savedUser));

            var response = userService.createUser(user);
            System.out.println(response);

            Assertions.assertEquals("User created successfully",response);
            Mockito.verify(userDao).createUser(user);

        }catch (SQLException e){
            Assertions.fail("Test Error"+e.getMessage());
        }

    }
    @ParameterizedTest
    @CsvSource({
            "%Batman123, Password123,Invalid username",
            "Batman123,%Password123,Invalid password"
    })
    public void sadUserCreation( String username, String password,String expected){
        try{
            User user =new User(0,username,password);
            UserFail e =Assertions.assertThrows(UserFail.class,
                    () -> userService.createUser(user));
            System.out.println(e.getMessage());
            Assertions.assertEquals(expected,e.getMessage());
            Mockito.verify(userDao,Mockito.never()).createUser(user);

        }catch(SQLException e){
            Assertions.fail("Test error: "+e.getMessage());
        }
    }

    @Test
    public void happyAuthenticate(){
        try{
            User user = new User(0,"Batman","Iamthenight1939");
            User savedUser = new User(3,"Batman","Iamthenight1939");

            Mockito.when(userDao.findUserByUsername("Batman")).thenReturn(Optional.of(savedUser));

            User result =userService.authenticate(user);
            System.out.println(result);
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
            User user =new User(0,"Batman","Password123");
            Mockito.when(userDao.findUserByUsername("Batman")).thenReturn(Optional.empty());
            UserFail e =Assertions.assertThrows(UserFail.class,
                    () -> userService.authenticate(user));
            System.out.println(e.getMessage());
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
            System.out.println(e.getMessage());
            Assertions.assertEquals("Invalid credentials",e.getMessage());
        } catch (SQLException e){
            Assertions.fail("Bad test: "+ e.getMessage());
        }
    }
}
