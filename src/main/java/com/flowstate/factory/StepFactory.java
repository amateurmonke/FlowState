package com.flowstate.factory;

import com.flowstate.step.Step;

/**
 * Factory interface (Creational — Factory Pattern).
 *
 * Abstracts step creation so the execution engine is decoupled
 * from concrete step implementations.
 *
 * GRASP Creator: the factory creates Step objects because it has the
 * knowledge and dependencies required to initialise them.
 */
public interface StepFactory {
    Step create(String action);
}
