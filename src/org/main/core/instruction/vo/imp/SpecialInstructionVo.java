package org.main.core.instruction.vo.imp;

import org.main.core.instruction.vo.IInstructionVoMark;

public class SpecialInstructionVo implements IInstructionVoMark {

    @Override
    public boolean isValid(String[] datas) {
        return false;
    }
}
