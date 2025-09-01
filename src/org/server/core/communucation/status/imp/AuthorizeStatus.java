package org.server.core.communucation.status.imp;

import org.main.core.instruction.EnumInstruction;
import org.main.core.instruction.vo.IInstructionVoMark;
import org.server.core.communucation.CommunicateRunnable;
import org.server.core.communucation.status.ICommunicationStatus;

public class AuthorizeStatus implements ICommunicationStatus {
    @Override
    public boolean handleInstruction(CommunicateRunnable runnable, EnumInstruction instruction, IInstructionVoMark vo) {
        
    }
}
