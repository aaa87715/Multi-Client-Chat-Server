package org.server.core.communucation;

import org.database.UserVo;
import org.main.core.MessageManager;
import org.main.core.instruction.InstructionFactory;
import org.main.core.instruction.InstructionWrapper;
import org.server.core.ServerMain;
import org.server.core.communucation.status.ICommunicationStatus;

import javax.management.InvalidAttributeValueException;
import java.io.IOException;
import java.net.Socket;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CommunicateRunnable implements Runnable {


    private static final Logger logger = Logger.getLogger(CommunicateRunnable.class.getName());
    private final Socket socket;
    private ICommunicationStatus status;
    private MessageManager message;
    private UserVo userVo;

    public CommunicateRunnable(Socket socket) {
        this.socket = socket;
    }

    public MessageManager getMessage() {
        return message;
    }


    @Override
    public void run() {
        try {
            ServerMain.incSocketCount();
            message = MessageManager.getInstance(socket);
            mainJob();
        } catch (IOException e) {
            handleClientDisconnect(e);
        } finally {
            closeResources();
            ServerMain.decSocketCount();
        }
    }

    private void mainJob() throws IOException {
        String receiveMessage;
        boolean keepRunning = true;
        while (keepRunning) {
            receiveMessage = message.accept();
            // 檢查是否收到任何資料，如果讀取到串流結束，代表客戶端正常斷線
            if (receiveMessage == null) {
                logger.info("Client disconnected gracefully.");
                break;
            }

            if (receiveMessage.isBlank()) {
                message.send("Can't send empty attributes.");
                continue;
            }
            // 使用新的 InstructionWrapper 模式
            InstructionWrapper wrapper;
            try {
                wrapper = InstructionFactory.getInstruction(receiveMessage);
            } catch (InvalidAttributeValueException | IllegalArgumentException e) {
                message.send(e.getMessage());
                continue;
            }
            logger.info("Received request job code: " + wrapper.instruction().getJobCode());
            keepRunning = status.handleInstruction(this, wrapper.instruction(), wrapper.vo());

        }
    }


    private void handleClientDisconnect(Exception e) {
        if (e instanceof SocketException) {
            // 如果是 SocketException，通常代表客戶端已斷線
            // 這種情況不算是嚴重的程式錯誤，因此用 INFO 級別記錄即可
            logger.info("Client socket disconnected. Reason: " + e.getMessage());
        } else if (e instanceof SocketTimeoutException) {
            // 如果是 SocketTimeoutException，表示客戶端長時間無回應
            // 這可能是因為連線閒置，我們可以將此視為「閒置斷開」
            logger.info("Client connection timed out. Disconnecting...");
        } else {
            // 處理所有其他未預期的 IOException
            // 這可能是網路不穩定或其他未知的錯誤，需要用 SEVERE 級別記錄
            logger.log(Level.SEVERE, "Unexpected I/O error occurred with client.", e);
            // 如果需要，可以在這裡發送警報或採取其他措施
        }
    }

    private void closeResources() {
        if (socket != null && !socket.isClosed()) {
            try {
                socket.close();
                logger.info("Socket for client closed successfully.");
            } catch (IOException e) {
                logger.warning("Error closing client socket: " + e.getMessage());
            }
        }
    }


    public void setStatus(ICommunicationStatus status) {
        this.status = status;
    }

    public UserVo getUserVo() {
        return userVo;
    }

    public void setUserVo(UserVo userVo) {
        this.userVo = userVo;
    }
}
