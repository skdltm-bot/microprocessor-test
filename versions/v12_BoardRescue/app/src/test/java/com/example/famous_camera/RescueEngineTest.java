package com.example.famous_camera;
import org.junit.Test;
public class RescueEngineTest {
    @Test public void specificRulesAndLifecycle() throws Exception {RescueMissionVerification.edgeCases();}
    @Test public void randomInputsAndBoardOutputBounds(){RescueMissionVerification.randomInputs();}
}
