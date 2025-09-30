import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class RingProcess {

    public static void main(String[] args) {
        if (args.length != 4) {
            System.out.println("Usage: java RingProcess <process_name> <listen_port> <connect_host> <connect_port>");
            System.exit(1);
        }

        String processName = args[0];
        int listenPort = Integer.parseInt(args[1]);
        String connectHost = args[2];
        int connectPort = Integer.parseInt(args[3]);

        try {
            if (processName.equals("P1")) {
                // P1's special logic: send first, then receive
                
                // 1. Connect and send to P2
                Socket clientSocket = null;
                System.out.println(processName + " is trying to connect to " + connectHost + ":" + connectPort);
                while (clientSocket == null) {
                    try {
                        clientSocket = new Socket(connectHost, connectPort);
                    } catch (IOException e) {
                        Thread.sleep(1000); // Wait for P2 to be ready
                    }
                }
                System.out.println(processName + " connected to " + connectHost + ":" + connectPort);
                
                try (DataOutputStream dataOutputStream = new DataOutputStream(clientSocket.getOutputStream())) {
                    String message = "Hello from " + processName;
                    System.out.println(processName + " sending: '" + message + "'");
                    dataOutputStream.writeUTF(message);
                    dataOutputStream.flush();
                }
                clientSocket.close();

                // 2. Listen and receive from P3
                try (ServerSocket serverSocket = new ServerSocket(listenPort)) {
                    System.out.println(processName + " is listening on port " + listenPort + " for the final message.");
                    Socket incomingSocket = serverSocket.accept();
                    System.out.println(processName + " accepted final connection from " + incomingSocket.getInetAddress());
                    
                    try (DataInputStream dataInputStream = new DataInputStream(incomingSocket.getInputStream())) {
                        String finalMessage = dataInputStream.readUTF();
                        System.out.println(processName + " received final message: '" + finalMessage + "'");
                    }
                    incomingSocket.close();
                }

            } else {
                // P2 and P3's general logic: receive first, then send
                
                // 1. Listen and receive
                String receivedMessage;
                try (ServerSocket serverSocket = new ServerSocket(listenPort)) {
                    System.out.println(processName + " is listening on port " + listenPort);
                    Socket incomingSocket = serverSocket.accept();
                    System.out.println(processName + " accepted connection from " + incomingSocket.getInetAddress());

                    try (DataInputStream dataInputStream = new DataInputStream(incomingSocket.getInputStream())) {
                        receivedMessage = dataInputStream.readUTF();
                        System.out.println(processName + " received: '" + receivedMessage + "'");
                    }
                    incomingSocket.close();
                }

                // 2. Connect and forward the message
                Socket clientSocket = null;
                System.out.println(processName + " is trying to connect to " + connectHost + ":" + connectPort);
                 while (clientSocket == null) {
                    try {
                        clientSocket = new Socket(connectHost, connectPort);
                    } catch (IOException e) {
                        Thread.sleep(1000); // Wait for the next process to be ready
                    }
                }
                System.out.println(processName + " connected to " + connectHost + ":" + connectPort);

                try (DataOutputStream dataOutputStream = new DataOutputStream(clientSocket.getOutputStream())) {
                    System.out.println(processName + " forwarding: '" + receivedMessage + "'");
                    dataOutputStream.writeUTF(receivedMessage);
                    dataOutputStream.flush();
                }
                clientSocket.close();
            }

            System.out.println(processName + " finished.");

        } catch (IOException | InterruptedException e) {
            System.err.println("Error in " + processName + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
}