import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.MulticastSocket;
import java.net.SocketException;

public class MulticastPeer3 {
    private final static String INET_ADDR = "224.0.0.3";
    private static int PORT = 8888;
    private static String CLIENT_NAME = "DEFAULT_PEER"; 

    public static void main(String args[]) {
        if (args.length < 1) {
            System.out.println("Usage: java MulticastPeer3 <client-name>");
            
        } else {
            CLIENT_NAME = args[0];
        }

        MulticastSocket multicastSocket = null;
        try {
            InetAddress group = InetAddress.getByName(INET_ADDR);
            multicastSocket = new MulticastSocket(PORT);
            multicastSocket.joinGroup(group);
            System.out.println("Joined multicast group " + INET_ADDR + ". Your name is " + CLIENT_NAME + ". Type 'x' to exit.");

            startListening(multicastSocket);
            startSending(multicastSocket, group);

        } catch (SocketException e) {
            System.out.println("Socket: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("IO: " + e.getMessage());
        }
        
    }

    private static void startSending(MulticastSocket multicastSocket, InetAddress group) {
        new Thread(() -> {
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(System.in));
            try {
                while (true) {
                    String stringMessage = bufferedReader.readLine();
                    if (stringMessage == null || stringMessage.equalsIgnoreCase("x")) {
                        System.out.println("Leaving group...");
                        multicastSocket.leaveGroup(group);
                        multicastSocket.close();
                        System.exit(0);
                    }
                    String stringMessageAndClientName = CLIENT_NAME + ": " + stringMessage;
                    byte[] message = stringMessageAndClientName.getBytes();
                    DatagramPacket messageOut = new DatagramPacket(message, message.length, group, PORT);
                    multicastSocket.send(messageOut);
                }
            } catch (IOException e) {
                if (!multicastSocket.isClosed()) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    private static void startListening(MulticastSocket multicastSocket) {
        new Thread(() -> {
            while (!multicastSocket.isClosed()) {
                try {
                    byte[] buffer = new byte[1000];
                    DatagramPacket messageIn = new DatagramPacket(buffer, buffer.length);
                    multicastSocket.receive(messageIn);
                    String messageInString = new String(messageIn.getData(), 0, messageIn.getLength());
        
                    if (!messageInString.startsWith(CLIENT_NAME + ":")) {
                        System.out.println(messageInString);
                    }
                } catch (IOException e) {
        
                    if (!multicastSocket.isClosed()) {
                         System.out.println("Error receiving message: " + e.getMessage());
                    }
                }
            }
        }).start();
    }
}