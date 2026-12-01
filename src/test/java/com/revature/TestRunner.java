package com.revature;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

import static io.cucumber.core.options.Constants.GLUE_PROPERTY_NAME;
import static io.cucumber.core.options.Constants.PLUGIN_PROPERTY_NAME;

/** Runs this branch's planet feature; Chrome setup lives in hooks/Hooks.java. */
@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features/planetTests.feature")
@ConfigurationParameter(key = GLUE_PROPERTY_NAME, value = "com.revature.steps,com.revature.hooks")
@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME,
        value = "pretty, html:target/reports/cucumber-report.html, junit:target/reports/cucumber-report.xml")
public class TestRunner {}
