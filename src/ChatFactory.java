import java.net.InetAddress;
import java.net.UnknownHostException;

public class ChatFactory {
    private static final int DEFAULT_RECEIVER_BUFFER_SIZE = 1000;

    public static Sender build(String serverName, int serverPort, int localPort, MessageContainer container, boolean isTCP) throws ChatException {
        if (isTCP) {
            new TCPReceiver(localPort, container);
            return new TCPSender(serverName, serverPort);
        } else {
            new UDPReceiver(localPort, DEFAULT_RECEIVER_BUFFER_SIZE, container);
            try {
                return new UDPSender(InetAddress.getByName(serverName), serverPort);
            } catch (UnknownHostException e) {
                throw new ChatException("Host UDP desconhecido.", e);
            }
        }
    }
}