package com.fitzone.suite;

import org.junit.platform.suite.api.IncludeTags;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

/** Only the white-box tests: statement coverage + branch coverage. */
@Suite
@SuiteDisplayName("FitZone - white-box tests (statement + branch)")
@SelectPackages("com.fitzone.service")
@IncludeTags("white-box")
public class WhiteBoxSuite {
}
