package com.revature;


import com.revature.Repository_Tests.*;
import com.revature.apiTests.*;
import com.revature.Service_Tests.*;

import io.cucumber.java.eo.Se;
import org.junit.platform.suite.api.SelectClasses;
import org.junit.platform.suite.api.Suite;

@Suite
@SelectClasses({
        UserRepoTests.class,
        MoonRepoTests.class,
        PlanetRepoTests.class,

        UserServiceTests.class,
        MoonServiceTests.class,
        PlanetServiceTests.class,

        UserAPITests.class,
        MoonAPITests.class,
        PlanetAPITests.class
})
public class TestSuite {
}