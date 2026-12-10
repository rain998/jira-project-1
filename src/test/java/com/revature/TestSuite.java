package com.revature;


import com.revature.Repository_Tests.moonRepoTests;
import com.revature.Repository_Tests.planetRepoTests;
import com.revature.Repository_Tests.userRepoTests;
import com.revature.Service_Tests.moonServiceTests;
import com.revature.Service_Tests.planetServiceTests;
import com.revature.Service_Tests.userServiceTests;
import io.cucumber.java.eo.Se;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectClasses({
        userRepoTests.class,
        moonRepoTests.class,
        planetRepoTests.class,

        userServiceTests.class,
        moonServiceTests.class,
        planetServiceTests.class
})
public class TestSuite {
}
