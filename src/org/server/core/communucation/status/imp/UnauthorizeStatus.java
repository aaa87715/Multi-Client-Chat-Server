package org.server.core.communucation.status.imp;

import org.main.core.instruction.EnumInstruction;
import org.main.core.instruction.result.InstructionResult;
import org.main.core.instruction.result.LoginResult;
import org.main.core.instruction.vo.IInstructionVoMark;
import org.server.core.ServerMain;
import org.server.core.communucation.CommunicateRunnable;
import org.server.core.communucation.status.ICommunicationStatus;

import java.io.IOException;

public class UnauthorizeStatus implements ICommunicationStatus {
    @Override
    public boolean handleInstruction(CommunicateRunnable runnable, EnumInstruction instruction, IInstructionVoMark vo) throws IOException {


        // Check if the command is allowed in this status
        if (instruction.isRequireLogin()) {
            runnable.getMessage().send("Please log in first.");
            return true;
        }

        // 2. 執行指令：我們讓指令去做它的業務邏輯。
        InstructionResult result = instruction.execute(runnable.getMessage(), vo);


        if (result instanceof LoginResult loginResult && loginResult.isSuccessful()) {
            // 從結果物件中取出使用者資訊
            loginResult.getUserVo().ifPresent(user -> {
                // 所有狀態變更邏輯都集中在這裡！
                runnable.setUserVo(user);
                runnable.setStatus(new AuthorizeStatus());
                ServerMain.addActiveUser(user.getName(), runnable);
            });
        }
        return result.isKeepRunning();
    }
}
