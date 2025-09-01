package org.main.core.instruction.vo.imp;

import org.jetbrains.annotations.NotNull;
import org.main.core.instruction.vo.IInstructionVoMark;

public class LoginRequestVo implements IInstructionVoMark {

    private String regName;

    private String regPwd;


    public LoginRequestVo(@NotNull String[] datas) {
        regName = datas[1];
        regPwd = datas[2];
    }

    @Override
    public boolean isValid(@NotNull String[] datas) {
        return datas.length > 3;
    }

    public String getRegName() {
        return regName;
    }

    public void setRegName(String regName) {
        this.regName = regName;
    }

    public String getRegPwd() {
        return regPwd;
    }

    public void setRegPwd(String regPwd) {
        this.regPwd = regPwd;
    }
}
