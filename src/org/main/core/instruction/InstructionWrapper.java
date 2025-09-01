package org.main.core.instruction;

import org.main.core.instruction.vo.IInstructionVoMark;

public record InstructionWrapper(EnumInstruction instruction, IInstructionVoMark vo) {
}
