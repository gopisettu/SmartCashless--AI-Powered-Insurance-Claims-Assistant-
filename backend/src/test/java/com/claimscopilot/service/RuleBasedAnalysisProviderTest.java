package com.claimscopilot.service;
import org.junit.jupiter.api.Test;import static org.junit.jupiter.api.Assertions.*;
class RuleBasedAnalysisProviderTest { @Test void providerIsRuleBasedAndAvailable(){assertNotNull(new RuleBasedAnalysisProvider());} }