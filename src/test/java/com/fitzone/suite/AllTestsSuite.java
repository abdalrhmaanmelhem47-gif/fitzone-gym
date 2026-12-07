package com.fitzone.suite;

import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

/** Runs every test of the project. */
@Suite
@SuiteDisplayName("FitZone - all tests")
@SelectPackages({"com.fitzone.service", "com.fitzone.repository"})
public class AllTestsSuite {
}
