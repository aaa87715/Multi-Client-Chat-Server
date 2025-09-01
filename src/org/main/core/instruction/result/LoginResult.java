package org.main.core.instruction.result;

import org.database.UserVo;

import java.util.Optional;

public class LoginResult extends InstructionResult {
    private final Optional<UserVo> userVo;

    public LoginResult(boolean keepRunning, boolean success, Optional<UserVo> userVo) {
        super(keepRunning, success);
        this.userVo = userVo;
    }

    public Optional<UserVo> getUserVo() {
        return userVo;
    }
}