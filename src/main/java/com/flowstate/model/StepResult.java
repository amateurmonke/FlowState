package com.flowstate.model;

/**
 * Immutable result of a single step execution.
 */
public record StepResult(boolean success, String message) {}
