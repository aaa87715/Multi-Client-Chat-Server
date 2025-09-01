package org.main.core.instruction;

import org.jetbrains.annotations.NotNull;
import org.main.core.instruction.vo.imp.LoginRequestVo;

import javax.management.InvalidAttributeValueException;

public final class InstructionFactory {

    private InstructionFactory() throws IllegalAccessException {
        throw new IllegalAccessException("can'y not new InstructionFactory");
    }


    public static InstructionWrapper getInstruction(String receiveData) throws InvalidAttributeValueException {
        // ... (same parsing logic as before)
        if (receiveData == null) {
            return null;
        }
        @NotNull String[] datas = receiveData.split(" ");
        @NotNull String job = datas[0];
        return switch (job) {
            case "/register" -> {
                LoginRequestVo vo = new LoginRequestVo(datas);
                if (!vo.isValid(datas)) {
                    throw new InvalidAttributeValueException("too many argument send ");
                }
                yield new InstructionWrapper(EnumInstruction.REGISTER_USER, vo);
            }
            case "/list" -> {
                yield new InstructionWrapper(EnumInstruction.CHECK_ALL_USERS, null);
            }
            default -> throw new IllegalArgumentException("Unknown instruction");
        };
    }


}
