package com.fitzone.suite;

import org.junit.platform.suite.api.IncludeTags;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

/** Only the black-box tests: equivalence partitioning + boundary value analysis. */
@Suite
@SuiteDisplayName("FitZone - black-box tests (EP + BVA)")
@SelectPackages("com.fitzone.service")
@IncludeTags("black-box")
public class BlackBoxSuite {
}
