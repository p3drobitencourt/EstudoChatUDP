import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;

public class TCPReceiver implements Receiver {
    private int portNumber;
    private MessageContainer container;
    private ServerSocket serverSocket;
    private boolean isRunning = false;

    public TCPReceiver(int portNumber, MessageContainer container) throws ChatException {
        this.portNumber = portNumber;
        this.container = container;
        try {
            this.serverSocket = new ServerSocket(portNumber);
            new Thread(this).start();
        } catch (IOException e) {
            throw new ChatException("Erro de I/O no bind TCP (Porta em uso?).", e);
        }
    }

    @Override
    public void run() {
        isRunning = true;
        while (isRunning) {
            try {
                Socket clientSocket = serverSocket.accept();
                new Thread(() -> handleClient(clientSocket)).start();
            } catch (IOException e) {
                if (isRunning) container.newMessage("Falha ao aceitar conexão TCP.");
            }
        }
    }

    private void handleClient(Socket clientSocket) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()))) {
            String message;
            while ((message = in.readLine()) != null) {
                container.newMessage(message.trim());
            }
        } catch (IOException e) {
            // Fim de stream ou quebra de pipe
        }
    }
}