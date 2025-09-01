package org.server.core.communucation.status;

import org.main.core.instruction.EnumInstruction;
import org.main.core.instruction.vo.IInstructionVoMark;
import org.server.core.communucation.CommunicateRunnable;

import java.io.IOException;

public interface ICommunicationStatus {
    boolean handleInstruction(CommunicateRunnable runnable, EnumInstruction instruction, IInstructionVoMark vo) throws IOException;
}
