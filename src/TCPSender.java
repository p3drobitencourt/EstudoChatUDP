import java.io.IOException;
import java.io.PrintWriter;
import java.net.Socket;

public class TCPSender implements Sender {
    private String remoteIP;
    private int remotePort;
    private Socket socket;
    private PrintWriter out;

    public TCPSender(String remoteIP, int remotePort) throws ChatException {
        this.remoteIP = remoteIP;
        this.remotePort = remotePort;
        connect();
    }

    private void connect() throws ChatException {
        try {
            this.socket = new Socket(remoteIP, remotePort);
            this.out = new PrintWriter(socket.getOutputStream(), true);
        } catch (IOException e) {
            throw new ChatException("Falha no Handshake TCP com " + remoteIP + ":" + remotePort, e);
        }
    }

    @Override
    public void send(String message) throws ChatException {
        if (socket == null || socket.isClosed()) {
            connect();
        }
        out.println(message);
        if (out.checkError()) {
            throw new ChatException("Erro de pipe no envio TCP.", new IOException("Broken pipe"));
        }
    }
}