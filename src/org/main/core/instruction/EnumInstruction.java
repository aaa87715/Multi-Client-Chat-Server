package org.main.core.instruction;

import org.database.MockDataBase;
import org.database.UserVo;
import org.main.core.MessageManager;
import org.main.core.instruction.result.InstructionResult;
import org.main.core.instruction.result.LoginResult;
import org.main.core.instruction.vo.IInstructionVoMark;
import org.main.core.instruction.vo.imp.LoginRequestVo;
import org.server.core.PasswordUtil;
import org.server.core.ServerMain;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.Optional;
import java.util.UUID;

import static org.database.MockDataBase.isDuplicate;

public enum EnumInstruction {
    CHECK_ALL_USERS("/list", false) {
        @Override
        public InstructionResult execute(MessageManager message, IInstructionVoMark vo) throws IOException {
            message.send("currently connection count is : " + String.valueOf(ServerMain.nowTotleConnection()));
            return new InstructionResult(true, true);
        }
    },
    JOIN_PUBLIC_ROOM("joinPublic ", true) {
        @Override
        public InstructionResult execute(MessageManager message, IInstructionVoMark vo) throws IOException {
            return true;
        }
    },
    PRIVATE_MSG("", true) {
        @Override
        public InstructionResult execute(MessageManager message, IInstructionVoMark vo) throws IOException {
            return true;
        }
    },
    DISCONNECTION("", false) {
        @Override
        public InstructionResult execute(MessageManager message, IInstructionVoMark vo) throws IOException {
            return false;
        }
    }, REGISTER_USER("/register", false) {
        @Override
        public InstructionResult execute(MessageManager message, IInstructionVoMark vo) throws IOException {

            LoginRequestVo registerVo = (LoginRequestVo) vo;
            String name = registerVo.getRegName();
            String pwd = registerVo.getRegPwd();
            if (isDuplicate(name)) {
                message.send("your log-up account is conflict please try again");
                return new InstructionResult(true, false);

            }

            String sid = UUID.randomUUID().toString();
            String salt = PasswordUtil.generateSalt();
            String hashPwd = null;
            try {
                hashPwd = PasswordUtil.hashPassword(pwd, salt);
            } catch (NoSuchAlgorithmException e) {
                throw new RuntimeException(e);
            }
            UserVo userVo = new UserVo(sid, name, hashPwd, salt);

            MockDataBase.saveUser(name, userVo);
            message.send("log-up success");
            return new InstructionResult(true, true);
        }
    },
    LOG_IN("/login", false) {
        @Override
        public InstructionResult execute(MessageManager message, IInstructionVoMark vo) throws IOException {
            LoginRequestVo accVo = (LoginRequestVo) vo;
            String name = accVo.getRegName();
            String pwd = accVo.getRegPwd();
            UserVo tempUser = MockDataBase.queryUser(name);
            if (tempUser == null) {
                message.send("user not exist");
                return new LoginResult(true, false, Optional.empty());
            }


            try {
                String inputPwd = PasswordUtil.hashPassword(pwd, tempUser.getSalt());
                if (!tempUser.getPwd().equals(inputPwd)) {
                    message.send("account or password fail");
                    return new LoginResult(true, true, Optional.empty());
                }
            } catch (NoSuchAlgorithmException e) {
                throw new RuntimeException("Error hashing password.", e);
            }


            return new LoginResult(true, true, Optional.of(tempUser));


        }
    }, QUIT("/quit", true) {
        @Override
        public InstructionResult execute(MessageManager message, IInstructionVoMark vo) throws IOException {

            return new InstructionResult(false, true);
        }
    }

    //===================================special job ===================================
    ;

    private final String jobCode;
    private final boolean isRequireLogin;

    EnumInstruction(String instructionCode, boolean isRequireLogin) {
        this.jobCode = instructionCode;

        this.isRequireLogin = isRequireLogin;
    }

    public static EnumInstruction getInstruction(String jobCode) {
        return switch (jobCode) {
            case "/register" -> REGISTER_USER;
            case "/list" -> CHECK_ALL_USERS;
            case "/login" -> LOG_IN; // 修正：新增 /login 的 case
            case "/quit" -> QUIT; // 修正：新增 /quit 的 case
            default -> throw new IllegalArgumentException("Unknown instruction: " + jobCode); // 修正：提供更清晰的錯誤訊息
        };
    }

    public abstract InstructionResult execute(MessageManager message, IInstructionVoMark vo) throws IOException;


    public String getJobCode() {
        return jobCode;
    }


    public boolean isRequireLogin() {
        return isRequireLogin;
    }
}
