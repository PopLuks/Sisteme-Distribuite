import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;


public class UDPServer {
    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Syntax: UDPServer <port>");
            return;
        }

        int port = Integer.parseInt(args[0]);

        try (DatagramSocket socket = new DatagramSocket(port)) {
            System.out.println("UDP Server is running on port " + port);


            byte[] buffer = new byte[1024]; 

            while (true) {

                DatagramPacket receivePacket = new DatagramPacket(buffer, buffer.length);
                socket.receive(receivePacket);

                String clientAddress = receivePacket.getAddress().getHostAddress();
                int clientPort = receivePacket.getPort();
                System.out.println("Received packet of size " + receivePacket.getLength() + " from " + clientAddress + ":" + clientPort);


                InetAddress address = receivePacket.getAddress();
                DatagramPacket sendPacket = new DatagramPacket(receivePacket.getData(), receivePacket.getLength(), address, clientPort);
                socket.send(sendPacket);
                System.out.println("Echoed packet back to client.");
            }

        } catch (IOException ex) {
            System.err.println("Server error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}