package org.main.core.instruction.result;

public class InstructionResult {
    private final boolean keepRunning;
    private final boolean success;

    public InstructionResult(boolean keepRunning, boolean success) {
        this.keepRunning = keepRunning;
        this.success = success;
    }

    public boolean isKeepRunning() {
        return keepRunning;
    }

    public boolean isSuccessful() {
        return success;
    }
}